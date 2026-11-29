package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CreateProjectCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:postgresql://${CDI_CONVERSION_TEST_HOST}:5432/cdi_conversion_verify_51",
        "spring.datasource.driver-class-name=org.postgresql.Driver",
        "spring.datasource.username=${CDI_CONVERSION_TEST_USER}",
        "spring.datasource.password=${CDI_CONVERSION_TEST_PASSWORD}"
})
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(named = "CDI_CONVERSION_TEST_USER", matches = ".+")
class ApplicationConversionPostgresTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired ConvertApplicationToProjectService conversion;
    @MockitoBean ApplicationStatusNotificationPort notifications;

    @Test
    void concurrentRequestsReturnTheSameProject() throws Exception {
        UUID applicationId = UUID.randomUUID();
        int inserted = jdbc.update("""
                INSERT INTO applications.project_applications
                    (id, title, solution, origin_type, status, event_edition_id, call_id, challenge_id,
                     campus_code, career_code, applicant_user_id, teacher_referrer_user_id,
                     created_by, updated_by, created_at, updated_at, submitted_at)
                SELECT ?, 'Conversión de prueba', 'Solución', origin_type, 'ACCEPTED', event_edition_id, call_id, challenge_id,
                       campus_code, career_code, (SELECT id FROM auth.users WHERE status = 'ACTIVE' ORDER BY id LIMIT 1),
                       teacher_referrer_user_id, created_by, updated_by, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
                FROM applications.project_applications ORDER BY id LIMIT 1
                """, applicationId);
        assertEquals(1, inserted, "The isolated database needs one source application fixture.");
        UUID applicant = jdbc.queryForObject("SELECT applicant_user_id FROM applications.project_applications WHERE id = ?", UUID.class, applicationId);
        UUID actor = jdbc.queryForObject("SELECT id FROM auth.users WHERE id <> ? AND status = 'ACTIVE' ORDER BY id LIMIT 1", UUID.class, applicant);
        UUID member = jdbc.queryForObject("SELECT id FROM auth.users WHERE id NOT IN (?, ?) AND status = 'ACTIVE' ORDER BY id LIMIT 1", UUID.class, applicant, actor);
        jdbc.update("""
                INSERT INTO applications.application_members (id, application_id, user_id, created_at)
                VALUES (?, ?, ?, CURRENT_TIMESTAMP)
                """, UUID.randomUUID(), applicationId, member);
        CreateProjectCommand command = new CreateProjectCommand("Conversión de prueba", "Solución", null,
                "SUSTAINABILITY", "INTERNAL", "LIMA", "SOFTWARE", null, null, Set.of(), actor);

        try (var workers = Executors.newFixedThreadPool(2)) {
            var start = new CountDownLatch(1);
            var first = workers.submit(() -> { start.await(); return conversion.convert(applicationId, command); });
            var second = workers.submit(() -> { start.await(); return conversion.convert(applicationId, command); });
            start.countDown();
            var projectId = first.get(20, TimeUnit.SECONDS);
            assertEquals(projectId, second.get(20, TimeUnit.SECONDS));
            assertEquals(projectId, conversion.getProjectId(applicationId));
            assertEquals(2, jdbc.queryForObject("""
                    SELECT count(*) FROM projects.project_members WHERE project_id = ? AND user_id IN (?, ?)
                    """, Integer.class, projectId, applicant, member));
            assertEquals("CONVERTED_TO_PROJECT", jdbc.queryForObject(
                    "SELECT status FROM applications.project_applications WHERE id = ?", String.class, applicationId));
        }
    }
}
