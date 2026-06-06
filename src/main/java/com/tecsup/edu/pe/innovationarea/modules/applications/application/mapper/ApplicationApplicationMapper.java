package com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationDocumentResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationMemberResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationReviewResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationDocument;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationReview;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;

public final class ApplicationApplicationMapper {

    private ApplicationApplicationMapper() {
    }

    public static ProjectApplicationResult toResult(ProjectApplication application) {
        return new ProjectApplicationResult(
                application.id(),
                application.title(),
                application.problem(),
                application.solution(),
                application.expectedImpact(),
                application.originType().name(),
                application.status().name(),
                application.eventEditionId(),
                application.callId(),
                application.challengeId(),
                application.innovationLineCode(),
                application.campusCode(),
                application.careerCode(),
                application.applicantUserId(),
                application.teacherReferrerUserId(),
                application.createdBy(),
                application.updatedBy(),
                application.createdAt(),
                application.updatedAt(),
                application.submittedAt(),
                application.members().stream().map(ApplicationApplicationMapper::toResult).toList(),
                application.documents().stream().map(ApplicationApplicationMapper::toResult).toList(),
                application.reviews().stream().map(ApplicationApplicationMapper::toResult).toList()
        );
    }

    private static ApplicationMemberResult toResult(ApplicationMember member) {
        return new ApplicationMemberResult(member.id(), member.userId(), member.createdAt());
    }

    private static ApplicationDocumentResult toResult(ApplicationDocument document) {
        return new ApplicationDocumentResult(document.id(), document.fileName(), document.fileUrl(),
                document.contentType(), document.fileSize(), document.documentType().name(), document.uploadedBy(),
                document.uploadedAt());
    }

    private static ApplicationReviewResult toResult(ApplicationReview review) {
        return new ApplicationReviewResult(review.id(), review.reviewerId(), review.decision().name(),
                review.score(), review.comments(), review.reviewedAt());
    }
}
