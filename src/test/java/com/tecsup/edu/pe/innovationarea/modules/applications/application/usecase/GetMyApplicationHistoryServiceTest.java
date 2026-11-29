package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyApplicationHistoryQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationQueryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetMyApplicationHistoryServiceTest {

    @Test
    void normalizesStatusAndDelegatesPaginatedHistory() {
        UUID actorId = UUID.randomUUID();
        ProjectApplicationQueryPort queryPort = mock(ProjectApplicationQueryPort.class);
        when(queryPort.findHistoryByApplicantUserId(any())).thenReturn(
                new PagedResult<>(List.of(), 1, 10, 0, 0, false, true));
        var service = new GetMyApplicationHistoryService(queryPort);

        var result = service.get(new GetMyApplicationHistoryQuery(actorId, " withdrawn ", 1, 10));

        ArgumentCaptor<GetMyApplicationHistoryQuery> captor = ArgumentCaptor.forClass(GetMyApplicationHistoryQuery.class);
        verify(queryPort).findHistoryByApplicantUserId(captor.capture());
        assertThat(captor.getValue().applicantUserId()).isEqualTo(actorId);
        assertThat(captor.getValue().status()).isEqualTo("WITHDRAWN");
        assertThat(result.page()).isEqualTo(1);
    }

    @Test
    void rejectsUnknownStatusBeforeQueryingPersistence() {
        ProjectApplicationQueryPort queryPort = mock(ProjectApplicationQueryPort.class);
        var service = new GetMyApplicationHistoryService(queryPort);

        assertThatThrownBy(() -> service.get(new GetMyApplicationHistoryQuery(
                UUID.randomUUID(), "ARCHIVED", 0, 20)))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_INVALID_STATUS");

        verify(queryPort, never()).findHistoryByApplicantUserId(any());
    }
}
