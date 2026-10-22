package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.schedule;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.SendSessionRemindersUseCase;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@ConditionalOnProperty(prefix = "mentoring.sessions.reminder", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MentorSessionReminderJob {
    private final SendSessionRemindersUseCase reminders;

    public MentorSessionReminderJob(SendSessionRemindersUseCase reminders) {
        this.reminders = reminders;
    }

    @Scheduled(fixedDelayString = "${mentoring.sessions.reminder.poll-ms:300000}")
    public void poll() {
        reminders.sendDue();
    }
}
