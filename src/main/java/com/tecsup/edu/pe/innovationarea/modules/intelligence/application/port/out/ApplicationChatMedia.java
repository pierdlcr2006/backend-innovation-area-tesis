package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

public record ApplicationChatMedia(
        String name,
        String contentType,
        byte[] content
) {
}
