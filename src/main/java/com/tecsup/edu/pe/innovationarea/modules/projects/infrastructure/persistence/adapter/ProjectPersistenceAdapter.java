package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectsQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.mapper.ProjectPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.repository.SpringDataInnovationLineRepository;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.repository.SpringDataProjectRepository;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.specification.ProjectJpaSpecification;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
public class ProjectPersistenceAdapter implements ProjectRepositoryPort {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("name", "status", "campusCode", "careerCode", "startDate", "endDate", "version", "createdAt", "updatedAt");

    private final SpringDataProjectRepository projectRepository;
    private final SpringDataInnovationLineRepository innovationLineRepository;

    private final JdbcTemplate jdbc;

    public ProjectPersistenceAdapter(SpringDataProjectRepository projectRepository, SpringDataInnovationLineRepository innovationLineRepository, JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.projectRepository = projectRepository;
        this.innovationLineRepository = innovationLineRepository;
    }

    @Override
    public Optional<Project> findById(UUID id) {
        return projectRepository.findDetailedById(id)
                .filter(entity -> !entity.isDeleted())
                .map(ProjectPersistenceMapper::toDomain);
    }

    @Override
    public Project save(Project project) {
        var entity = ProjectPersistenceMapper.toEntity(project);
        entity.setInnovationLine(innovationLineRepository.getReferenceById(project.innovationLineId().value()));
        return ProjectPersistenceMapper.toDomain(projectRepository.save(entity));
    }

    @Override
    public PagedResult<Project> search(SearchProjectsQuery query) {
        var pageRequest = PageRequest.of(
                Math.max(query.page(), 0),
                Math.min(Math.max(query.size(), 1), 100),
                sort(query.sort())
        );
        List<UUID> linkedProjects = query.memberId() == null ? List.of() : jdbc.queryForList("""
                SELECT DISTINCT link.project_id
                FROM teams.team_projects link
                JOIN teams.teams team ON team.id = link.team_id
                JOIN teams.team_members member ON member.team_id = team.id
                WHERE member.user_id = ? AND member.active AND link.active AND NOT team.deleted
                  AND member.role IN ('OWNER', 'CO_OWNER', 'MEMBER')
                """, UUID.class, query.memberId());
        var page = projectRepository.findAll(ProjectJpaSpecification.from(query, linkedProjects), pageRequest);
        return new PagedResult<>(
                page.getContent().stream().map(ProjectPersistenceMapper::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    private Sort sort(String sortValue) {
        if (sortValue == null || sortValue.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "updatedAt");
        }
        String[] parts = sortValue.split(",");
        String field = parts[0].trim();
        if (!ALLOWED_SORT_FIELDS.contains(field)) {
            field = "updatedAt";
        }
        Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return Sort.by(direction, field);
    }
}
