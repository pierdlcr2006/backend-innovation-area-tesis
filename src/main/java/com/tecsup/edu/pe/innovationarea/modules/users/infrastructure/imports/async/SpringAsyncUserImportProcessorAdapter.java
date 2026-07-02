package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.imports.async;

import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportAsyncProcessorPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.usecase.imports.ProcessUserImportService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SpringAsyncUserImportProcessorAdapter implements UserImportAsyncProcessorPort {

    private final ProcessUserImportService processUserImportService;

    public SpringAsyncUserImportProcessorAdapter(ProcessUserImportService processUserImportService) {
        this.processUserImportService = processUserImportService;
    }

    @Override
    @Async("userImportTaskExecutor")
    public void process(UUID batchId) {
        processUserImportService.process(batchId);
    }
}
