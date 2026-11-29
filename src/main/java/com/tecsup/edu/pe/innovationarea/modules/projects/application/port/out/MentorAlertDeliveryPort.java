package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertResult;
import java.time.LocalDate;
import java.util.UUID;

public interface MentorAlertDeliveryPort {
    void sendOnce(UUID mentorId, MentorAlertResult alert, LocalDate date);
}
