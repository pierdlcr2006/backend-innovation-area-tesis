package com.tecsup.edu.pe.innovationarea.modules.users.application.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

@ConfigurationProperties(prefix = "users.imports")
public record UserImportProperties(
        DataSize maxFileSize,
        int maxRows,
        int outboxBatchSize,
        int outboxMaxAttempts
) {

    public UserImportProperties {
        if (maxFileSize == null) {
            maxFileSize = DataSize.ofMegabytes(5);
        }
        if (maxRows <= 0) {
            maxRows = 1000;
        }
        if (outboxBatchSize <= 0) {
            outboxBatchSize = 25;
        }
        if (outboxMaxAttempts <= 0) {
            outboxMaxAttempts = 5;
        }
    }
}
