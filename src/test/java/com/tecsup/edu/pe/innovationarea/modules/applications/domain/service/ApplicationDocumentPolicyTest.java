package com.tecsup.edu.pe.innovationarea.modules.applications.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationDocumentType;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApplicationDocumentPolicyTest {

    @Test
    void acceptsPdfProposal() {
        assertThatCode(() -> ApplicationDocumentPolicy.validate(ApplicationDocumentType.PROPOSAL,
                "propuesta.pdf", "application/pdf", 1024, content())).doesNotThrowAnyException();
    }

    @Test
    void rejectsExecutableEvenWhenMimeClaimsPdf() {
        assertThatThrownBy(() -> ApplicationDocumentPolicy.validate(ApplicationDocumentType.PROPOSAL,
                "malware.exe", "application/pdf", 1024, content()))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_DOCUMENT_TYPE_NOT_ALLOWED");
    }

    @Test
    void rejectsMismatchedExtensionAndMimeType() {
        assertThatThrownBy(() -> ApplicationDocumentPolicy.validate(ApplicationDocumentType.EVIDENCE,
                "evidencia.png", "application/pdf", 1024, content()))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_DOCUMENT_TYPE_NOT_ALLOWED");
    }

    @Test
    void rejectsFilesLargerThanTenMegabytes() {
        assertThatThrownBy(() -> ApplicationDocumentPolicy.validate(ApplicationDocumentType.ANNEX,
                "anexo.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                ApplicationDocumentPolicy.MAX_FILE_SIZE_BYTES + 1, content()))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_DOCUMENT_TOO_LARGE");
    }

    private ByteArrayInputStream content() {
        return new ByteArrayInputStream(new byte[]{1});
    }
}
