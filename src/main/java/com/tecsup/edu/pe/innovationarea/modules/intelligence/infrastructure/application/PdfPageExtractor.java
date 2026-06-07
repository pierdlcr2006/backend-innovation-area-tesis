package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.application;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.multipdf.Splitter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class PdfPageExtractor {

    public List<PdfPage> split(byte[] content) {
        if (content == null || content.length == 0) {
            throw new BusinessException("AI_EMPTY_PDF_DOCUMENT", "PDF document content is required");
        }
        try (PDDocument document = Loader.loadPDF(content)) {
            Splitter splitter = new Splitter();
            List<PDDocument> pages = splitter.split(document);
            List<PdfPage> result = new ArrayList<>(pages.size());
            for (int index = 0; index < pages.size(); index++) {
                PDDocument page = pages.get(index);
                try (page; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                    page.save(output);
                    result.add(new PdfPage(index + 1, output.toByteArray()));
                }
            }
            return result;
        } catch (IOException exception) {
            throw new BusinessException("AI_PDF_PAGE_SPLIT_ERROR", "Application PDF document could not be split by pages");
        }
    }

    public record PdfPage(int pageNumber, byte[] content) {
    }
}
