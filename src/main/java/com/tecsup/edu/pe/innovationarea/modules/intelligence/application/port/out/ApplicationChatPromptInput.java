package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessage;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;

import java.util.List;

public record ApplicationChatPromptInput(
        String question,
        ApplicationChatContext applicationContext,
        List<ChatMessage> recentMessages,
        List<RetrievedKnowledgeChunk> contextChunks
) {
}
