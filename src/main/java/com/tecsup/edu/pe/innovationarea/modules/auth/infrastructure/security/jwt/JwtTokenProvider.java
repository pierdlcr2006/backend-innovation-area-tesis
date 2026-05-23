package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.jwt;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.TokenResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.config.JwtConfigProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {

    private final JwtConfigProperties properties;
    private final Clock clock;
    private final SecretKey signingKey;

    public JwtTokenProvider(JwtConfigProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.signingKey = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public TokenResult generate(User user, String sessionId) {
        Instant now = clock.instant();
        Instant expiresAt = now.plusMillis(properties.accessTokenExpiration());

        String token = Jwts.builder()
                .subject(user.id().value().toString())
                .claim("email", user.email().value())
                .claim("sid", sessionId)
                .claim("roles", user.roleCodes())
                .claim("permissions", user.permissionCodes())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();

        return new TokenResult(token, properties.accessTokenExpiration() / 1000);
    }

    public AuthenticatedUser parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return new AuthenticatedUser(
                UUID.fromString(claims.getSubject()),
                claims.get("email", String.class),
                claims.get("sid", String.class),
                claimSet(claims, "roles"),
                claimSet(claims, "permissions")
        );
    }

    private Set<String> claimSet(Claims claims, String name) {
        Object value = claims.get(name);
        if (value instanceof Collection<?> collection) {
            return collection.stream().map(String::valueOf).collect(Collectors.toSet());
        }
        return Set.of();
    }
}
