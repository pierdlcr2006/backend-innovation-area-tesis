package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.schedule;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.in.RunDueReportsUseCase;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@ConditionalOnProperty(prefix = "reports.schedule", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ReportSchedulePoller {

    private final RunDueReportsUseCase reports;

    public ReportSchedulePoller(RunDueReportsUseCase reports) {
        this.reports = reports;
    }

    @Scheduled(fixedDelayString = "${reports.schedule.poll-delay-ms:60000}")
    public void poll() {
        reports.runDue();
    }
}
