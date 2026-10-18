package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config.ApplicationDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoreObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoredObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class FallbackApplicationDocumentStorageAdapterTest {

    @Test
    void storesLocallyWithoutContactingS3WhenProviderIsLocal(@TempDir Path tempDir) throws Exception {
        ObjectStoragePort objectStorage = mock(ObjectStoragePort.class);
        var properties = new ApplicationDocumentStorageProperties("local", tempDir.toString(), null,
                "postulaciones", "innovation-area-dev", 10);
        var adapter = new FallbackApplicationDocumentStorageAdapter(objectStorage, properties);
        UUID applicationId = UUID.randomUUID();
        byte[] content = {1, 2, 3};

        var result = adapter.store(new ApplicationDocumentStorageRequest(applicationId, "propuesta.pdf",
                "application/pdf", content.length, new ByteArrayInputStream(content)));

        assertThat(result.fileUrl()).startsWith("/api/files/application-documents/" + applicationId + "/");
        assertThat(Files.readAllBytes(tempDir.resolve(applicationId.toString()).resolve(result.fileName())))
                .isEqualTo(content);
        verifyNoInteractions(objectStorage);
    }

    @Test
    void usesS3WhenUploadSucceeds() {
        ObjectStoragePort objectStorage = mock(ObjectStoragePort.class);
        when(objectStorage.store(any())).thenAnswer(invocation -> {
            StoreObjectRequest request = invocation.getArgument(0);
            return new StoredObject(request.bucket(), request.objectKey(),
                    "s3://" + request.bucket() + "/" + request.objectKey(), request.contentType(), request.contentLength());
        });
        var properties = new ApplicationDocumentStorageProperties("s3", null, null, "postulaciones", "innovation-area-dev", 10);
        var adapter = new FallbackApplicationDocumentStorageAdapter(objectStorage, properties);

        var result = adapter.store(new ApplicationDocumentStorageRequest(UUID.randomUUID(), "propuesta.pdf",
                "application/pdf", 3, new ByteArrayInputStream(new byte[]{1, 2, 3})));

        assertThat(result.fileUrl()).startsWith("s3://postulaciones/");
        verify(objectStorage).store(any());
    }

    @Test
    void fallsBackToLocalStorageWhenS3Fails(@TempDir Path tempDir) throws Exception {
        ObjectStoragePort objectStorage = mock(ObjectStoragePort.class);
        when(objectStorage.store(any())).thenThrow(new BusinessException("OBJECT_STORAGE_UPLOAD_ERROR", "Object could not be uploaded to S3"));
        var properties = new ApplicationDocumentStorageProperties("s3", tempDir.toString(), null, "postulaciones", "innovation-area-dev", 10);
        var adapter = new FallbackApplicationDocumentStorageAdapter(objectStorage, properties);
        UUID applicationId = UUID.randomUUID();

        var result = adapter.store(new ApplicationDocumentStorageRequest(applicationId, "propuesta.pdf",
                "application/pdf", 3, new ByteArrayInputStream(new byte[]{1, 2, 3})));

        assertThat(result.fileUrl()).contains("/files/application-documents/" + applicationId + "/");
        assertThat(Files.list(tempDir.resolve(applicationId.toString())).findFirst()).isPresent();
        verify(objectStorage).store(any());
    }

    @Test
    void rejectsUnknownProviderWithoutContactingS3(@TempDir Path tempDir) {
        ObjectStoragePort objectStorage = mock(ObjectStoragePort.class);
        var properties = new ApplicationDocumentStorageProperties("other", tempDir.toString(), null,
                "postulaciones", "innovation-area-dev", 10);
        var adapter = new FallbackApplicationDocumentStorageAdapter(objectStorage, properties);

        assertThatThrownBy(() -> adapter.store(new ApplicationDocumentStorageRequest(UUID.randomUUID(),
                "propuesta.pdf", "application/pdf", 3, new ByteArrayInputStream(new byte[]{1, 2, 3}))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("local o s3");
        verifyNoInteractions(objectStorage);
    }
}
