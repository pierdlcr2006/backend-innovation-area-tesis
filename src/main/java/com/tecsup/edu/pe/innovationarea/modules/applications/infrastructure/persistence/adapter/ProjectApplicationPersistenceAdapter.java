package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.mapper.ApplicationPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.repository.SpringDataProjectApplicationRepository;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;
import jakarta.persistence.EntityManager;
import java.time.Instant;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
public class ProjectApplicationPersistenceAdapter implements ProjectApplicationRepositoryPort {

    private final SpringDataProjectApplicationRepository applicationRepository;

    private final JdbcTemplate jdbc;
    private final EntityManager entityManager;

    public ProjectApplicationPersistenceAdapter(SpringDataProjectApplicationRepository applicationRepository,
                                                JdbcTemplate jdbc, EntityManager entityManager) {
        this.jdbc = jdbc;
        this.entityManager = entityManager;
        this.applicationRepository = applicationRepository;
    }

    @Override
    public Optional<ProjectApplication> findById(UUID id) {
        return applicationRepository.findById(id).map(ApplicationPersistenceMapper::toDomain);
    }

    @Override
    public List<ProjectApplication> findByApplicantUserId(UUID applicantUserId) {
        return applicationRepository.findAllByApplicantUserIdOrderByCreatedAtDesc(applicantUserId).stream()
                .map(ApplicationPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByApplicantUserIdAndEventEditionIdAndStatuses(UUID applicantUserId, UUID eventEditionId, Set<String> statuses) {
        return applicationRepository.existsByApplicantUserIdAndEventEditionIdAndStatusIn(applicantUserId, eventEditionId, statuses);
    }

    @Override
    public Optional<List<UUID>> lockAvailableTeamMembers(UUID teamId, UUID ownerId) {
        var team = jdbc.query("""
                SELECT id FROM teams.teams
                 WHERE id = ? AND status = 'ACTIVE' AND NOT deleted
                 FOR UPDATE
                """, (rs, row) -> rs.getObject("id", UUID.class), teamId);
        if (team.isEmpty() || Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM teams.application_teams WHERE team_id = ?)
                """, Boolean.class, teamId))) {
            return Optional.empty();
        }
        var members = jdbc.query("""
                SELECT user_id, role FROM teams.team_members
                 WHERE team_id = ? AND active
                 ORDER BY joined_at, id
                 FOR UPDATE
                """, (rs, row) -> new ActiveMember(rs.getObject("user_id", UUID.class), rs.getString("role")), teamId);
        if (members.stream().noneMatch(member -> ownerId.equals(member.id()) && "OWNER".equals(member.role()))) {
            return Optional.empty();
        }
        return Optional.of(members.stream().map(ActiveMember::id).filter(id -> !id.equals(ownerId)).toList());
    }

    private record ActiveMember(UUID id, String role) {}

    @Override
    public void linkTeam(UUID applicationId, UUID teamId, Instant now) {
        entityManager.flush();
        jdbc.update("INSERT INTO teams.application_teams (application_id, team_id, created_at) VALUES (?, ?, ?)",
                applicationId, teamId, java.sql.Timestamp.from(now));
    }

    @Override
    public ProjectApplication save(ProjectApplication application) {
        return ApplicationPersistenceMapper.toDomain(applicationRepository.save(ApplicationPersistenceMapper.toEntity(application)));
    }
}
