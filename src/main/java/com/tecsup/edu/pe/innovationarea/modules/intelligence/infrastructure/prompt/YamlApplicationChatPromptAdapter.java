package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.prompt;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatPrompt;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatContext;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatDocumentContext;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatPromptInput;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatPromptPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase.IntelligenceChatProperties;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessage;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class YamlApplicationChatPromptAdapter implements ApplicationChatPromptPort {

    private static final String DEFAULT_SYSTEM_PROMPT = """
            You are the institutional assistant for TECSUP innovation applications.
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

    public YamlApplicationChatPromptAdapter(IntelligenceChatProperties properties) {
        this.properties = properties;
    }

    @Override
    public ApplicationChatPrompt compose(ApplicationChatPromptInput input) {
        String systemTemplate = blankToDefault(properties.prompt().systemTemplate(), DEFAULT_SYSTEM_PROMPT);
        String userTemplate = blankToDefault(properties.prompt().userTemplate(), DEFAULT_USER_TEMPLATE);
        String retrievedContext = context(input.contextChunks());
        String applicationContext = application(input.applicationContext());
        String userPrompt = userTemplate
                .replace("{question}", input.question())
                .replace("{history}", history(input.recentMessages()))
                .replace("{application}", applicationContext)
                .replace("{context}", applicationContext + "\n\n" + retrievedContext);
        return new ApplicationChatPrompt(systemTemplate, userPrompt);
    }

    private String application(ApplicationChatContext context) {
        if (context == null) {
            return "No application scope metadata.";
        }
        return """
                Application scope metadata:
                Application ID: %s
                Application name: %s
                Description: %s
                Executive summary: %s
                Status: %s
                Campus: %s
                Career: %s
                Innovation line: %s - %s
                Innovation line description: %s
                Registered documents:
                %s
                """.formatted(
                context.applicationId(),
                nullToText(context.applicationTitle()),
                nullToText(context.description()),
                nullToText(context.executiveSummary()),
                nullToText(context.status()),
                nullToText(context.campusCode()),
                nullToText(context.careerCode()),
                nullToText(context.innovationLineCode()),
                nullToText(context.innovationLineName()),
                nullToText(context.innovationLineDescription()),
                documents(context.documents())
        );
    }

    private String documents(List<ApplicationChatDocumentContext> documents) {
        if (documents == null || documents.isEmpty()) {
            return "- No registered application documents.";
        }
        StringBuilder builder = new StringBuilder();
        for (ApplicationChatDocumentContext document : documents) {
            builder.append("- documentId=").append(document.documentId())
                    .append("; fileName=").append(nullToText(document.fileName()))
                    .append("; documentType=").append(nullToText(document.documentType()))
                    .append("; contentType=").append(nullToText(document.contentType()))
                    .append("; fileSize=").append(document.fileSize())
                    .append("; fileUrl=").append(nullToText(document.fileUrl()))
                    .append("; uploadedBy=").append(nullToText(document.uploadedByName()))
                    .append("; uploadedAt=").append(document.uploadedAt())
                    .append('\n');
        }
        return builder.toString();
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
                    .append("application=").append(chunk.applicationTitle())
                    .append("; sourceType=").append(chunk.sourceType().name())
                    .append("; sourceName=").append(chunk.sourceName())
                    .append("; pageNumber=").append(chunk.pageNumber() == null ? "N/A" : chunk.pageNumber())
                    .append("; fileUrl=").append(metadataText(chunk.metadata(), "fileUrl"))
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

    private static String metadataText(java.util.Map<String, Object> metadata, String key) {
        if (metadata == null || metadata.isEmpty()) {
            return "N/A";
        }
        Object value = metadata.get(key);
        return value == null ? "N/A" : value.toString();
    }
}
