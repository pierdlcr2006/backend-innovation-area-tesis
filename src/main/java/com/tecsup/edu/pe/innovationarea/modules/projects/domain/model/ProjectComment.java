package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class ProjectComment {

    private final UUID id;
    private final UserId authorId;
    private final String content;
    private final ProjectCommentKind kind;
    private final Instant createdAt;
    private final Instant editedAt;
    private final Instant deletedAt;
    private final UUID stageId;

    public ProjectComment(UUID id, UserId authorId, String content, ProjectCommentKind kind, Instant createdAt) {
        this(id, authorId, content, kind, createdAt, null, null);
    }

    public ProjectComment(UUID id, UserId authorId, String content, ProjectCommentKind kind, Instant createdAt,
                          Instant editedAt, Instant deletedAt) {
        this(id, authorId, content, kind, createdAt, editedAt, deletedAt, null);
    }

    public ProjectComment(UUID id, UserId authorId, String content, ProjectCommentKind kind, Instant createdAt,
                          Instant editedAt, Instant deletedAt, UUID stageId) {
        this.id = Objects.requireNonNull(id, "Project comment id is required");
        this.authorId = Objects.requireNonNull(authorId, "Comment author is required");
        this.content = requireText(content, "Comment content is required");
        this.kind = Objects.requireNonNull(kind, "Comment kind is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Created date is required");
        this.editedAt = editedAt;
        this.deletedAt = deletedAt;
        this.stageId = stageId;
    }

    public static ProjectComment create(UserId authorId, String content, Instant now) {
        return new ProjectComment(UUID.randomUUID(), authorId, content, ProjectCommentKind.GENERAL, now);
    }

    public static ProjectComment mentorFeedback(UserId mentorId, String content, Instant now) {
        return new ProjectComment(UUID.randomUUID(), mentorId, content, ProjectCommentKind.MENTOR_FEEDBACK, now);
    }

    public static ProjectComment mentorStageFeedback(UserId mentorId, String content, UUID stageId, Instant now) {
        return new ProjectComment(UUID.randomUUID(), mentorId, content, ProjectCommentKind.MENTOR_FEEDBACK,
                now, null, null, Objects.requireNonNull(stageId));
    }

    public ProjectComment edit(String nextContent, Instant now) {
        if (deletedAt != null) {
            throw new IllegalStateException("El feedback ya fue retirado");
        }
        String text = requireText(nextContent, "El feedback no puede estar vacío");
        if (text.length() > 2000) {
            throw new IllegalArgumentException("El feedback no puede superar 2000 caracteres");
        }
        return new ProjectComment(id, authorId, text, kind, createdAt, now, null, stageId);
    }

    public ProjectComment delete(Instant now) {
        if (deletedAt != null) {
            throw new IllegalStateException("El feedback ya fue retirado");
        }
        return new ProjectComment(id, authorId, content, kind, createdAt, editedAt, now, stageId);
    }

    public UUID id() {
        return id;
    }

    public UserId authorId() {
        return authorId;
    }

    public String content() {
        return content;
    }

    public ProjectCommentKind kind() {
        return kind;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant editedAt() {
        return editedAt;
    }

    public Instant deletedAt() {
        return deletedAt;
    }

    public UUID stageId() {
        return stageId;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
