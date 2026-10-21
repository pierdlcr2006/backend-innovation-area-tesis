package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MentorSessionTest {
    private final Instant now = Instant.parse("2026-10-20T10:00:00Z");
    private final UUID mentor = UUID.randomUUID();

    @Test
    void schedulesInUtcAndRequiresMinutesToComplete() {
        var session = MentorSession.schedule(UUID.randomUUID(), mentor, now.plusSeconds(3600), 45,
                MentorSession.Modality.ONLINE, "https://meet.example.test/sala", "Revisión", now);
        assertThat(session.endsAt()).isEqualTo(now.plusSeconds(6300));
        assertThatThrownBy(() -> session.revise(mentor, null, null, null, null, null,
                MentorSession.Status.DONE, null, null, null, null, now.plusSeconds(4000)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("acta");

        var done = session.revise(mentor, null, null, null, null, null, MentorSession.Status.DONE,
                Set.of(mentor), "Acta de reunión", "Enviar prototipo", null, now.plusSeconds(4000));
        assertThat(done.status()).isEqualTo(MentorSession.Status.DONE);
        assertThat(done.attendeeIds()).containsExactly(mentor);
        assertThatThrownBy(() -> done.revise(mentor, null, null, null, null, null,
                MentorSession.Status.CANCELLED, null, null, null, null, now.plusSeconds(4100)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("no puede modificarse");
    }

    @Test
    void rejectsPastScheduleAndAllowsSingleMinutesAttachmentAfterStart() {
        assertThatThrownBy(() -> MentorSession.schedule(UUID.randomUUID(), mentor, now, 30,
                MentorSession.Modality.IN_PERSON, null, "Agenda", now))
                .isInstanceOf(BusinessException.class).hasMessageContaining("futura");
        var session = MentorSession.schedule(UUID.randomUUID(), mentor, now.plusSeconds(300), 30,
                MentorSession.Modality.IN_PERSON, null, "Agenda", now);
        UUID document = UUID.randomUUID();
        var attached = session.attachMinutesDocument(mentor, document, now.plusSeconds(600));
        assertThat(attached.minutesDocumentId()).isEqualTo(document);
        assertThatThrownBy(() -> attached.attachMinutesDocument(mentor, UUID.randomUUID(), now.plusSeconds(700)))
                .isInstanceOf(BusinessException.class);
    }
}
