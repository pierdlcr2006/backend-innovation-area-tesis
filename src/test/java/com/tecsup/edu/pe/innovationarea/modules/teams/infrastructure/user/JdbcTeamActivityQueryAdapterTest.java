package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.user;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcTeamActivityQueryAdapterTest {

    @Test
    void pagesTimelineAndFindsActionsAffectingMember() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:team_history_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        var jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE SCHEMA IF NOT EXISTS auth");
        jdbc.execute("CREATE SCHEMA IF NOT EXISTS teams");
        jdbc.execute("CREATE TABLE auth.users (id UUID PRIMARY KEY, full_name VARCHAR(180), email VARCHAR(180), user_type VARCHAR(30), campus_code VARCHAR(40), photo_url VARCHAR(500))");
        jdbc.execute("CREATE TABLE teams.team_participations (id UUID PRIMARY KEY, team_id UUID, actor_id UUID, target_user_id UUID, type VARCHAR(50), description VARCHAR(700), occurred_at TIMESTAMP)");
        UUID teamId = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        UUID member = UUID.randomUUID();
        jdbc.update("INSERT INTO auth.users VALUES (?, 'Propietario', 'owner@tecsup.edu.pe', 'STUDENT', 'LIMA', NULL)", owner);
        jdbc.update("INSERT INTO auth.users VALUES (?, 'Integrante', 'member@tecsup.edu.pe', 'STUDENT', 'LIMA', NULL)", member);
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        insert(jdbc, teamId, owner, null, "TEAM_UPDATED", now);
        insert(jdbc, teamId, owner, member, "MEMBER_INVITED", now.plusSeconds(10));
        insert(jdbc, teamId, member, member, "INVITATION_ACCEPTED", now.plusSeconds(20));
        var adapter = new JdbcTeamActivityQueryAdapter(new NamedParameterJdbcTemplate(source));

        var timeline = adapter.search(teamId, null, null, 0, 2);
        assertThat(timeline.totalElements()).isEqualTo(3);
        assertThat(timeline.content()).extracting(item -> item.type())
                .containsExactly("INVITATION_ACCEPTED", "MEMBER_INVITED");
        assertThat(timeline.content()).extracting(item -> item.description())
                .containsExactly("Integrante aceptó la invitación al equipo", "Se invitó a Integrante al equipo");
        var history = adapter.search(teamId, member, null, 0, 20);
        assertThat(history.totalElements()).isEqualTo(2);
        assertThat(history.content()).extracting(item -> item.targetUserId())
                .containsExactly(member, member);
    }

    private void insert(JdbcTemplate jdbc, UUID teamId, UUID actor, UUID target, String type, Instant at) {
        jdbc.update("INSERT INTO teams.team_participations VALUES (?, ?, ?, ?, ?, ?, ?)", UUID.randomUUID(),
                teamId, actor, target, type, type, Timestamp.from(at));
    }
}
