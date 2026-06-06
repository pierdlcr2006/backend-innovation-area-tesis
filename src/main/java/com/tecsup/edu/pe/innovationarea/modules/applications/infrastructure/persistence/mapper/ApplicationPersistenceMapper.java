package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.mapper;

import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationDocument;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationDocumentType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationReview;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.entity.ApplicationDocumentJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.entity.ApplicationMemberJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.entity.ApplicationReviewJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.entity.ProjectApplicationJpaEntity;

import java.util.ArrayList;

public final class ApplicationPersistenceMapper {

    private ApplicationPersistenceMapper() {
    }

    public static ProjectApplication toDomain(ProjectApplicationJpaEntity entity) {
        return new ProjectApplication(
                entity.getId(),
                entity.getTitle(),
                entity.getProblem(),
                entity.getSolution(),
                entity.getExpectedImpact(),
                ApplicationOriginType.valueOf(entity.getOriginType()),
                ApplicationStatus.valueOf(entity.getStatus()),
                entity.getEventEditionId(),
                entity.getCallId(),
                entity.getChallengeId(),
                entity.getInnovationLineCode(),
                entity.getCampusCode(),
                entity.getCareerCode(),
                entity.getApplicantUserId(),
                entity.getTeacherReferrerUserId(),
                entity.getCreatedBy(),
                entity.getUpdatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getSubmittedAt(),
                entity.getMembers().stream().map(ApplicationPersistenceMapper::toDomain).toList(),
                entity.getDocuments().stream().map(ApplicationPersistenceMapper::toDomain).toList(),
                entity.getReviews().stream().map(ApplicationPersistenceMapper::toDomain).toList()
        );
    }

    public static ProjectApplicationJpaEntity toEntity(ProjectApplication domain) {
        ProjectApplicationJpaEntity entity = new ProjectApplicationJpaEntity();
        entity.setId(domain.id());
        entity.setTitle(domain.title());
        entity.setProblem(domain.problem());
        entity.setSolution(domain.solution());
        entity.setExpectedImpact(domain.expectedImpact());
        entity.setOriginType(domain.originType().name());
        entity.setStatus(domain.status().name());
        entity.setEventEditionId(domain.eventEditionId());
        entity.setCallId(domain.callId());
        entity.setChallengeId(domain.challengeId());
        entity.setInnovationLineCode(domain.innovationLineCode());
        entity.setCampusCode(domain.campusCode());
        entity.setCareerCode(domain.careerCode());
        entity.setApplicantUserId(domain.applicantUserId());
        entity.setTeacherReferrerUserId(domain.teacherReferrerUserId());
        entity.setCreatedBy(domain.createdBy());
        entity.setUpdatedBy(domain.updatedBy());
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());
        entity.setSubmittedAt(domain.submittedAt());
        entity.setMembers(new ArrayList<>(domain.members().stream().map(member -> toEntity(member, entity)).toList()));
        entity.setDocuments(new ArrayList<>(domain.documents().stream().map(document -> toEntity(document, entity)).toList()));
        entity.setReviews(new ArrayList<>(domain.reviews().stream().map(review -> toEntity(review, entity)).toList()));
        return entity;
    }

    private static ApplicationMember toDomain(ApplicationMemberJpaEntity entity) {
        return new ApplicationMember(entity.getId(), entity.getUserId(), entity.getCreatedAt());
    }

    private static ApplicationMemberJpaEntity toEntity(ApplicationMember domain, ProjectApplicationJpaEntity application) {
        ApplicationMemberJpaEntity entity = new ApplicationMemberJpaEntity();
        entity.setId(domain.id());
        entity.setApplication(application);
        entity.setUserId(domain.userId());
        entity.setCreatedAt(domain.createdAt());
        return entity;
    }

    private static ApplicationDocument toDomain(ApplicationDocumentJpaEntity entity) {
        return new ApplicationDocument(entity.getId(), entity.getFileName(), entity.getFileUrl(), entity.getContentType(),
                entity.getFileSize(), ApplicationDocumentType.valueOf(entity.getDocumentType()), entity.getUploadedBy(),
                entity.getUploadedAt());
    }

    private static ApplicationDocumentJpaEntity toEntity(ApplicationDocument domain, ProjectApplicationJpaEntity application) {
        ApplicationDocumentJpaEntity entity = new ApplicationDocumentJpaEntity();
        entity.setId(domain.id());
        entity.setApplication(application);
        entity.setFileName(domain.fileName());
        entity.setFileUrl(domain.fileUrl());
        entity.setContentType(domain.contentType());
        entity.setFileSize(domain.fileSize());
        entity.setDocumentType(domain.documentType().name());
        entity.setUploadedBy(domain.uploadedBy());
        entity.setUploadedAt(domain.uploadedAt());
        return entity;
    }

    private static ApplicationReview toDomain(ApplicationReviewJpaEntity entity) {
        return new ApplicationReview(entity.getId(), entity.getReviewerId(), ApplicationStatus.valueOf(entity.getDecision()),
                entity.getScore(), entity.getComments(), entity.getReviewedAt());
    }

    private static ApplicationReviewJpaEntity toEntity(ApplicationReview domain, ProjectApplicationJpaEntity application) {
        ApplicationReviewJpaEntity entity = new ApplicationReviewJpaEntity();
        entity.setId(domain.id());
        entity.setApplication(application);
        entity.setReviewerId(domain.reviewerId());
        entity.setDecision(domain.decision().name());
        entity.setScore(domain.score());
        entity.setComments(domain.comments());
        entity.setReviewedAt(domain.reviewedAt());
        return entity;
    }
}
