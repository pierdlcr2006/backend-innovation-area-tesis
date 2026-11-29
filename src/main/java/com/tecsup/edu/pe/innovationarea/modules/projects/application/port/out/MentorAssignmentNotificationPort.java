package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.UUID;

public interface MentorAssignmentNotificationPort {
    void notifyMentor(UUID projectId, UUID mentorUserId, String projectName);
}
