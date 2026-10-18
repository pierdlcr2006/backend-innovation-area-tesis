package com.tecsup.edu.pe.innovationarea.modules.notifications.infrastructure.persistence;

import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcNotificationRepositoryAdapterTest {

    @Test
    void isolatesUsersAndPreservesArchivedHistory() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:notification_repo_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE SCHEMA notifications");
        jdbc.execute("""
                CREATE TABLE notifications.user_notifications (
                    id UUID PRIMARY KEY, user_id UUID, event_type VARCHAR(40), title VARCHAR(180), body VARCHAR(2000),
                    reference_type VARCHAR(40), reference_id UUID, read_at TIMESTAMP, archived_at TIMESTAMP,
                    created_at TIMESTAMP)
                """);
        var repository = new JdbcNotificationRepositoryAdapter(new NamedParameterJdbcTemplate(source));
        UUID owner = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        Notification first = new Notification(UUID.randomUUID(), owner, NotificationEventType.TEAM_INVITATION,
                "Invitación", "Únete al equipo", "TEAM", UUID.randomUUID(), null, null, now);
        Notification second = new Notification(UUID.randomUUID(), other, NotificationEventType.APPLICATION_STATUS,
                "Estado", "Aceptada", "APPLICATION", UUID.randomUUID(), null, null, now);
        repository.create(first);
        repository.create(second);

        assertThat(repository.page(owner, false, null, 0, 20).content()).hasSize(1);
        assertThat(repository.page(owner, false, null, 0, 20).unreadCount()).isEqualTo(1);
        assertThat(repository.markRead(first.id(), other, now)).isFalse();
        assertThat(repository.markRead(first.id(), owner, now)).isTrue();
        assertThat(repository.page(owner, false, false, 0, 20).content()).isEmpty();
        assertThat(repository.archive(first.id(), other, now)).isFalse();
        assertThat(repository.archive(first.id(), owner, now)).isTrue();
        assertThat(repository.page(owner, false, null, 0, 20).content()).isEmpty();
        assertThat(repository.page(owner, true, null, 0, 20).content()).hasSize(1);
        assertThat(repository.page(other, false, null, 0, 20).unreadCount()).isEqualTo(1);
    }
}
