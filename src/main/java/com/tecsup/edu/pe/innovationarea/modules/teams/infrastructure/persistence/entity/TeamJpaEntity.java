package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.entity;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity(name = "TeamsTeamJpaEntity")
@Table(name = "teams", schema = "teams")
public class TeamJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(length = 1200)
    private String description;

    @Column(name = "campus_code", nullable = false, length = 40)
    private String campusCode;

    @Column(length = 700)
    private String tags;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TeamStatus status;

    @Column(nullable = false)
    private boolean deleted;

    @Column(nullable = false)
    private int version;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TeamMemberJpaEntity> members = new LinkedHashSet<>();

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TeamInvitationJpaEntity> invitations = new LinkedHashSet<>();

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TeamProjectJpaEntity> projects = new LinkedHashSet<>();

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TeamParticipationJpaEntity> participations = new LinkedHashSet<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCampusCode() {
        return campusCode;
    }

    public void setCampusCode(String campusCode) {
        this.campusCode = campusCode;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public TeamStatus getStatus() {
        return status;
    }

    public void setStatus(TeamStatus status) {
        this.status = status;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }

    public UUID getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(UUID updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<TeamMemberJpaEntity> getMembers() {
        return members;
    }

    public void setMembers(Set<TeamMemberJpaEntity> members) {
        this.members = members;
    }

    public Set<TeamInvitationJpaEntity> getInvitations() {
        return invitations;
    }

    public void setInvitations(Set<TeamInvitationJpaEntity> invitations) {
        this.invitations = invitations;
    }

    public Set<TeamProjectJpaEntity> getProjects() {
        return projects;
    }

    public void setProjects(Set<TeamProjectJpaEntity> projects) {
        this.projects = projects;
    }

    public Set<TeamParticipationJpaEntity> getParticipations() {
        return participations;
    }

    public void setParticipations(Set<TeamParticipationJpaEntity> participations) {
        this.participations = participations;
    }
}
