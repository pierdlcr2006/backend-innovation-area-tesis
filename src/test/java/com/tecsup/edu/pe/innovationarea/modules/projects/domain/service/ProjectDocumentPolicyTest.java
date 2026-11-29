package com.tecsup.edu.pe.innovationarea.modules.projects.domain.service;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectDocumentPolicyTest {

    @Test
    void acceptsCommonDeliverables() {
        assertThatCode(() -> ProjectDocumentPolicy.validate("informe.pdf", "application/pdf", 1024))
                .doesNotThrowAnyException();
        assertThatCode(() -> ProjectDocumentPolicy.validate("codigo.zip", "application/zip", 1024))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsOversizedOrMismatchedFile() {
        assertThatThrownBy(() -> ProjectDocumentPolicy.validate("informe.pdf", "application/pdf",
                ProjectDocumentPolicy.MAX_FILE_SIZE_BYTES + 1)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> ProjectDocumentPolicy.validate("archivo.exe", "application/pdf", 1024))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> ProjectDocumentPolicy.validate("imagen.png", "application/pdf", 1024))
                .isInstanceOf(BusinessException.class);
    }
}
