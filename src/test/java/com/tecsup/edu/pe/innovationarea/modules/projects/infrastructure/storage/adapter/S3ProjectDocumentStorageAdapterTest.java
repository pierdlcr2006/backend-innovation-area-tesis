package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStorageDeleteRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config.ProjectDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.storage.DeleteObjectRequest;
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

class S3ProjectDocumentStorageAdapterTest {

    @Test
    void storesAndDeletesUnderProjectPrefix() {
        ObjectStoragePort storage = mock(ObjectStoragePort.class);
        ProjectDocumentStorageProperties properties = new ProjectDocumentStorageProperties("s3", null,
                null, "test-bucket", "innovation-area", 10);
        S3ProjectDocumentStorageAdapter adapter = new S3ProjectDocumentStorageAdapter(storage, properties);
        UUID projectId = UUID.randomUUID();
        when(storage.store(any())).thenAnswer(invocation -> {
            StoreObjectRequest request = invocation.getArgument(0);
            return new StoredObject(request.bucket(), request.objectKey(),
                    "s3://" + request.bucket() + "/" + request.objectKey(), request.contentType(), request.contentLength());
        });

        var result = adapter.store(new ProjectDocumentStorageRequest(projectId, "reporte final.pdf",
                "application/pdf", 4, new ByteArrayInputStream(new byte[]{1, 2, 3, 4})));

        ArgumentCaptor<StoreObjectRequest> request = ArgumentCaptor.forClass(StoreObjectRequest.class);
        verify(storage).store(request.capture());
        assertThat(request.getValue().objectKey()).startsWith("innovation-area/projects/" + projectId + "/documents/")
                .endsWith("-reporte_final.pdf");
        assertThat(result.fileUrl()).startsWith("s3://test-bucket/");

        adapter.delete(new ProjectDocumentStorageDeleteRequest(projectId, result.fileName(), result.fileUrl()));
        ArgumentCaptor<DeleteObjectRequest> deletion = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(storage).delete(deletion.capture());
        assertThat(deletion.getValue().bucket()).isEqualTo("test-bucket");
        assertThat(deletion.getValue().objectKey()).isEqualTo(request.getValue().objectKey());
    }
}
