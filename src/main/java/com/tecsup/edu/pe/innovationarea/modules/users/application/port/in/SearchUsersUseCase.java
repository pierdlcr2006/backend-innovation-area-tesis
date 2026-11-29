package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.query.SearchUsersQuery;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserSummaryResult;

public interface SearchUsersUseCase {

    PagedResult<UserSummaryResult> search(SearchUsersQuery query);
}
