package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.Email;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepositoryPort userRepository;

    public CustomUserDetailsService(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByEmail(new Email(username))
                .map(user -> new AuthenticatedUser(user.id().value(), user.email().value(), null, user.roleCodes(), user.permissionCodes()))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
