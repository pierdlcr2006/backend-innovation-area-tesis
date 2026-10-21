package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.schedule;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMentorAlertsUseCase;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@ConditionalOnProperty(prefix = "mentoring.alerts", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MentorDelayAlertJob {
    private final GetMentorAlertsUseCase alerts;

    public MentorDelayAlertJob(GetMentorAlertsUseCase alerts) {
        this.alerts = alerts;
    }

    @Scheduled(cron = "${mentoring.alerts.cron:0 0 9 * * *}", zone = "America/Lima")
    public void dispatch() {
        alerts.notifyAllMentors();
    }
}
