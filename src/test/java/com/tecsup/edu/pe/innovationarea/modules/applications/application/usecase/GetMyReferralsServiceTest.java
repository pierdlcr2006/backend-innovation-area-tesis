package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyReferralsQuery;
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

class GetMyReferralsServiceTest {

    @Test
    void normalizesStatusAndKeepsTeacherScope() {
        UUID teacher = UUID.randomUUID();
        var port = mock(ProjectApplicationQueryPort.class);
        when(port.findReferralsByTeacherUserId(any())).thenReturn(new PagedResult<>(List.of(), 0, 20, 0, 0, true, true));

        new GetMyReferralsService(port).get(new GetMyReferralsQuery(teacher, " observed ", 0, 20));

        var captor = ArgumentCaptor.forClass(GetMyReferralsQuery.class);
        verify(port).findReferralsByTeacherUserId(captor.capture());
        assertThat(captor.getValue().teacherUserId()).isEqualTo(teacher);
        assertThat(captor.getValue().status()).isEqualTo("OBSERVED");
    }

    @Test
    void rejectsUnknownStatus() {
        var port = mock(ProjectApplicationQueryPort.class);
        assertThatThrownBy(() -> new GetMyReferralsService(port).get(
                new GetMyReferralsQuery(UUID.randomUUID(), "INVALID", 0, 20)))
                .isInstanceOf(BusinessException.class).extracting("code").isEqualTo("APPLICATION_INVALID_STATUS");
        verify(port, never()).findReferralsByTeacherUserId(any());
    }
}
