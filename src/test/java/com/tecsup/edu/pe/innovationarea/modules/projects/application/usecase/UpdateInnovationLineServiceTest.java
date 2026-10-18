package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UpdateInnovationLineCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.InnovationLineRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.InnovationLine;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UpdateInnovationLineServiceTest {

    @Test
    void changesVisibleDataAndActivationWithoutChangingStableCode() {
        Instant created = Instant.parse("2026-10-17T10:00:00Z");
        Instant updated = created.plusSeconds(60);
        InnovationLine line = InnovationLine.create("ENERGIA", "Energia", "Ideas", created);
        InnovationLineRepositoryPort repository = mock(InnovationLineRepositoryPort.class);
        when(repository.findById(line.id().value())).thenReturn(Optional.of(line));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var service = new UpdateInnovationLineService(repository, Clock.fixed(updated, ZoneOffset.UTC));

        var result = service.update(new UpdateInnovationLineCommand(line.id().value(), "Energia limpia",
                "Soluciones renovables", false, UUID.randomUUID()));

        assertThat(result.code()).isEqualTo("ENERGIA");
        assertThat(result.name()).isEqualTo("Energia limpia");
        assertThat(result.active()).isFalse();
        assertThat(result.createdAt()).isEqualTo(created);
        assertThat(result.updatedAt()).isEqualTo(updated);
        verify(repository).save(any());
    }

    @Test
    void rejectsMissingLine() {
        InnovationLineRepositoryPort repository = mock(InnovationLineRepositoryPort.class);
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        var service = new UpdateInnovationLineService(repository, Clock.systemUTC());

        assertThatThrownBy(() -> service.update(new UpdateInnovationLineCommand(id, "Nueva", null, true,
                UUID.randomUUID()))).isInstanceOf(BusinessException.class);
    }
}
