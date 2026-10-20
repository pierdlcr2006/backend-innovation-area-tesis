package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorProjectOverviewResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMyMentorProjectsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorProjectOverviewQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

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
}
