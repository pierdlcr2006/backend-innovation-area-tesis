package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.entity.TeamJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataTeamRepository extends JpaRepository<TeamJpaEntity, UUID>, JpaSpecificationExecutor<TeamJpaEntity> {

    @EntityGraph(attributePaths = {"members", "invitations", "projects", "participations"})
    Optional<TeamJpaEntity> findDetailedById(UUID id);

    @EntityGraph(attributePaths = {"members", "invitations", "projects", "participations"})
    @Query("""
            select t
            from TeamsTeamJpaEntity t
            join t.invitations i
            where i.id = :invitationId
            """)
    Optional<TeamJpaEntity> findDetailedByInvitationId(@Param("invitationId") UUID invitationId);
}
