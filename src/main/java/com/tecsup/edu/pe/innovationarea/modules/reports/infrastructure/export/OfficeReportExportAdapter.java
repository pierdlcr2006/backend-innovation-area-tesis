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
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class OfficeReportExportAdapter implements ReportExportPort {
    private final MentorChartRenderer mentorCharts = new MentorChartRenderer();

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
            if (data.mentorCharts() != null) {
                appendMentorPdfCharts(document, data);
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
            if (data.mentorCharts() != null) {
                appendMentorSheets(workbook, data);
            }
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new BusinessException("REPORT_EXPORT_FAILED", "No se pudo generar el Excel del reporte");
        }
    }

    private void appendMentorPdfCharts(PDDocument document, ReportData data) throws IOException {
        PDPageContentStream stream = null;
        float top = 0;
        try {
            for (var chart : mentorCharts.charts(data.mentorCharts())) {
                for (int start = 0; start < Math.max(1, chart.items().size()); start += MentorChartRenderer.PAGE_SIZE) {
                    var image = LosslessFactory.createFromImage(document, mentorCharts.render(chart, start));
                    float width = 540;
                    float height = width * image.getHeight() / image.getWidth();
                    if (stream == null || top - height < 65) {
                        if (stream != null) stream.close();
                        var page = new PDPage();
                        document.addPage(page);
                        stream = new PDPageContentStream(document, page);
                        top = 750;
                    }
                    line(stream, chartContext(data, chart), 10, top);
                    stream.drawImage(image, 36, top - 11 - height, width, height);
                    top -= height + 27;
                }
            }
        } finally {
            if (stream != null) stream.close();
        }
    }

    private void appendMentorSheets(XSSFWorkbook workbook, ReportData data) throws IOException {
        for (var chart : mentorCharts.charts(data.mentorCharts())) {
            var sheet = workbook.createSheet(chart.sheet());
            sheet.createFreezePane(0, 2);
            cell(sheet.createRow(0), 0, chartContext(data, chart));
            Row header = sheet.createRow(1);
            for (int column = 0; column < chart.headings().size(); column++) {
                cell(header, column, chart.headings().get(column));
                sheet.setColumnWidth(column, (column == 0 ? 38 : 23) * 256);
            }
            int index = 2;
            for (var item : chart.items()) {
                Row row = sheet.createRow(index++);
                cell(row, 0, item.label());
                if (chart.kind() == MentorChartRenderer.Kind.DELIVERIES) {
                    cell(row, 1, item.detail());
                    cell(row, 2, item.project());
                } else {
                    for (int column = 0; column < item.values().length; column++) {
                        row.createCell(column + 1).setCellValue(item.values()[column]);
                    }
                    if (chart.kind() == MentorChartRenderer.Kind.HOURS) {
                        row.createCell(2).setCellValue(item.values()[0] / 60.0);
                    }
                }
            }

            var drawing = sheet.createDrawingPatriarch();
            int top = 2;
            for (int start = 0; start < Math.max(1, chart.items().size()); start += MentorChartRenderer.PAGE_SIZE) {
                var image = mentorCharts.render(chart, start);
                try (var png = new ByteArrayOutputStream()) {
                    ImageIO.write(image, "png", png);
                    int picture = workbook.addPicture(png.toByteArray(), Workbook.PICTURE_TYPE_PNG);
                    var anchor = workbook.getCreationHelper().createClientAnchor();
                    anchor.setCol1(5);
                    anchor.setRow1(top);
                    drawing.createPicture(anchor, picture).resize(1);
                    top += (image.getHeight() + 19) / 20 + 2;
                }
            }
        }
    }

    private String chartContext(ReportData data, MentorChartRenderer.Chart chart) {
        return switch (chart.kind()) {
            case PROGRESS -> "Estado actual de los proyectos asesorados";
            case DELIVERIES -> "Hasta cinco hitos pendientes, en orden de vencimiento";
            case HOURS, WEEKS -> {
                var filter = data.filters();
                if (filter.from() == null && filter.to() == null) yield "Todo el historial (UTC)";
                String from = filter.from() == null ? "" : "Desde " + filter.from();
                String to = filter.to() == null ? "" : " hasta " + filter.to();
                yield (from + to).strip() + " (UTC)";
            }
        };
    }

    private void cell(Row row, int index, String value) {
        Cell cell = row.createCell(index);
        cell.setCellValue(value);
    }
}
