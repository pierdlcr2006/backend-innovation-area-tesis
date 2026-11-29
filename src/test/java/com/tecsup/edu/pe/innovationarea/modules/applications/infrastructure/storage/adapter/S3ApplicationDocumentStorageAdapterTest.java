package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config.ApplicationDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoreObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoredObject;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class S3ApplicationDocumentStorageAdapterTest {

    @Test
    void storesDocumentUnderIsolatedApplicationPrefix() {
        UUID applicationId = UUID.randomUUID();
        ObjectStoragePort objectStorage = mock(ObjectStoragePort.class);
        when(objectStorage.store(any())).thenAnswer(invocation -> {
            StoreObjectRequest request = invocation.getArgument(0);
            return new StoredObject(request.bucket(), request.objectKey(),
                    "s3://postulaciones/" + request.objectKey(), request.contentType(), request.contentLength());
        });
        var properties = new ApplicationDocumentStorageProperties("s3", null, null,
                "postulaciones", "/innovation-area-dev/", 10);
        var adapter = new S3ApplicationDocumentStorageAdapter(objectStorage, properties);

        var result = adapter.store(new ApplicationDocumentStorageRequest(applicationId, "Mi propuesta final.pdf",
                "application/pdf", 3, new ByteArrayInputStream(new byte[]{1, 2, 3})));

        ArgumentCaptor<StoreObjectRequest> captor = ArgumentCaptor.forClass(StoreObjectRequest.class);
        verify(objectStorage).store(captor.capture());
        assertThat(captor.getValue().bucket()).isEqualTo("postulaciones");
        assertThat(captor.getValue().objectKey())
                .startsWith("innovation-area-dev/applications/" + applicationId + "/documents/")
                .endsWith("-Mi_propuesta_final.pdf");
        assertThat(result.fileUrl()).startsWith("s3://postulaciones/innovation-area-dev/applications/");
    }
}
