package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectsQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class SearchProjectsServiceTest {

    private final ProjectRepositoryPort repository = mock(ProjectRepositoryPort.class);
    private final SearchProjectsService service = new SearchProjectsService(repository);

    @Test
    void rejectsInvalidPageSizeBeforeQuerying() {
        assertThatThrownBy(() -> service.search(query(null, null, null, null, -1, 20)))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> service.search(query(null, null, null, null, 0, 101)))
                .isInstanceOf(BusinessException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsInvertedDateRanges() {
        LocalDate earlier = LocalDate.parse("2026-01-01");
        LocalDate later = LocalDate.parse("2026-12-31");
        assertThatThrownBy(() -> service.search(query(later, earlier, null, null, 0, 20)))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> service.search(query(null, null, later, earlier, 0, 20)))
                .isInstanceOf(BusinessException.class);
        verifyNoInteractions(repository);
    }

    private SearchProjectsQuery query(LocalDate startFrom, LocalDate endTo, LocalDate createdFrom,
                                      LocalDate createdTo, int page, int size) {
        return new SearchProjectsQuery(null, null, null, null, null, null, null, null, null,
                startFrom, endTo, null, createdFrom, createdTo, page, size, "updatedAt,desc");
    }
}
