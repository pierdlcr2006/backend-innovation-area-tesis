package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorDashboardCoverPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.UUID;

@Component
public class LocalMentorDashboardCoverAdapter implements MentorDashboardCoverPort {
    private static final Logger LOGGER = LoggerFactory.getLogger(LocalMentorDashboardCoverAdapter.class);
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private final Path root;

    public LocalMentorDashboardCoverAdapter(
            @Value("${mentoring.dashboard.cover-root:./data/mentor-dashboard-covers}") String root) {
        this.root = Path.of(root).toAbsolutePath().normalize();
    }

    @Override
    public Optional<byte[]> read(UUID projectId) {
        return readProject(projectId).or(() -> readJpeg(root.resolve("default.jpg")));
    }

    @Override
    public Optional<byte[]> readProject(UUID projectId) {
        return readJpeg(root.resolve(projectId + ".jpg"));
    }

    @Override
    public Optional<byte[]> readAgenda() {
        return readJpeg(root.resolve("agenda.jpg"));
    }

    @Override
    public void writeProject(UUID projectId, byte[] jpeg) {
        try {
            Files.createDirectories(root);
            Path temporary = Files.createTempFile(root, "cover-", ".tmp");
            try {
                Files.write(temporary, jpeg);
                Files.move(temporary, root.resolve(projectId + ".jpg"),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("No se pudo guardar la portada del proyecto", exception);
        }
    }

    private Optional<byte[]> readJpeg(Path file) {
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            return Optional.empty();
        }
        try (var input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            byte[] bytes = input.readNBytes(MAX_BYTES + 1);
            if (bytes.length > MAX_BYTES || bytes.length < 4
                    || (bytes[0] & 0xff) != 0xff || (bytes[1] & 0xff) != 0xd8 || (bytes[2] & 0xff) != 0xff) {
                return Optional.empty();
            }
            return Optional.of(bytes);
        } catch (IOException exception) {
            LOGGER.warn("No se pudo leer una portada local de mentoría", exception);
            return Optional.empty();
        }
    }
}
