package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.user;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamGroupingCandidatePort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class JdbcTeamGroupingCandidateAdapter implements TeamGroupingCandidatePort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcTeamGroupingCandidateAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<GroupingCandidate> suggest(UUID teamId, UUID leaderId, String campusCode, String careerCode, String areaCode, int limit) {
        var params = new MapSqlParameterSource()
                .addValue("teamId", teamId)
                .addValue("leaderId", leaderId)
                .addValue("campusCode", campusCode)
                .addValue("careerCode", careerCode)
                .addValue("areaCode", areaCode)
                .addValue("limit", limit);
        return jdbc.query("""
                SELECT u.id, CONCAT_WS(' ', u.first_name, u.last_name) AS full_name,
                       u.email, u.campus_code, u.career_code, u.area_code, u.photo_url,
                       (CASE WHEN u.campus_code = :campusCode THEN 50 ELSE 0 END
                        + CASE WHEN u.career_code = COALESCE(:careerCode,
                               (SELECT leader.career_code FROM auth.users leader WHERE leader.id = :leaderId))
                               THEN 30 ELSE 0 END
                        + CASE WHEN u.area_code = COALESCE(:areaCode, '') THEN 20 ELSE 0 END) AS affinity_score
                  FROM auth.users u
                 WHERE u.status = 'ACTIVE'
                   AND u.user_type = 'STUDENT'
                   AND u.id <> :leaderId
                   AND NOT EXISTS (SELECT 1 FROM teams.team_members member
                                    WHERE member.team_id = :teamId AND member.user_id = u.id AND member.active = TRUE)
                   AND NOT EXISTS (SELECT 1 FROM teams.team_invitations invitation
                                    WHERE invitation.team_id = :teamId AND invitation.invited_user_id = u.id
                                      AND invitation.status = 'PENDING' AND invitation.expires_at > CURRENT_TIMESTAMP)
              ORDER BY affinity_score DESC, full_name ASC, u.id ASC
                 LIMIT :limit
                """, params, (rs, rowNum) -> new GroupingCandidate(
                rs.getObject("id", UUID.class), rs.getString("full_name"), rs.getString("email"),
                rs.getString("campus_code"), rs.getString("career_code"), rs.getString("area_code"),
                rs.getString("photo_url"), rs.getInt("affinity_score")));
    }
}
