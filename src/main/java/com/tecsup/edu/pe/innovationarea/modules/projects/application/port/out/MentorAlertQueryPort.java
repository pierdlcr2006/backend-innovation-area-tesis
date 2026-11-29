package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertCandidate;
import java.util.List;
import java.util.UUID;

public interface MentorAlertQueryPort {
    List<MentorAlertCandidate> findByMentor(UUID mentorId);
    List<UUID> findActiveMentorIds();
}
