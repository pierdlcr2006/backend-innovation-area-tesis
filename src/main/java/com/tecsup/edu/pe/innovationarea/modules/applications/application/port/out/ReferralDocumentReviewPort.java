package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ReferralDocumentUseCase.File;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ReferralDocumentUseCase.Review;

public interface ReferralDocumentReviewPort {
    Review review(File file);
}
