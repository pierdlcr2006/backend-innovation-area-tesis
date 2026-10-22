package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config.ProjectDocumentStorageProperties;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.storage.ReadObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoredObjectContent;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoreObjectRequest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class S3ProjectMessageAttachmentStorageAdapterTest {
    @Test
    void usesPrivateObjectKeyAndReadsThroughStoragePort() {
        ObjectStoragePort objects = mock(ObjectStoragePort.class);
        var properties = new ProjectDocumentStorageProperties("s3", "", "", "private-bucket", "innovation-area", 10);
        var adapter = new S3ProjectMessageAttachmentStorageAdapter(objects, properties);
        UUID projectId = UUID.randomUUID();
        byte[] bytes = new byte[]{1, 2, 3};

        String key = adapter.store(projectId, "evidencia.pdf", "application/pdf", bytes);

        assertThat(key).startsWith("innovation-area/projects/" + projectId + "/messages/");
        ArgumentCaptor<StoreObjectRequest> stored = ArgumentCaptor.forClass(StoreObjectRequest.class);
        verify(objects).store(stored.capture());
        assertThat(stored.getValue().bucket()).isEqualTo("private-bucket");
        assertThat(stored.getValue().objectKey()).isEqualTo(key);
        when(objects.read(new ReadObjectRequest("private-bucket", key))).thenReturn(
                new StoredObjectContent("private-bucket", key, "application/pdf", 3, bytes));
        assertThat(adapter.read(key)).isEqualTo(bytes);
    }
}
