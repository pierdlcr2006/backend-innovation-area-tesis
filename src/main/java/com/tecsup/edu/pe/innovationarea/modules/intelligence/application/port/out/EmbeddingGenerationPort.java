package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.List;

public interface EmbeddingGenerationPort {

    List<Double> embedDocument(String title, String content);

    List<Double> embedPdfDocument(String title, byte[] content, String contentType);

    List<Double> embedQuery(String query);

    String model();
}
