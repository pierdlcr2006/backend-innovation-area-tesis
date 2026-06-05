package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response;

import java.util.List;
import java.util.UUID;

public record ChatStreamEventResponse(
        String type,
        String token,
        List<ChatSourceResponse> sources,
        UUID messageId,
        String error
) {
    public static ChatStreamEventResponse token(String token) {
        return new ChatStreamEventResponse("token", token, null, null, null);
    }

    public static ChatStreamEventResponse sources(List<ChatSourceResponse> sources) {
        return new ChatStreamEventResponse("sources", null, sources, null, null);
    }

    public static ChatStreamEventResponse done(UUID messageId) {
        return new ChatStreamEventResponse("done", null, null, messageId, null);
    }

    public static ChatStreamEventResponse error(String error) {
        return new ChatStreamEventResponse("error", null, null, null, error);
    }
}
