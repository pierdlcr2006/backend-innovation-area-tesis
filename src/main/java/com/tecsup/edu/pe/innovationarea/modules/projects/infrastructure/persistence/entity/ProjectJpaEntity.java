package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStatus;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity(name = "ProjectsProjectJpaEntity")
@Table(name = "projects", schema = "projects")
public class ProjectJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(name = "executive_summary", length = 1200)
    private String executiveSummary;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "innovation_line_id", nullable = false)
    private InnovationLineJpaEntity innovationLine;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProjectStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProjectVisibility visibility;

    @Column(name = "campus_code", nullable = false, length = 40)
    private String campusCode;

    @Column(name = "career_code", nullable = false, length = 40)
    private String careerCode;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(nullable = false)
    private int version;

    @Column(length = 700)
    private String tags;

    @Column(nullable = false)
    private boolean deleted;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectMemberJpaEntity> members = new LinkedHashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectStageJpaEntity> stages = new LinkedHashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectDocumentJpaEntity> documents = new LinkedHashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectEvaluationJpaEntity> evaluations = new LinkedHashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectCommentJpaEntity> comments = new LinkedHashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectTimelineEventJpaEntity> timelineEvents = new LinkedHashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectKpiJpaEntity> kpis = new LinkedHashSet<>();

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

    public String getExecutiveSummary() {
        return executiveSummary;
    }

    public void setExecutiveSummary(String executiveSummary) {
        this.executiveSummary = executiveSummary;
    }

    public InnovationLineJpaEntity getInnovationLine() {
        return innovationLine;
    }

    public void setInnovationLine(InnovationLineJpaEntity innovationLine) {
        this.innovationLine = innovationLine;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public ProjectVisibility getVisibility() {
        return visibility;
    }

    public void setVisibility(ProjectVisibility visibility) {
        this.visibility = visibility;
    }

    public String getCampusCode() {
        return campusCode;
    }

    public void setCampusCode(String campusCode) {
        this.campusCode = campusCode;
    }

    public String getCareerCode() {
        return careerCode;
    }

    public void setCareerCode(String careerCode) {
        this.careerCode = careerCode;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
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

    public Set<ProjectMemberJpaEntity> getMembers() {
        return members;
    }

    public void setMembers(Set<ProjectMemberJpaEntity> members) {
        this.members = members;
    }

    public Set<ProjectStageJpaEntity> getStages() {
        return stages;
    }

    public void setStages(Set<ProjectStageJpaEntity> stages) {
        this.stages = stages;
    }

    public Set<ProjectDocumentJpaEntity> getDocuments() {
        return documents;
    }

    public void setDocuments(Set<ProjectDocumentJpaEntity> documents) {
        this.documents = documents;
    }

    public Set<ProjectEvaluationJpaEntity> getEvaluations() {
        return evaluations;
    }

    public void setEvaluations(Set<ProjectEvaluationJpaEntity> evaluations) {
        this.evaluations = evaluations;
    }

    public Set<ProjectCommentJpaEntity> getComments() {
        return comments;
    }

    public void setComments(Set<ProjectCommentJpaEntity> comments) {
        this.comments = comments;
    }

    public Set<ProjectTimelineEventJpaEntity> getTimelineEvents() {
        return timelineEvents;
    }

    public void setTimelineEvents(Set<ProjectTimelineEventJpaEntity> timelineEvents) {
        this.timelineEvents = timelineEvents;
    }

    public Set<ProjectKpiJpaEntity> getKpis() {
        return kpis;
    }

    public void setKpis(Set<ProjectKpiJpaEntity> kpis) {
        this.kpis = kpis;
    }
}
