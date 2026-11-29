package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result;

import java.util.List;

public record PagedResult<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
