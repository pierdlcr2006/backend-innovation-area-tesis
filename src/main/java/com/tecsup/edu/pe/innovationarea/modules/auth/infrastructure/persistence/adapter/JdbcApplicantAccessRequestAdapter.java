package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.ApplicantAccessRequestPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.ApplicantAccessRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcApplicantAccessRequestAdapter implements ApplicantAccessRequestPort {
    private static final String SELECT = """
            SELECT r.id, r.user_id, u.full_name, u.email, r.requested_at, r.approved_at, r.rejected_at, r.rejection_reason
            FROM auth.applicant_access_requests r JOIN auth.users u ON u.id = r.user_id
            """;
    private static final RowMapper<ApplicantAccessRequest> MAPPER = (rs, row) -> {
        Timestamp approved = rs.getTimestamp("approved_at");
        Timestamp rejected = rs.getTimestamp("rejected_at");
        return new ApplicantAccessRequest(rs.getObject("id", UUID.class), rs.getObject("user_id", UUID.class),
                rs.getString("full_name"), rs.getString("email"), rs.getTimestamp("requested_at").toInstant(),
                approved == null ? null : approved.toInstant(), rejected == null ? null : rejected.toInstant(),
                rs.getString("rejection_reason"));
    };
    private final JdbcTemplate jdbc;

    public JdbcApplicantAccessRequestAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<ApplicantAccessRequest> findByUser(UUID userId) {
        return jdbc.query(SELECT + " WHERE r.user_id = ? ORDER BY r.requested_at DESC, r.id DESC LIMIT 1", MAPPER, userId).stream().findFirst();
    }

    public Optional<ApplicantAccessRequest> lockById(UUID requestId) {
        return jdbc.query(SELECT + " WHERE r.id = ? FOR UPDATE OF r", MAPPER, requestId).stream().findFirst();
    }

    public boolean create(UUID requestId, UUID userId) {
        return jdbc.update("""
                INSERT INTO auth.applicant_access_requests (id, user_id) VALUES (?, ?)
                ON CONFLICT (user_id) WHERE rejected_at IS NULL DO NOTHING
                """, requestId, userId) == 1;
    }

    public List<ApplicantAccessRequest> findPending(long offset, int limit) {
        return jdbc.query(SELECT + " WHERE r.approved_at IS NULL AND r.rejected_at IS NULL ORDER BY r.requested_at, r.id LIMIT ? OFFSET ?",
                MAPPER, limit, offset);
    }

    public long countPending() {
        return jdbc.queryForObject("SELECT count(*) FROM auth.applicant_access_requests WHERE approved_at IS NULL AND rejected_at IS NULL",
                Long.class);
    }

    public boolean grantApplicantRole(UUID userId) {
        var roleIds = jdbc.query("""
                SELECT r.id FROM auth.roles r CROSS JOIN auth.users u
                WHERE r.code = 'APPLICANT' AND r.active AND u.id = ? AND u.status = 'ACTIVE'
                FOR SHARE OF r, u
                """, (rs, row) -> rs.getObject("id", UUID.class), userId);
        if (roleIds.isEmpty()) return false;
        jdbc.update("INSERT INTO auth.user_roles (user_id, role_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
                userId, roleIds.getFirst());
        return true;
    }

    public void reject(UUID requestId, UUID actorId, String reason) {
        jdbc.update("""
                UPDATE auth.applicant_access_requests
                SET rejected_at = now(), rejected_by = ?, rejection_reason = ? WHERE id = ?
                """, actorId, reason, requestId);
    }

    public void approve(UUID requestId, UUID actorId) {
        jdbc.update("UPDATE auth.applicant_access_requests SET approved_at = now(), approved_by = ? WHERE id = ?",
                actorId, requestId);
    }
}
