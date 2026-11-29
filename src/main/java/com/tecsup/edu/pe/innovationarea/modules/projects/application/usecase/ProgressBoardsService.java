package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProgressBoardsRepository;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgressBoardsService {
    public record Workspace(int revision, JsonNode boards) {}
    private record Task(String listId, int index, JsonNode content) {}

    private final ProgressBoardsRepository repository;
    private final ObjectMapper mapper;
    private final ProjectRepositoryPort projects;
    private final ProjectDocumentStoragePort storage;

    public record Attachment(String name, String contentType, byte[] content) {}

    public ProgressBoardsService(ProgressBoardsRepository repository, ObjectMapper mapper, ProjectRepositoryPort projects, ProjectDocumentStoragePort storage) {
        this.repository = repository;
        this.mapper = mapper;
        this.projects = projects;
        this.storage = storage;
    }

    public Workspace load(UUID projectId) {
        var saved = repository.find(projectId);
        try {
            return new Workspace(saved.revision(), mapper.readTree(saved.boards()));
        } catch (IOException error) {
            throw new IllegalStateException("No se pudieron leer los tableros", error);
        }
    }

    @Transactional
    public Optional<Workspace> save(UUID projectId, UUID actorId, Workspace request) {
        var current = load(projectId);
        if (current.revision() != request.revision()) return Optional.empty();

        var before = tasks(current.boards());
        var after = tasks(request.boards());
        var changed = new LinkedHashSet<>(before.keySet());
        changed.addAll(after.keySet());
        changed.removeIf(id -> java.util.Objects.equals(before.get(id), after.get(id)));
        if (!repository.save(projectId, actorId, request.revision(), request.boards().toString(), List.copyOf(changed))) {
            return Optional.empty();
        }
        return Optional.of(new Workspace(request.revision() + 1, request.boards()));
    }

    public List<ProgressBoardsRepository.Activity> activity(UUID projectId, String taskId) {
        return repository.activity(projectId, taskId);
    }

    public Attachment download(UUID projectId, UUID documentId) {
        var document = projects.findById(projectId)
                .filter(project -> !project.deleted())
                .stream().flatMap(project -> project.documents().stream())
                .filter(doc -> documentId.equals(doc.id().value()))
                .findFirst().orElseThrow(() -> new ResourceNotFoundException("PROGRESS_ATTACHMENT_NOT_FOUND", "Adjunto no disponible"));
        return new Attachment(document.fileName(), document.contentType(), storage.read(projectId, document.fileName()));
    }

    private Map<String, Task> tasks(JsonNode boards) {
        Map<String, Task> result = new HashMap<>();
        for (JsonNode board : boards) {
            for (JsonNode list : board.path("lists")) {
                int index = 0;
                for (JsonNode task : list.path("cards")) {
                    result.put(task.path("id").asText(), new Task(list.path("id").asText(), index++, task));
                }
            }
        }
        return result;
    }
}
