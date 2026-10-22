package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import java.util.UUID;

public record ProjectMessageAttachment(UUID id, String fileName, String contentType, long size, String storageKey) {
}
