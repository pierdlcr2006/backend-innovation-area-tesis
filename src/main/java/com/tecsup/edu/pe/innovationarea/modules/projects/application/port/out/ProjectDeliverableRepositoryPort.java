package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.DeliverableEvaluationPage;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult.PendingEvaluation;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.DeliverableEvaluation;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDeliverable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ProjectDeliverableRepositoryPort {
    void lockProject(UUID projectId);
    List<ProjectDeliverable> findByProject(UUID projectId);
    Optional<ProjectDeliverable> findById(UUID stageId);
    Map<UUID, DeliverableEvaluation> findLatestEvaluationsByProject(UUID projectId);
    void save(ProjectDeliverable deliverable);
    boolean documentInUse(UUID documentId);
    int countPendingForActiveMentor(UUID mentorId);
    Optional<PendingEvaluation> findOldestPendingForActiveMentor(UUID mentorId);
    void saveEvaluation(DeliverableEvaluation evaluation);
    DeliverableEvaluationPage findEvaluationsByMentor(UUID mentorId, UUID projectId, int page, int size);
}
