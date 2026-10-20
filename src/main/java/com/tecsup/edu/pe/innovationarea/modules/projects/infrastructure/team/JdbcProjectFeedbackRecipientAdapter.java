package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.team;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectFeedbackRecipientPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Component
public class JdbcProjectFeedbackRecipientAdapter implements ProjectFeedbackRecipientPort {

    private final JdbcTemplate jdbc;

    public JdbcProjectFeedbackRecipientAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Set<UUID> activeLinkedTeamMemberIds(UUID projectId) {
        return new LinkedHashSet<>(jdbc.queryForList("""
                SELECT DISTINCT member.user_id
                  FROM teams.team_projects link
                  JOIN teams.teams team ON team.id = link.team_id
                  JOIN teams.team_members member ON member.team_id = team.id
                 WHERE link.project_id = ? AND link.active = TRUE
                   AND team.deleted = FALSE AND member.active = TRUE
                   AND member.role IN ('OWNER', 'CO_OWNER', 'MEMBER')
                """, UUID.class, projectId));
    }
}
