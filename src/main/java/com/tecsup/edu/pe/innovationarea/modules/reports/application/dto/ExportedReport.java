package com.tecsup.edu.pe.innovationarea.modules.reports.application.dto;

public record ExportedReport(byte[] content, String fileName, String mediaType) {
}
