package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config.ProjectDocumentStorageProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LocalProjectMessageAttachmentStorageAdapterTest {
    @TempDir Path temp;

    @Test
    void keepsMessageFilesOutsidePublicProjectDocuments() {
        Path publicDocuments = temp.resolve("project-documents");
        var adapter = new LocalProjectMessageAttachmentStorageAdapter(new ProjectDocumentStorageProperties(
                "local", publicDocuments.toString(), "", null, null, 10));
        UUID projectId = UUID.randomUUID();
        byte[] content = "archivo privado".getBytes(StandardCharsets.UTF_8);

        String key = adapter.store(projectId, "avance.pdf", "application/pdf", content);

        assertThat(adapter.read(key)).isEqualTo(content);
        assertThat(Files.exists(temp.resolve("project-messages").resolve(key))).isTrue();
        assertThat(Files.exists(publicDocuments.resolve(key))).isFalse();
        adapter.delete(key);
        assertThat(Files.exists(temp.resolve("project-messages").resolve(key))).isFalse();
    }
}
