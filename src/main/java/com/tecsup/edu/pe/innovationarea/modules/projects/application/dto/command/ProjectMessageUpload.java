package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

public record ProjectMessageUpload(String fileName, String contentType, byte[] content) {
}
