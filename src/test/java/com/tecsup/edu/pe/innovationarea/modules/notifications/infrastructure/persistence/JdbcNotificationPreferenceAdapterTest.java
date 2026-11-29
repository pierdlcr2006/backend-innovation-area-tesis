package com.tecsup.edu.pe.innovationarea.modules.notifications.infrastructure.persistence;

import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcNotificationPreferenceAdapterTest {

    @Test
    void defaultsToEnabledAndPersistsToggle() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:notification_preferences_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE SCHEMA notifications");
        jdbc.execute("""
                CREATE TABLE notifications.notification_preferences (
                    user_id UUID, event_type VARCHAR(40), enabled BOOLEAN, updated_at TIMESTAMP,
                    PRIMARY KEY (user_id, event_type))
                """);
        var adapter = new JdbcNotificationPreferenceAdapter(new NamedParameterJdbcTemplate(source));
        UUID userId = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-17T10:00:00Z");

        assertThat(adapter.enabled(userId, NotificationEventType.TEAM_INVITATION)).isTrue();
        adapter.set(userId, NotificationEventType.TEAM_INVITATION, false, now);
        assertThat(adapter.enabled(userId, NotificationEventType.TEAM_INVITATION)).isFalse();
        adapter.set(userId, NotificationEventType.TEAM_INVITATION, true, now);
        assertThat(adapter.list(userId)).hasSize(1);
        assertThat(adapter.enabled(userId, NotificationEventType.TEAM_INVITATION)).isTrue();
    }
}
