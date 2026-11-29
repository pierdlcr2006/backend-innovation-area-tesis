package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.user;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcTeamGroupingCandidateAdapterTest {

    @Test
    void ranksByAffinityAndExcludesMembersAndPendingInvitations() {
        var dataSource = new DriverManagerDataSource("jdbc:h2:mem:grouping_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        var jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("CREATE SCHEMA IF NOT EXISTS auth");
        jdbc.execute("CREATE SCHEMA IF NOT EXISTS teams");
        jdbc.execute("DROP TABLE IF EXISTS teams.team_invitations");
        jdbc.execute("DROP TABLE IF EXISTS teams.team_members");
        jdbc.execute("DROP TABLE IF EXISTS auth.users");
        jdbc.execute("CREATE TABLE auth.users (id UUID PRIMARY KEY, first_name VARCHAR(90), last_name VARCHAR(90), email VARCHAR(180), campus_code VARCHAR(40), career_code VARCHAR(40), area_code VARCHAR(40), photo_url VARCHAR(500), status VARCHAR(30), user_type VARCHAR(30))");
        jdbc.execute("CREATE TABLE teams.team_members (team_id UUID, user_id UUID, active BOOLEAN)");
        jdbc.execute("CREATE TABLE teams.team_invitations (team_id UUID, invited_user_id UUID, status VARCHAR(30), expires_at TIMESTAMP)");
        UUID teamId = UUID.randomUUID();
        UUID leader = insertUser(jdbc, "Lider", "LIMA", "SOFTWARE", "TI");
        UUID perfect = insertUser(jdbc, "Ana", "LIMA", "SOFTWARE", "TI");
        UUID partial = insertUser(jdbc, "Beto", "LIMA", "MECANICA", "TI");
        UUID member = insertUser(jdbc, "Caro", "LIMA", "SOFTWARE", "TI");
        UUID invited = insertUser(jdbc, "Dina", "LIMA", "SOFTWARE", "TI");
        jdbc.update("INSERT INTO teams.team_members VALUES (?, ?, TRUE)", teamId, member);
        jdbc.update("INSERT INTO teams.team_invitations VALUES (?, ?, 'PENDING', DATEADD('DAY', 1, CURRENT_TIMESTAMP))", teamId, invited);

        var results = new JdbcTeamGroupingCandidateAdapter(new NamedParameterJdbcTemplate(dataSource))
                .suggest(teamId, leader, "LIMA", "SOFTWARE", "TI", 20);

        assertThat(results).extracting(candidate -> candidate.userId()).containsExactly(perfect, partial);
        assertThat(results).extracting(candidate -> candidate.affinityScore()).containsExactly(100, 70);

        var defaultCareer = new JdbcTeamGroupingCandidateAdapter(new NamedParameterJdbcTemplate(dataSource))
                .suggest(teamId, leader, "LIMA", null, null, 20);
        assertThat(defaultCareer).extracting(candidate -> candidate.userId()).containsExactly(perfect, partial);
        assertThat(defaultCareer).extracting(candidate -> candidate.affinityScore()).containsExactly(80, 50);
    }

    private UUID insertUser(JdbcTemplate jdbc, String name, String campus, String career, String area) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO auth.users VALUES (?, ?, 'Alumno', ?, ?, ?, ?, NULL, 'ACTIVE', 'STUDENT')",
                id, name, name.toLowerCase() + "@tecsup.edu.pe", campus, career, area);
        return id;
    }
}
