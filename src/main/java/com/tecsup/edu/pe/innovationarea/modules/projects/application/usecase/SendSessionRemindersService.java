package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.SendSessionRemindersUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.UUID;

@Service
public class SendSessionRemindersService implements SendSessionRemindersUseCase {
    private static final Logger LOGGER = LoggerFactory.getLogger(SendSessionRemindersService.class);
    private final SessionReminderQueryPort sessions;
    private final ProjectRepositoryPort projects;
    private final ProjectFeedbackRecipientPort teams;
    private final SessionReminderDeliveryPort delivery;
    private final Clock clock;

    public SendSessionRemindersService(SessionReminderQueryPort sessions, ProjectRepositoryPort projects,
                                       ProjectFeedbackRecipientPort teams, SessionReminderDeliveryPort delivery,
                                       Clock clock) {
        this.sessions = sessions;
        this.projects = projects;
        this.teams = teams;
        this.delivery = delivery;
        this.clock = clock;
    }

    @Override
    public void sendDue() {
        var now = clock.instant();
        for (var session : sessions.dueBetween(now, now.plus(Duration.ofHours(24)))) {
            try {
                var project = projects.findById(session.projectId()).orElse(null);
                if (project == null || project.deleted()) {
                    continue;
                }
                var recipients = new LinkedHashSet<UUID>();
                recipients.add(session.mentorId());
                project.members().stream().filter(member -> member.active()
                        && (member.role() == ProjectMemberRole.OWNER || member.role() == ProjectMemberRole.MEMBER))
                        .map(member -> member.userId().value()).forEach(recipients::add);
                recipients.addAll(teams.activeLinkedTeamMemberIds(session.projectId()));
                for (UUID recipient : recipients) {
                    try {
                        delivery.sendOnce(recipient, session);
                    } catch (RuntimeException exception) {
                        LOGGER.error("No se pudo recordar la sesión {} al usuario {}",
                                session.sessionId(), recipient, exception);
                    }
                }
            } catch (RuntimeException exception) {
                LOGGER.error("No se pudo procesar el recordatorio de la sesión {}", session.sessionId(), exception);
            }
        }
    }
}
