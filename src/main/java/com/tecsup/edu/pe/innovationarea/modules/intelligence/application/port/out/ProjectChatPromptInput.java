package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessage;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;

import java.util.List;

public record ProjectChatPromptInput(
        String question,
        ProjectChatContext projectContext,
        List<ChatMessage> recentMessages,
        List<RetrievedKnowledgeChunk> contextChunks
) {
}
