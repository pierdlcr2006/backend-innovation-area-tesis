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

    public ProjectComment(UUID id, UserId authorId, String content, ProjectCommentKind kind, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "Project comment id is required");
        this.authorId = Objects.requireNonNull(authorId, "Comment author is required");
        this.content = requireText(content, "Comment content is required");
        this.kind = Objects.requireNonNull(kind, "Comment kind is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Created date is required");
    }

    public static ProjectComment create(UserId authorId, String content, Instant now) {
        return new ProjectComment(UUID.randomUUID(), authorId, content, ProjectCommentKind.GENERAL, now);
    }

    public static ProjectComment mentorFeedback(UserId mentorId, String content, Instant now) {
        return new ProjectComment(UUID.randomUUID(), mentorId, content, ProjectCommentKind.MENTOR_FEEDBACK, now);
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

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
