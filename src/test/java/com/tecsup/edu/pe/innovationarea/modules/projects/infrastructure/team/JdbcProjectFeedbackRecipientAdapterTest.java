package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.team;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcProjectFeedbackRecipientAdapterTest {

    @Test
    void selectsOnlyActiveMembersOfActiveLinkedTeams() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:feedback_recipients;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        var jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE SCHEMA teams");
        jdbc.execute("CREATE TABLE teams.teams (id UUID PRIMARY KEY, deleted BOOLEAN)");
        jdbc.execute("CREATE TABLE teams.team_projects (team_id UUID, project_id UUID, active BOOLEAN)");
        jdbc.execute("CREATE TABLE teams.team_members (team_id UUID, user_id UUID, active BOOLEAN, role VARCHAR(30))");
        UUID projectId = UUID.randomUUID();
        UUID teamId = UUID.randomUUID();
        UUID activeMember = UUID.randomUUID();
        UUID inactiveMember = UUID.randomUUID();
        UUID mentor = UUID.randomUUID();
        jdbc.update("INSERT INTO teams.teams VALUES (?, FALSE)", teamId);
        jdbc.update("INSERT INTO teams.team_projects VALUES (?, ?, TRUE)", teamId, projectId);
        jdbc.update("INSERT INTO teams.team_members VALUES (?, ?, TRUE, 'MEMBER')", teamId, activeMember);
        jdbc.update("INSERT INTO teams.team_members VALUES (?, ?, FALSE, 'MEMBER')", teamId, inactiveMember);
        jdbc.update("INSERT INTO teams.team_members VALUES (?, ?, TRUE, 'MENTOR')", teamId, mentor);

        var result = new JdbcProjectFeedbackRecipientAdapter(jdbc).activeLinkedTeamMemberIds(projectId);

        assertThat(result).isEqualTo(Set.of(activeMember));
    }
}
