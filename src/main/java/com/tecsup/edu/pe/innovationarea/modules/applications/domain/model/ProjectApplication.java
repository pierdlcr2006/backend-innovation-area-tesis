package com.tecsup.edu.pe.innovationarea.modules.applications.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ProjectApplication {

    private final UUID id;
    private String title;
    private String problem;
    private String solution;
    private String expectedImpact;
    private ApplicationOriginType originType;
    private ApplicationStatus status;
    private UUID eventEditionId;
    private UUID callId;
    private UUID challengeId;
    private String innovationLineCode;
    private String campusCode;
    private String careerCode;
    private UUID applicantUserId;
    private UUID teacherReferrerUserId;
    private UUID createdBy;
    private UUID updatedBy;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant submittedAt;
    private final List<ApplicationMember> members;
    private final List<ApplicationDocument> documents;
    private final List<ApplicationReview> reviews;

    public ProjectApplication(UUID id, String title, String problem, String solution, String expectedImpact,
                              ApplicationOriginType originType, ApplicationStatus status, UUID eventEditionId,
                              UUID callId, UUID challengeId, String innovationLineCode, String campusCode,
                              String careerCode, UUID applicantUserId, UUID teacherReferrerUserId, UUID createdBy,
                              UUID updatedBy, Instant createdAt, Instant updatedAt, Instant submittedAt,
                              List<ApplicationMember> members, List<ApplicationDocument> documents,
                              List<ApplicationReview> reviews) {
        this.id = Objects.requireNonNull(id, "Application id is required");
        this.title = requireText(title, "Application title is required");
        this.problem = blankToNull(problem);
        this.solution = requireText(solution, "Application solution is required");
        this.expectedImpact = blankToNull(expectedImpact);
        this.originType = Objects.requireNonNull(originType, "Application origin type is required");
        this.status = Objects.requireNonNull(status, "Application status is required");
        this.eventEditionId = eventEditionId;
        this.callId = callId;
        this.challengeId = challengeId;
        this.innovationLineCode = blankToNull(innovationLineCode);
        this.campusCode = requireText(campusCode, "Application campus is required");
        this.careerCode = blankToNull(careerCode);
        this.applicantUserId = Objects.requireNonNull(applicantUserId, "Application applicant is required");
        this.teacherReferrerUserId = teacherReferrerUserId;
        this.createdBy = Objects.requireNonNull(createdBy, "Application creator is required");
        this.updatedBy = Objects.requireNonNull(updatedBy, "Application updater is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Application created date is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Application updated date is required");
        this.submittedAt = submittedAt;
        this.members = new ArrayList<>(Objects.requireNonNullElse(members, List.of()));
        this.documents = new ArrayList<>(Objects.requireNonNullElse(documents, List.of()));
        this.reviews = new ArrayList<>(Objects.requireNonNullElse(reviews, List.of()));
        validateOrigin();
    }

    public static ProjectApplication create(String title, String problem, String solution, String expectedImpact,
                                            ApplicationOriginType originType, UUID eventEditionId, UUID callId,
                                            UUID challengeId, String innovationLineCode, String campusCode,
                                            String careerCode, UUID applicantUserId, UUID teacherReferrerUserId,
                                            List<ApplicationMember> members, UUID actorId, Instant now) {
        ApplicationStatus initialStatus = ApplicationStatus.DRAFT;
        return new ProjectApplication(UUID.randomUUID(), title, problem, solution, expectedImpact, originType,
                initialStatus, eventEditionId, callId, challengeId, innovationLineCode, campusCode, careerCode,
                applicantUserId, teacherReferrerUserId, actorId, actorId, now, now, null, members, List.of(), List.of());
    }

    public void submit(UUID actorId, Instant now, ApplicationLifecyclePolicy lifecyclePolicy) {
        ensureApplicant(actorId);
        ensureHasMembers();
        ensureHasProposalDocument();
        if (status == ApplicationStatus.OBSERVED) {
            Instant lastObservation = reviews.stream()
                    .filter(review -> review.decision() == ApplicationStatus.OBSERVED)
                    .map(ApplicationReview::reviewedAt)
                    .max(Instant::compareTo)
                    .orElseThrow(() -> new BusinessException("APPLICATION_OBSERVATION_NOT_FOUND", "No existe una observacion para reenviar"));
            if (!updatedAt.isAfter(lastObservation) || !Objects.equals(updatedBy, actorId)) {
                throw new BusinessException("APPLICATION_CORRECTION_REQUIRED",
                        "Corrige la propuesta o adjunta un documento antes de reenviar la postulacion");
            }
        }
        lifecyclePolicy.ensureCanTransition(status, ApplicationStatus.SUBMITTED);
        this.status = ApplicationStatus.SUBMITTED;
        this.submittedAt = now;
        touch(actorId, now);
    }

    public void resubmit(UUID actorId, Instant now, ApplicationLifecyclePolicy lifecyclePolicy) {
        ensureApplicant(actorId);
        if (status != ApplicationStatus.OBSERVED) {
            throw new BusinessException("APPLICATION_NOT_OBSERVED", "Solo se puede reenviar una postulacion observada");
        }
        submit(actorId, now, lifecyclePolicy);
    }

    public void sendOnCreate(UUID actorId, Instant now, ApplicationLifecyclePolicy lifecyclePolicy) {
        if (originType == ApplicationOriginType.TEACHER_REFERRAL) {
            if (!Objects.equals(actorId, teacherReferrerUserId)) {
                throw new BusinessException("APPLICATION_TEACHER_ACTOR_MISMATCH",
                        "Solo el docente referente puede enviar esta postulacion");
            }
        } else {
            ensureApplicant(actorId);
        }
        ensureHasMembers();
        ensureHasProposalDocument();
        if (status != ApplicationStatus.DRAFT) {
            throw new BusinessException("APPLICATION_INVALID_STATUS_TRANSITION",
                    "Application cannot be submitted from status " + status);
        }
        lifecyclePolicy.ensureCanTransition(status, ApplicationStatus.SUBMITTED);
        this.status = ApplicationStatus.SUBMITTED;
        this.submittedAt = now;
        touch(actorId, now);
    }

    public void markUnderReview(UUID reviewerId, String comments, Integer score, Instant now,
                                ApplicationLifecyclePolicy lifecyclePolicy) {
        lifecyclePolicy.ensureCanTransition(status, ApplicationStatus.UNDER_REVIEW);
        this.status = ApplicationStatus.UNDER_REVIEW;
        addReview(reviewerId, ApplicationStatus.UNDER_REVIEW, score, comments, now);
        touch(reviewerId, now);
    }

    public void observe(UUID reviewerId, String comments, Instant now,
                        ApplicationLifecyclePolicy lifecyclePolicy) {
        if (comments == null || comments.isBlank() || comments.length() > 2000) {
            throw new BusinessException("APPLICATION_OBSERVATION_REQUIRED",
                    "La observacion debe incluir un comentario de hasta 2000 caracteres");
        }
        lifecyclePolicy.ensureCanTransition(status, ApplicationStatus.OBSERVED);
        this.status = ApplicationStatus.OBSERVED;
        addReview(reviewerId, ApplicationStatus.OBSERVED, null, comments, now);
        touch(reviewerId, now);
    }

    public void preselect(UUID reviewerId, String comments, Integer score, Instant now,
                          ApplicationLifecyclePolicy lifecyclePolicy) {
        lifecyclePolicy.ensureCanTransition(status, ApplicationStatus.PRE_SELECTED);
        this.status = ApplicationStatus.PRE_SELECTED;
        addReview(reviewerId, ApplicationStatus.PRE_SELECTED, score, comments, now);
        touch(reviewerId, now);
    }

    public void accept(UUID reviewerId, String comments, Integer score, Instant now,
                       ApplicationLifecyclePolicy lifecyclePolicy) {
        lifecyclePolicy.ensureCanTransition(status, ApplicationStatus.ACCEPTED);
        this.status = ApplicationStatus.ACCEPTED;
        addReview(reviewerId, ApplicationStatus.ACCEPTED, score, comments, now);
        touch(reviewerId, now);
    }

    public void reject(UUID reviewerId, String comments, Integer score, Instant now,
                       ApplicationLifecyclePolicy lifecyclePolicy) {
        lifecyclePolicy.ensureCanTransition(status, ApplicationStatus.REJECTED);
        this.status = ApplicationStatus.REJECTED;
        addReview(reviewerId, ApplicationStatus.REJECTED, score, comments, now);
        touch(reviewerId, now);
    }

    public void markConverted(UUID actorId, Instant now, ApplicationLifecyclePolicy lifecyclePolicy) {
        lifecyclePolicy.ensureCanTransition(status, ApplicationStatus.CONVERTED_TO_PROJECT);
        this.status = ApplicationStatus.CONVERTED_TO_PROJECT;
        touch(actorId, now);
    }

    public void withdraw(UUID actorId, Instant now, ApplicationLifecyclePolicy lifecyclePolicy) {
        ensureApplicant(actorId);
        lifecyclePolicy.ensureCanTransition(status, ApplicationStatus.WITHDRAWN);
        this.status = ApplicationStatus.WITHDRAWN;
        touch(actorId, now);
    }

    public void addDocument(String fileName, String fileUrl, String contentType, long fileSize,
                            ApplicationDocumentType type, UUID actorId, Instant now) {
        ensureEditable(actorId);
        addDocumentEntry(fileName, fileUrl, contentType, fileSize, type, actorId, now);
    }

    public void addInitialProposalDocument(String fileName, String fileUrl, String contentType, long fileSize,
                                           UUID actorId, Instant now) {
        ensureApplicant(actorId);
        if (!documents.isEmpty()) {
            throw new BusinessException("APPLICATION_DOCUMENT_ALREADY_EXISTS", "Initial proposal document already exists");
        }
        addDocumentEntry(fileName, fileUrl, contentType, fileSize, ApplicationDocumentType.PROPOSAL, actorId, now);
    }

    private void addDocumentEntry(String fileName, String fileUrl, String contentType, long fileSize,
                                  ApplicationDocumentType type, UUID actorId, Instant now) {
        this.documents.add(ApplicationDocument.create(fileName, fileUrl, contentType, fileSize, type, actorId, now));
        touch(actorId, now);
    }

    public void updateProposal(String title, String problem, String solution, String expectedImpact,
                               String campusCode, String careerCode, List<ApplicationMember> members,
                               UUID actorId, Instant now) {
        ensureEditable(actorId);
        String newTitle = requireText(title, "Application title is required");
        String newSolution = requireText(solution, "Application solution is required");
        String newCampusCode = requireText(campusCode, "Application campus is required");
        List<ApplicationMember> newMembers = List.copyOf(Objects.requireNonNullElse(members, List.of()));
        if (newMembers.isEmpty()) {
            throw new BusinessException("APPLICATION_MEMBERS_REQUIRED", "La postulacion debe tener integrantes");
        }
        this.title = newTitle;
        this.problem = blankToNull(problem);
        this.solution = newSolution;
        this.expectedImpact = blankToNull(expectedImpact);
        this.campusCode = newCampusCode;
        this.careerCode = blankToNull(careerCode);
        this.members.clear();
        this.members.addAll(newMembers);
        touch(actorId, now);
    }

    public void ensureEditableBy(UUID actorId) {
        ensureEditable(actorId);
    }

    public void ensureVisibleByParticipant(UUID actorId) {
        ensureApplicant(actorId);
    }

    public UUID id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String problem() {
        return problem;
    }

    public String solution() {
        return solution;
    }

    public String expectedImpact() {
        return expectedImpact;
    }

    public ApplicationOriginType originType() {
        return originType;
    }

    public ApplicationStatus status() {
        return status;
    }

    public UUID eventEditionId() {
        return eventEditionId;
    }

    public UUID callId() {
        return callId;
    }

    public UUID challengeId() {
        return challengeId;
    }

    public String innovationLineCode() {
        return innovationLineCode;
    }

    public String campusCode() {
        return campusCode;
    }

    public String careerCode() {
        return careerCode;
    }

    public UUID applicantUserId() {
        return applicantUserId;
    }

    public UUID teacherReferrerUserId() {
        return teacherReferrerUserId;
    }

    public UUID createdBy() {
        return createdBy;
    }

    public UUID updatedBy() {
        return updatedBy;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public Instant submittedAt() {
        return submittedAt;
    }

    public List<ApplicationMember> members() {
        return Collections.unmodifiableList(members);
    }

    public List<ApplicationDocument> documents() {
        return Collections.unmodifiableList(documents);
    }

    public List<ApplicationReview> reviews() {
        return Collections.unmodifiableList(reviews);
    }

    private void validateOrigin() {
        if (originType == ApplicationOriginType.OPEN_CALL && callId == null) {
            throw new BusinessException("APPLICATION_CALL_REQUIRED", "Open call applications require a call id");
        }
        if (originType == ApplicationOriginType.CHALLENGE && challengeId == null) {
            throw new BusinessException("APPLICATION_CHALLENGE_REQUIRED", "Challenge applications require a challenge id");
        }
        if (originType == ApplicationOriginType.TEACHER_REFERRAL && teacherReferrerUserId == null) {
            throw new BusinessException("APPLICATION_TEACHER_REQUIRED", "Teacher referral applications require a teacher referrer");
        }
    }

    private void ensureHasMembers() {
        if (members.isEmpty()) {
            throw new BusinessException("APPLICATION_MEMBERS_REQUIRED", "Application must include at least one member");
        }
    }

    private void ensureHasProposalDocument() {
        boolean hasProposal = documents.stream().anyMatch(document -> document.documentType() == ApplicationDocumentType.PROPOSAL);
        if (!hasProposal) {
            throw new BusinessException("APPLICATION_PROPOSAL_DOCUMENT_REQUIRED", "Application must include a proposal document before submit");
        }
    }

    private void ensureEditable(UUID actorId) {
        ensureApplicant(actorId);
        if (status != ApplicationStatus.SUBMITTED && status != ApplicationStatus.OBSERVED) {
            throw new BusinessException("APPLICATION_NOT_EDITABLE", "Application cannot be edited in status " + status);
        }
    }

    private void ensureApplicant(UUID actorId) {
        if (!applicantUserId.equals(actorId) && !Objects.equals(teacherReferrerUserId, actorId)) {
            throw new BusinessException("APPLICATION_FORBIDDEN", "Only the applicant or teacher referrer can perform this action");
        }
    }

    private void addReview(UUID reviewerId, ApplicationStatus decision, Integer score, String comments, Instant now) {
        this.reviews.add(ApplicationReview.create(reviewerId, decision, score, comments, now));
    }

    private void touch(UUID actorId, Instant now) {
        this.updatedBy = actorId;
        this.updatedAt = now;
    }

    public static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("APPLICATION_VALIDATION_ERROR", message);
        }
        return value.trim();
    }

    public static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
