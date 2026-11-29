package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "project_applications", schema = "applications")
public class ProjectApplicationJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(length = 2000)
    private String problem;

    @Column(nullable = false, length = 3000)
    private String solution;

    @Column(name = "expected_impact", length = 2000)
    private String expectedImpact;

    @Column(name = "origin_type", nullable = false, length = 40)
    private String originType;

    @Column(nullable = false, length = 40)
    private String status;

    @Column(name = "event_edition_id")
    private UUID eventEditionId;

    @Column(name = "call_id")
    private UUID callId;

    @Column(name = "challenge_id")
    private UUID challengeId;

    @Column(name = "innovation_line_code", length = 80)
    private String innovationLineCode;

    @Column(name = "campus_code", nullable = false, length = 40)
    private String campusCode;

    @Column(name = "career_code", length = 80)
    private String careerCode;

    @Column(name = "applicant_user_id", nullable = false)
    private UUID applicantUserId;

    @Column(name = "teacher_referrer_user_id")
    private UUID teacherReferrerUserId;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC")
    private List<ApplicationMemberJpaEntity> members = new ArrayList<>();

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("uploadedAt ASC")
    private List<ApplicationDocumentJpaEntity> documents = new ArrayList<>();

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("reviewedAt ASC")
    private List<ApplicationReviewJpaEntity> reviews = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getProblem() {
        return problem;
    }

    public void setProblem(String problem) {
        this.problem = problem;
    }

    public String getSolution() {
        return solution;
    }

    public void setSolution(String solution) {
        this.solution = solution;
    }

    public String getExpectedImpact() {
        return expectedImpact;
    }

    public void setExpectedImpact(String expectedImpact) {
        this.expectedImpact = expectedImpact;
    }

    public String getOriginType() {
        return originType;
    }

    public void setOriginType(String originType) {
        this.originType = originType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public UUID getEventEditionId() {
        return eventEditionId;
    }

    public void setEventEditionId(UUID eventEditionId) {
        this.eventEditionId = eventEditionId;
    }

    public UUID getCallId() {
        return callId;
    }

    public void setCallId(UUID callId) {
        this.callId = callId;
    }

    public UUID getChallengeId() {
        return challengeId;
    }

    public void setChallengeId(UUID challengeId) {
        this.challengeId = challengeId;
    }

    public String getInnovationLineCode() {
        return innovationLineCode;
    }

    public void setInnovationLineCode(String innovationLineCode) {
        this.innovationLineCode = innovationLineCode;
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

    public UUID getApplicantUserId() {
        return applicantUserId;
    }

    public void setApplicantUserId(UUID applicantUserId) {
        this.applicantUserId = applicantUserId;
    }

    public UUID getTeacherReferrerUserId() {
        return teacherReferrerUserId;
    }

    public void setTeacherReferrerUserId(UUID teacherReferrerUserId) {
        this.teacherReferrerUserId = teacherReferrerUserId;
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

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public List<ApplicationMemberJpaEntity> getMembers() {
        return members;
    }

    public void setMembers(List<ApplicationMemberJpaEntity> members) {
        this.members = members;
    }

    public List<ApplicationDocumentJpaEntity> getDocuments() {
        return documents;
    }

    public void setDocuments(List<ApplicationDocumentJpaEntity> documents) {
        this.documents = documents;
    }

    public List<ApplicationReviewJpaEntity> getReviews() {
        return reviews;
    }

    public void setReviews(List<ApplicationReviewJpaEntity> reviews) {
        this.reviews = reviews;
    }
}
