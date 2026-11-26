package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult.NextSession;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MentorSessionRepositoryPort {
    void lockMentor(UUID mentorId);
    boolean overlaps(UUID mentorId, Instant start, Instant end, UUID excludingSessionId);
    MentorSession save(MentorSession session);
    Optional<MentorSession> findById(UUID sessionId);
    List<MentorSession> findByProject(UUID projectId);
    List<MentorSession> findByMentor(UUID mentorId, Instant from, Instant to);
    int countUpcomingForActiveMentor(UUID mentorId, Instant from, Instant to);
    Optional<NextSession> findNextForActiveMentor(UUID mentorId, Instant from);
}
