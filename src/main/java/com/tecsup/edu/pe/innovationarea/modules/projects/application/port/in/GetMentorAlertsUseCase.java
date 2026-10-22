package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertResult;
import java.util.List;
import java.util.UUID;

public interface GetMentorAlertsUseCase {
    List<MentorAlertResult> get(UUID mentorId);
    void notifyAllMentors();
}
