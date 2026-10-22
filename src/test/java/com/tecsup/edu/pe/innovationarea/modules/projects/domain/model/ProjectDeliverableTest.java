package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectDeliverableTest {
    @Test
    void allowsSubmissionReviewAndRevisionButNotDuplicateSubmission() {
        UUID stage = UUID.randomUUID();
        UUID project = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        var pending = ProjectDeliverable.pending(stage, project);
        var submitted = pending.submit(UUID.randomUUID(), UUID.randomUUID(), now);
        assertThat(submitted.revision()).isEqualTo(1);
        assertThatThrownBy(() -> submitted.submit(UUID.randomUUID(), UUID.randomUUID(), now))
                .isInstanceOf(BusinessException.class);
        var changes = submitted.evaluate(ProjectDeliverable.Status.CHANGES_REQUESTED, now.plusSeconds(60));
        var revision = changes.submit(UUID.randomUUID(), UUID.randomUUID(), now.plusSeconds(120));
        assertThat(revision.revision()).isEqualTo(2);
        assertThat(revision.evaluate(ProjectDeliverable.Status.APPROVED, now.plusSeconds(180)).status())
                .isEqualTo(ProjectDeliverable.Status.APPROVED);
    }
}
