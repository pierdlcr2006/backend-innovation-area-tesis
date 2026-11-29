package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.filter;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamActionAuditPort;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.eq;

class TeamActionAuditFilterTest {

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void recordsMutatingTeamActionWithoutRequestBody() throws Exception {
        UUID actorId = UUID.randomUUID();
        var principal = new AuthenticatedUser(actorId, "owner@tecsup.edu.pe", "session-s11",
                Set.of("STUDENT"), Set.of("TEAM_UPDATE"));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities()));
        TeamActionAuditPort audit = mock(TeamActionAuditPort.class);
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        var filter = new TeamActionAuditFilter(audit, Clock.fixed(now, ZoneOffset.UTC));
        var request = new MockHttpServletRequest("PUT", "/v1/teams/" + UUID.randomUUID());
        request.setServletPath(request.getRequestURI());

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        verify(audit).record(eq(actorId), eq("PUT"), eq(request.getServletPath()), eq(200), anyLong(), eq(now));
    }

    @Test
    void ignoresReadOnlyRequests() throws Exception {
        TeamActionAuditPort audit = mock(TeamActionAuditPort.class);
        var filter = new TeamActionAuditFilter(audit, Clock.systemUTC());
        var request = new MockHttpServletRequest("GET", "/v1/teams");
        request.setServletPath("/v1/teams");

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        verify(audit, never()).record(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyInt(), anyLong(),
                org.mockito.ArgumentMatchers.any());
    }
}
