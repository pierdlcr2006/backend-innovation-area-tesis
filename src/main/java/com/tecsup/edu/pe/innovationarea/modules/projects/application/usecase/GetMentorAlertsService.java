package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertCandidate;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetMentorAlertsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAlertDeliveryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAlertQueryPort;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class GetMentorAlertsService implements GetMentorAlertsUseCase {
    private static final Logger LOGGER = LoggerFactory.getLogger(GetMentorAlertsService.class);
    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private final MentorAlertQueryPort query;
    private final MentorAlertDeliveryPort delivery;
    private final Clock clock;

    public GetMentorAlertsService(MentorAlertQueryPort query, MentorAlertDeliveryPort delivery, Clock clock) {
        this.query = query;
        this.delivery = delivery;
        this.clock = clock;
    }

    @Override
    public List<MentorAlertResult> get(UUID mentorId) {
        LocalDate today = LocalDate.now(clock.withZone(LIMA));
        var now = clock.instant();
        List<MentorAlertResult> alerts = new ArrayList<>();
        for (MentorAlertCandidate candidate : query.findByMentor(mentorId)) {
            if (candidate.oldestOverdueDate() != null && candidate.oldestOverdueDate().isBefore(today)) {
                int days = (int) ChronoUnit.DAYS.between(candidate.oldestOverdueDate(), today);
                alerts.add(new MentorAlertResult(candidate.projectId(), candidate.projectName(),
                        MentorAlertResult.Type.OVERDUE_STAGE, MentorAlertResult.Severity.HIGH, days,
                        "El proyecto tiene un hito vencido desde hace " + days + " día(s)."));
            }
            if (candidate.lastProgressAt() != null) {
                long days = ChronoUnit.DAYS.between(candidate.lastProgressAt(), now);
                if (days >= 7) {
                    alerts.add(new MentorAlertResult(candidate.projectId(), candidate.projectName(),
                            MentorAlertResult.Type.NO_PROGRESS, MentorAlertResult.Severity.MEDIUM, (int) days,
                            "El proyecto no registra avances desde hace " + days + " día(s)."));
                }
            }
            var feedbackBaseline = candidate.lastFeedbackAt() == null ? candidate.mentorshipStartedAt()
                    : candidate.lastFeedbackAt();
            if (feedbackBaseline != null) {
                long days = ChronoUnit.DAYS.between(feedbackBaseline, now);
                if (days >= 14) {
                    alerts.add(new MentorAlertResult(candidate.projectId(), candidate.projectName(),
                            MentorAlertResult.Type.NO_FEEDBACK, MentorAlertResult.Severity.LOW, (int) days,
                            "El mentor no registra feedback desde hace " + days + " día(s)."));
                }
            }
        }
        alerts.sort(Comparator.comparing(MentorAlertResult::severity)
                .thenComparing(Comparator.comparingInt(MentorAlertResult::days).reversed())
                .thenComparing(MentorAlertResult::projectName));
        return List.copyOf(alerts);
    }

    @Override
    public void notifyAllMentors() {
        LocalDate today = LocalDate.now(clock.withZone(LIMA));
        for (UUID mentorId : query.findActiveMentorIds()) {
            try {
                var priorityByProject = get(mentorId).stream().collect(java.util.stream.Collectors.toMap(
                        MentorAlertResult::projectId, alert -> alert, (first, second) -> first,
                        java.util.LinkedHashMap::new));
                for (MentorAlertResult alert : priorityByProject.values()) {
                    try {
                        delivery.sendOnce(mentorId, alert, today);
                    } catch (RuntimeException exception) {
                        LOGGER.error("No se pudo enviar una alerta del proyecto {} al mentor {}",
                                alert.projectId(), mentorId, exception);
                    }
                }
            } catch (RuntimeException exception) {
                LOGGER.error("No se pudieron calcular las alertas del mentor {}", mentorId, exception);
            }
        }
    }
}
