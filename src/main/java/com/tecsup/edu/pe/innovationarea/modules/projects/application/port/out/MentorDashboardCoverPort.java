package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface MentorDashboardCoverPort {
    void writeProject(UUID projectId, byte[] jpeg);
    Optional<byte[]> read(UUID projectId);
    Optional<byte[]> readProject(UUID projectId);
    Optional<byte[]> readAgenda();
}
