package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.redis.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.AuthCodeStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.SessionStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.UserSession;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.redis.model.RedisUserSession;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class RedisSessionStoreAdapter implements SessionStorePort, AuthCodeStorePort {

    private static final String SESSION_PREFIX = "auth:session:";
    private static final String OAUTH2_CODE_PREFIX = "auth:oauth2:code:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisSessionStoreAdapter(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void store(UserSession session) {
        RedisUserSession redisSession = new RedisUserSession(
                session.sessionId(),
                session.userId().value(),
                session.email(),
                session.roles(),
                session.permissions(),
                session.ipAddress(),
                session.userAgent(),
                session.createdAt(),
                session.expiresAt(),
                session.active()
        );
        Duration ttl = Duration.between(java.time.Instant.now(), session.expiresAt());
        redisTemplate.opsForValue().set(SESSION_PREFIX + session.sessionId(), serialize(redisSession), ttl);
    }

    @Override
    public Optional<UserSession> findById(String sessionId) {
        String value = redisTemplate.opsForValue().get(SESSION_PREFIX + sessionId);
        if (value == null) {
            return Optional.empty();
        }
        RedisUserSession redisSession = deserialize(value, RedisUserSession.class);
        return Optional.of(new UserSession(
                redisSession.sessionId(),
                new UserId(redisSession.userId()),
                redisSession.email(),
                redisSession.roles(),
                redisSession.permissions(),
                redisSession.ipAddress(),
                redisSession.userAgent(),
                redisSession.createdAt(),
                redisSession.expiresAt(),
                redisSession.active()
        ));
    }

    @Override
    public boolean isActive(String sessionId) {
        return findById(sessionId).map(UserSession::active).orElse(false);
    }

    @Override
    public void revoke(String sessionId) {
        redisTemplate.delete(SESSION_PREFIX + sessionId);
    }

    @Override
    public void store(String code, AuthResult authResult, Duration ttl) {
        redisTemplate.opsForValue().set(OAUTH2_CODE_PREFIX + code, serialize(authResult), ttl);
    }

    @Override
    public Optional<AuthResult> consume(String code) {
        String key = OAUTH2_CODE_PREFIX + code;
        String value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return Optional.empty();
        }
        redisTemplate.delete(key);
        return Optional.of(deserialize(value, AuthResult.class));
    }

    private String serialize(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize Redis value", exception);
        }
    }

    private <T> T deserialize(String value, Class<T> type) {
        try {
            return objectMapper.readValue(value, type);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not deserialize Redis value", exception);
        }
    }
}
