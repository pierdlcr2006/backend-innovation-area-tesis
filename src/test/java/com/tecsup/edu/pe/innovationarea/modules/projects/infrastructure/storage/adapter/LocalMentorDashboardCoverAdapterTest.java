package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LocalMentorDashboardCoverAdapterTest {
    @TempDir Path root;

    @Test
    void keepsAgendaCoverSeparateFromProjectCoversAndTheirFallback() throws Exception {
        var storage = new LocalMentorDashboardCoverAdapter(root.toString());
        var project = UUID.randomUUID();
        byte[] fallback = { (byte) 0xff, (byte) 0xd8, (byte) 0xff, 1 };
        byte[] projectCover = { (byte) 0xff, (byte) 0xd8, (byte) 0xff, 2 };
        byte[] agenda = { (byte) 0xff, (byte) 0xd8, (byte) 0xff, 3 };
        Path cover = root.resolve(project + ".jpg");

        assertThat(storage.read(project)).isEmpty();
        Files.write(root.resolve("default.jpg"), fallback);
        assertThat(storage.readAgenda()).isEmpty();
        Files.write(root.resolve("agenda.jpg"), agenda);
        Files.writeString(cover, "<svg/>");
        assertThat(storage.read(project).orElseThrow()).isEqualTo(fallback);
        storage.writeProject(project, projectCover);
        assertThat(storage.read(project).orElseThrow()).isEqualTo(projectCover);
        assertThat(storage.readAgenda().orElseThrow()).isEqualTo(agenda);
    }
}
