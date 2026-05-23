package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.RoleJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataRoleRepository;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataUserRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final SpringDataUserRepository userRepository;
    private final SpringDataRoleRepository roleRepository;

    public UserPersistenceAdapter(SpringDataUserRepository userRepository, SpringDataRoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userRepository.findById(id).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return userRepository.findByEmail(email.value()).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public User save(User user) {
        Set<UUID> roleIds = user.roles().stream().map(role -> role.id()).collect(Collectors.toSet());
        Set<RoleJpaEntity> roles = roleRepository.findAllById(roleIds).stream().collect(Collectors.toSet());
        return UserPersistenceMapper.toDomain(userRepository.save(UserPersistenceMapper.toEntity(user, roles)));
    }
}
