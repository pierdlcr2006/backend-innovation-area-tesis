package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.query.SearchUsersQuery;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;

import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {

    Optional<User> findById(UUID id);

    Optional<User> findByInstitutionalEmail(Email email);

    boolean existsByInstitutionalEmail(Email email);

    User save(User user);

    PagedResult<User> search(SearchUsersQuery query);
}
