package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ProgressBoardsRepository {
    record Snapshot(int revision, String boards) {}
    record Activity(int revision, String actor, Instant occurredAt) {}

    Snapshot find(UUID projectId);
    boolean save(UUID projectId, UUID actorId, int revision, String boards, List<String> changedTasks);
    List<Activity> activity(UUID projectId, String taskId);
}
