package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "intelligence.chat")
public record IntelligenceChatProperties(
        int memoryWindow,
        int maxContextChunks,
        int maxPdfMediaPerQuestion,
        double similarityThreshold,
        Prompt prompt
) {
    public IntelligenceChatProperties {
        memoryWindow = memoryWindow <= 0 ? 8 : memoryWindow;
        maxContextChunks = maxContextChunks <= 0 ? 8 : maxContextChunks;
        maxPdfMediaPerQuestion = maxPdfMediaPerQuestion <= 0 ? 3 : maxPdfMediaPerQuestion;
        similarityThreshold = Math.max(0, Math.min(similarityThreshold, 1));
        prompt = prompt == null ? new Prompt(null, null) : prompt;
    }

    public record Prompt(String systemTemplate, String userTemplate) {
    }
}
