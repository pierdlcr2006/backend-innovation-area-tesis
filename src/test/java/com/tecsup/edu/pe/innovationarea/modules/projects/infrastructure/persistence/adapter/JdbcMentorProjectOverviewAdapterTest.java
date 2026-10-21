package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcMentorProjectOverviewAdapterTest {
    @Test
    void listsOnlyActiveMentorshipsWithStageAndTeamSummary() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:mentor_overview;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        var jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE SCHEMA projects");
        jdbc.execute("CREATE SCHEMA teams");
        jdbc.execute("CREATE TABLE projects.projects (id UUID, name VARCHAR(180), status VARCHAR(30), updated_at TIMESTAMP, deleted BOOLEAN)");
        jdbc.execute("CREATE TABLE projects.project_members (project_id UUID, user_id UUID, role VARCHAR(30), active BOOLEAN)");
        jdbc.execute("CREATE TABLE projects.project_stages (project_id UUID, completed BOOLEAN, end_date DATE)");
        jdbc.execute("CREATE TABLE projects.project_comments (id UUID, project_id UUID, comment_text VARCHAR(2000), comment_kind VARCHAR(30), created_at TIMESTAMP, edited_at TIMESTAMP, deleted_at TIMESTAMP)");
        jdbc.execute("CREATE TABLE teams.teams (id UUID, name VARCHAR(180), deleted BOOLEAN)");
        jdbc.execute("CREATE TABLE teams.team_projects (id UUID, team_id UUID, project_id UUID, active BOOLEAN, linked_at TIMESTAMP)");
        UUID teacher = UUID.randomUUID();
        UUID project = UUID.randomUUID();
        UUID inactiveProject = UUID.randomUUID();
        UUID team = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        jdbc.update("INSERT INTO projects.projects VALUES (?, 'Proyecto activo', 'INCUBATION', ?, FALSE)", project, Timestamp.from(now));
        jdbc.update("INSERT INTO projects.projects VALUES (?, 'Proyecto retirado', 'DRAFT', ?, FALSE)", inactiveProject, Timestamp.from(now));
        jdbc.update("INSERT INTO projects.project_members VALUES (?, ?, 'MENTOR', TRUE)", project, teacher);
        jdbc.update("INSERT INTO projects.project_members VALUES (?, ?, 'MENTOR', FALSE)", inactiveProject, teacher);
        jdbc.update("INSERT INTO projects.project_stages VALUES (?, TRUE, ?)", project, Date.valueOf(LocalDate.now().minusDays(2)));
        jdbc.update("INSERT INTO projects.project_stages VALUES (?, FALSE, ?)", project, Date.valueOf(LocalDate.now().minusDays(1)));
        jdbc.update("INSERT INTO projects.project_stages VALUES (?, FALSE, ?)", project, Date.valueOf(LocalDate.now().plusDays(2)));
        jdbc.update("INSERT INTO projects.project_comments (id, project_id, comment_text, comment_kind, created_at) VALUES (?, ?, 'Revisar prototipo', 'MENTOR_FEEDBACK', ?)",
                UUID.randomUUID(), project, Timestamp.from(now));
        jdbc.update("INSERT INTO projects.project_comments (id, project_id, comment_text, comment_kind, created_at, deleted_at) VALUES (?, ?, 'Retirado', 'MENTOR_FEEDBACK', ?, ?)",
                UUID.randomUUID(), project, Timestamp.from(now.plusSeconds(10)), Timestamp.from(now.plusSeconds(20)));
        jdbc.update("INSERT INTO teams.teams VALUES (?, 'Equipo A', FALSE)", team);
        jdbc.update("INSERT INTO teams.team_projects VALUES (?, ?, ?, TRUE, ?)", UUID.randomUUID(), team, project, Timestamp.from(now));

        var result = new JdbcMentorProjectOverviewAdapter(new NamedParameterJdbcTemplate(source))
                .findActiveMentorships(teacher);

        assertThat(result).singleElement().satisfies(item -> {
            assertThat(item.projectId()).isEqualTo(project);
            assertThat(item.completedPercentage()).isEqualTo(33);
            assertThat(item.overdueStages()).isEqualTo(1);
            assertThat(item.upcomingStages()).isEqualTo(1);
            assertThat(item.lastFeedback()).isEqualTo("Revisar prototipo");
            assertThat(item.teamId()).isEqualTo(team);
            assertThat(item.teamName()).isEqualTo("Equipo A");
        });
    }
}
