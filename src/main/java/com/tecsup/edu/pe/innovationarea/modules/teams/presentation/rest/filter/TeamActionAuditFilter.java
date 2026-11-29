package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.filter;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamActionAuditPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.util.Set;
import java.util.UUID;

@Component
@Profile("!test")
@Order(Ordered.LOWEST_PRECEDENCE - 10)
public class TeamActionAuditFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeamActionAuditFilter.class);
    private static final Set<String> MUTATING_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final TeamActionAuditPort audit;
    private final Clock clock;

    public TeamActionAuditFilter(TeamActionAuditPort audit, Clock clock) {
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!MUTATING_METHODS.contains(request.getMethod())) {
            return true;
        }
        String path = request.getServletPath();
        return !path.startsWith("/v1/teams/") && !path.equals("/v1/teams")
                && !path.matches("/v1/applications/[0-9a-fA-F-]{36}/team");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long start = System.nanoTime();
        boolean completed = false;
        try {
            chain.doFilter(request, response);
            completed = true;
        } finally {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            UUID actorId = authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser actor
                    ? actor.id() : null;
            try {
                int status = completed || response.getStatus() >= 400 ? response.getStatus() : 500;
                audit.record(actorId, request.getMethod(), request.getServletPath(), status,
                        Math.max(0, (System.nanoTime() - start) / 1_000_000), clock.instant());
            } catch (RuntimeException exception) {
                LOGGER.error("No se pudo auditar la accion de equipo {} {}", request.getMethod(),
                        request.getServletPath(), exception);
            }
        }
    }
}
