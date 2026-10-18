package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.export;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.dto.ExportedReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.ReportExportPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class OfficeReportExportAdapter implements ReportExportPort {

    @Override
    public ExportedReport export(ReportData data, ReportFormat format) {
        byte[] content = format == ReportFormat.PDF ? pdf(data) : xlsx(data);
        return new ExportedReport(content, "reporte-" + data.type().name().toLowerCase() + "." + format.extension(),
                format.mediaType());
    }

    private byte[] pdf(ReportData data) {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            List<String> lines = new ArrayList<>();
            lines.add(data.title());
            lines.add("Total de " + data.metric() + ": " + data.total());
            data.buckets().forEach(bucket -> lines.add(bucket.label() + ": " + bucket.count()));
            PDPageContentStream content = null;
            try {
                float y = 750;
                for (int index = 0; index < lines.size(); index++) {
                    if (content == null || y < 50) {
                        if (content != null) {
                            content.close();
                        }
                        PDPage page = new PDPage();
                        document.addPage(page);
                        content = new PDPageContentStream(document, page);
                        y = 750;
                    }
                    y = line(content, lines.get(index), index == 0 ? 16 : 11, y);
                }
            } finally {
                if (content != null) {
                    content.close();
                }
            }
            document.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new BusinessException("REPORT_EXPORT_FAILED", "No se pudo generar el PDF del reporte");
        }
    }

    private float line(PDPageContentStream content, String value, int fontSize, float y) throws IOException {
        content.beginText();
        content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), fontSize);
        content.newLineAtOffset(45, y);
        content.showText(value);
        content.endText();
        return y - 20;
    }

    private byte[] xlsx(ReportData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("Reporte");
            Row header = sheet.createRow(0);
            cell(header, 0, "Categoría");
            cell(header, 1, data.metric());
            int rowIndex = 1;
            for (var bucket : data.buckets()) {
                Row row = sheet.createRow(rowIndex++);
                cell(row, 0, bucket.label());
                row.createCell(1).setCellValue(bucket.count());
            }
            Row total = sheet.createRow(rowIndex);
            cell(total, 0, "Total");
            total.createCell(1).setCellValue(data.total());
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new BusinessException("REPORT_EXPORT_FAILED", "No se pudo generar el Excel del reporte");
        }
    }

    private void cell(Row row, int index, String value) {
        Cell cell = row.createCell(index);
        cell.setCellValue(value);
    }
}
