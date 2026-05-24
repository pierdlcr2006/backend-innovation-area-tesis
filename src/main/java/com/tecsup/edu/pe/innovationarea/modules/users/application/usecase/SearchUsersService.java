package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.query.SearchUsersQuery;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.SearchUsersUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchUsersService implements SearchUsersUseCase {

    private final UserRepositoryPort userRepository;

    public SearchUsersService(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<UserSummaryResult> search(SearchUsersQuery query) {
        return UserApplicationMapper.toSummaryPage(userRepository.search(query));
    }
}
