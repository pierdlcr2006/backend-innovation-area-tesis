package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.prompt;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatPrompt;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatPromptInput;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatPromptPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase.IntelligenceChatProperties;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessage;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class YamlProjectChatPromptAdapter implements ProjectChatPromptPort {

    private static final String DEFAULT_SYSTEM_PROMPT = """
            You are the institutional assistant for TECSUP innovation projects.
            Use only retrieved context and always keep traceability to sources.
            """;

    private static final String DEFAULT_USER_TEMPLATE = """
            Question:
            {question}

            Recent memory:
            {history}

            Retrieved context:
            {context}
            """;

    private final IntelligenceChatProperties properties;

    public YamlProjectChatPromptAdapter(IntelligenceChatProperties properties) {
        this.properties = properties;
    }

    @Override
    public ProjectChatPrompt compose(ProjectChatPromptInput input) {
        String systemTemplate = blankToDefault(properties.prompt().systemTemplate(), DEFAULT_SYSTEM_PROMPT);
        String userTemplate = blankToDefault(properties.prompt().userTemplate(), DEFAULT_USER_TEMPLATE);
        String userPrompt = userTemplate
                .replace("{question}", input.question())
                .replace("{history}", history(input.recentMessages()))
                .replace("{context}", context(input.contextChunks()));
        return new ProjectChatPrompt(systemTemplate, userPrompt);
    }

    private String history(List<ChatMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return "No recent memory.";
        }
        StringBuilder builder = new StringBuilder();
        for (ChatMessage message : messages) {
            builder.append("- ")
                    .append(message.role().name())
                    .append(": ")
                    .append(message.content())
                    .append('\n');
        }
        return builder.toString();
    }

    private String context(List<RetrievedKnowledgeChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            return "No retrieved context. Tell the user there is not enough indexed evidence.";
        }
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < chunks.size(); index++) {
            RetrievedKnowledgeChunk chunk = chunks.get(index);
            builder.append("[S").append(index + 1).append("] ")
                    .append("project=").append(chunk.projectName())
                    .append("; sourceType=").append(chunk.sourceType().name())
                    .append("; sourceName=").append(chunk.sourceName())
                    .append("; submittedBy=").append(nullToText(chunk.submittedByName()))
                    .append("; submittedAt=").append(chunk.submittedAt())
                    .append("; score=").append(String.format("%.4f", chunk.score()))
                    .append('\n')
                    .append(chunk.content())
                    .append("\n\n");
        }
        return builder.toString();
    }

    private static String blankToDefault(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private static String nullToText(String value) {
        return value == null || value.isBlank() ? "N/A" : value;
    }
}
