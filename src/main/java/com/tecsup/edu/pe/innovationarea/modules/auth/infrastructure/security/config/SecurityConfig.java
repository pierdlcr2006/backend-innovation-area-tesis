package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.config;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.jwt.JwtAccessDeniedHandler;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.jwt.JwtAuthenticationEntryPoint;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.jwt.JwtAuthenticationFilter;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.oauth2.GoogleOAuth2UserService;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.oauth2.OAuth2AuthenticationFailureHandler;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.oauth2.OAuth2AuthenticationSuccessHandler;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.oauth2.OAuth2AuthorizationRequestCookieRepository;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            JwtAuthenticationEntryPoint authenticationEntryPoint,
            JwtAccessDeniedHandler accessDeniedHandler,
            GoogleOAuth2UserService googleOAuth2UserService,
            OAuth2AuthenticationSuccessHandler oauth2SuccessHandler,
            OAuth2AuthenticationFailureHandler oauth2FailureHandler,
            OAuth2AuthorizationRequestCookieRepository authorizationRequestCookieRepository
    ) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {
                })
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ASYNC, DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/auth/login", "/v1/auth/refresh", "/v1/auth/oauth2/exchange", "/v1/auth/mfa/challenge/verify", "/v1/auth/password/forgot", "/v1/auth/password/reset").permitAll()
                        .requestMatchers("/oauth2/**", "/login/oauth2/**", "/actuator/health", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/error", "/error/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2
                        .authorizationEndpoint(endpoint -> endpoint.authorizationRequestRepository(authorizationRequestCookieRepository))
                        .userInfoEndpoint(userInfo -> userInfo.userService(googleOAuth2UserService))
                        .successHandler(oauth2SuccessHandler)
                        .failureHandler(oauth2FailureHandler)
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
