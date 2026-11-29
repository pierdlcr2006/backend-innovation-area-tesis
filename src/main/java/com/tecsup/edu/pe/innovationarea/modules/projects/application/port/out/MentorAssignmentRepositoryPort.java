package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MentorAssignmentRepositoryPort {
    Optional<MentorAssignment> findPendingByProjectForUpdate(UUID projectId);
    List<MentorAssignment> findByMentor(UUID mentorId);
    Optional<MentorAssignment> findOldestPendingByMentor(UUID mentorId);
    MentorAssignment save(MentorAssignment assignment);
    void supersedeAccepted(UUID projectId, UUID exceptAssignmentId);
    void supersedeOpen(UUID projectId);
}
