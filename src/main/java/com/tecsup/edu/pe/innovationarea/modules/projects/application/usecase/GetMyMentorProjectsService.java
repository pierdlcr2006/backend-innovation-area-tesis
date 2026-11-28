package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorProjectOverviewResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMyMentorProjectsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorProjectOverviewQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.text.Normalizer;

@Service
public class GetMyMentorProjectsService implements GetMyMentorProjectsUseCase {
    private final MentorProjectOverviewQueryPort queryPort;

    public GetMyMentorProjectsService(MentorProjectOverviewQueryPort queryPort) {
        this.queryPort = queryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentorProjectOverviewResult> get(UUID mentorUserId) {
        return queryPort.findActiveMentorships(mentorUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<MentorProjectOverviewResult> page(UUID mentorUserId, String query, ProjectStatus status, int page, int size) {
        if (page < 0 || size < 1 || size > 50 || (query != null && query.length() > 120)) {
            throw new BusinessException("MENTOR_PROJECT_FILTER_INVALID", "Usa una página no negativa, entre 1 y 50 resultados y hasta 120 caracteres");
        }
        String term = query == null ? "" : searchable(query.strip());
        var matches = queryPort.findActiveMentorships(mentorUserId).stream()
                .filter(project -> status == null || status.name().equals(project.status()))
                .filter(project -> term.isEmpty() || searchable(project.projectName()).contains(term)
                        || (project.teamName() != null && searchable(project.teamName()).contains(term)))
                .toList();
        int totalPages = Math.ceilDiv(matches.size(), size);
        int current = Math.min(page, Math.max(0, totalPages - 1));
        int start = current * size;
        int end = start + Math.min(size, matches.size() - start);
        return new PagedResult<>(matches.subList(start, end), current, size, matches.size(), totalPages,
                current == 0, current >= totalPages - 1);
    }

    private static String searchable(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }
}
