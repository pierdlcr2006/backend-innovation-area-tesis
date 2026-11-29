package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProgressBoardsRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcProgressBoardsRepository implements ProgressBoardsRepository {
    private final JdbcTemplate jdbc;

    public JdbcProgressBoardsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Snapshot find(UUID projectId) {
        return jdbc.query("""
                SELECT revision, boards::text FROM projects.project_progress_boards WHERE project_id = ?
                """, (row, index) -> new Snapshot(row.getInt(1), row.getString(2)), projectId)
                .stream().findFirst().orElse(new Snapshot(0, "[]"));
    }

    public boolean save(UUID projectId, UUID actorId, int revision, String boards, List<String> changedTasks) {
        int updated = revision == 0
                ? jdbc.update("""
                    INSERT INTO projects.project_progress_boards(project_id, revision, boards)
                    VALUES (?, 1, CAST(? AS jsonb)) ON CONFLICT DO NOTHING
                    """, projectId, boards)
                : jdbc.update("""
                    UPDATE projects.project_progress_boards SET revision = revision + 1, boards = CAST(? AS jsonb)
                    WHERE project_id = ? AND revision = ?
                    """, boards, projectId, revision);
        if (updated == 0) return false;
        jdbc.update(connection -> {
            var statement = connection.prepareStatement("""
                    INSERT INTO projects.project_progress_activity(project_id, revision, actor_id, task_ids)
                    VALUES (?, ?, ?, ?)
                    """);
            statement.setObject(1, projectId);
            statement.setInt(2, revision + 1);
            statement.setObject(3, actorId);
            statement.setArray(4, connection.createArrayOf("text", changedTasks.toArray(String[]::new)));
            return statement;
        });
        return true;
    }

    public List<Activity> activity(UUID projectId, String taskId) {
        return jdbc.query("""
                SELECT activity.revision, actor.full_name, activity.occurred_at
                 FROM projects.project_progress_activity activity
                 JOIN auth.users actor ON actor.id = activity.actor_id
                 WHERE activity.project_id = ? AND ? = ANY(activity.task_ids)
                 ORDER BY activity.revision DESC LIMIT 100
                """, (row, index) -> new Activity(row.getInt(1), row.getString(2), row.getTimestamp(3).toInstant()), projectId, taskId);
    }
}
