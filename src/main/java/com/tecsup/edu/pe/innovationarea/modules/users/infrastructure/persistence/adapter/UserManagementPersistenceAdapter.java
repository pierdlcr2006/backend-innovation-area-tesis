package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.query.SearchUsersQuery;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.repository.SpringDataUserManagementUserRepository;
import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.specification.UserJpaSpecification;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
public class UserManagementPersistenceAdapter implements UserRepositoryPort {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("firstName", "lastName", "email", "campusCode", "userType", "status", "createdAt", "updatedAt");

    private final SpringDataUserManagementUserRepository userRepository;

    public UserManagementPersistenceAdapter(SpringDataUserManagementUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userRepository.findWithRolesById(id).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public Optional<User> findByInstitutionalEmail(Email email) {
        return userRepository.findByEmail(email.value()).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByInstitutionalEmail(Email email) {
        return userRepository.existsByEmail(email.value());
    }

    @Override
    public User save(User user) {
        var entity = userRepository.findById(user.id().value())
                .orElseGet(() -> UserPersistenceMapper.newEntity(user));
        UserPersistenceMapper.applyMutableFields(entity, user);
        return UserPersistenceMapper.toDomain(userRepository.saveAndFlush(entity));
    }

    @Override
    public PagedResult<User> search(SearchUsersQuery query) {
        var pageRequest = PageRequest.of(
                Math.max(query.page(), 0),
                Math.min(Math.max(query.size(), 1), 100),
                sort(query.sort())
        );
        var page = userRepository.findAll(UserJpaSpecification.from(query), pageRequest);
        return new PagedResult<>(
                page.getContent().stream().map(UserPersistenceMapper::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    private Sort sort(String sortValue) {
        if (sortValue == null || sortValue.isBlank()) {
            return Sort.by(Sort.Direction.ASC, "lastName", "firstName");
        }
        String[] parts = sortValue.split(",");
        String field = parts[0].trim();
        if (!ALLOWED_SORT_FIELDS.contains(field)) {
            field = "lastName";
        }
        Sort.Direction direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return Sort.by(direction, field);
    }
}
