package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyReferralUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ReferralDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ReferralDocumentReviewPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ReferralDocumentService implements ReferralDocumentUseCase {
    private final GetMyReferralUseCase referrals;
    private final ApplicationDocumentStoragePort storage;
    private final ReferralDocumentReviewPort reviewer;

    public ReferralDocumentService(GetMyReferralUseCase referrals, ApplicationDocumentStoragePort storage,
                                   ReferralDocumentReviewPort reviewer) {
        this.referrals = referrals;
        this.storage = storage;
        this.reviewer = reviewer;
    }

    @Override
    public File download(UUID teacherId, UUID referralId, UUID documentId) {
        var document = referrals.getById(referralId, teacherId).documents().stream()
                .filter(item -> documentId.equals(item.id())).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("APPLICATION_DOCUMENT_NOT_FOUND", "No se encontró el adjunto del referido"));
        return new File(document.fileName(), document.contentType(), storage.read(referralId, document.fileName()));
    }

    @Override
    public Review review(UUID teacherId, UUID referralId, UUID documentId) {
        return reviewer.review(download(teacherId, referralId, documentId));
    }
}
