package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.prompt;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatPrompt;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatContext;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatDocumentContext;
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
        String retrievedContext = context(input.contextChunks());
        String projectContext = project(input.projectContext());
        String userPrompt = userTemplate
                .replace("{question}", input.question())
                .replace("{history}", history(input.recentMessages()))
                .replace("{project}", projectContext)
                .replace("{context}", projectContext + "\n\n" + retrievedContext);
        return new ProjectChatPrompt(systemTemplate, userPrompt);
    }

    private String project(ProjectChatContext context) {
        if (context == null) {
            return "No project scope metadata.";
        }
        return """
                Project scope metadata:
                Project ID: %s
                Project name: %s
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
                context.projectId(),
                nullToText(context.projectName()),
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

    private String documents(List<ProjectChatDocumentContext> documents) {
        if (documents == null || documents.isEmpty()) {
            return "- No registered project documents.";
        }
        StringBuilder builder = new StringBuilder();
        for (ProjectChatDocumentContext document : documents) {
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
                    .append("project=").append(chunk.projectName())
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
