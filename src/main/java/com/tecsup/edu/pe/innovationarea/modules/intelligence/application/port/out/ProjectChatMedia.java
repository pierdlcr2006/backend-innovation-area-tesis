package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

public record ProjectChatMedia(
        String name,
        String contentType,
        byte[] content
) {
}
