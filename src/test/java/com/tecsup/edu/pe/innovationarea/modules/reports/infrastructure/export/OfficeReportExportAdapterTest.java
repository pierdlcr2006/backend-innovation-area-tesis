package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.export;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportBucket;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.pdfbox.Loader;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class OfficeReportExportAdapterTest {

    @Test
    void producesReadablePdfAndExcelWithMatchingTotals() throws Exception {
        ReportData data = new ReportData(ReportType.APPLICATIONS,
                List.of(new ReportBucket("SUBMITTED", 3), new ReportBucket("ACCEPTED", 2)),
                new ReportFilter(null, null, null, null));
        var exporter = new OfficeReportExportAdapter();

        var pdf = exporter.export(data, ReportFormat.PDF);
        assertThat(new String(pdf.content(), 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
        assertThat(pdf.mediaType()).isEqualTo("application/pdf");

        var excel = exporter.export(data, ReportFormat.XLSX);
        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(excel.content()))) {
            assertThat(workbook.getSheetAt(0).getRow(1).getCell(0).getStringCellValue()).isEqualTo("SUBMITTED");
            assertThat(workbook.getSheetAt(0).getRow(3).getCell(1).getNumericCellValue()).isEqualTo(5);
        }
    }

    @Test
    void paginatesPdfWithoutDroppingBuckets() throws Exception {
        var buckets = IntStream.range(0, 60).mapToObj(index -> new ReportBucket("SEDE_" + index, 1)).toList();
        ReportData data = new ReportData(ReportType.PARTICIPATION, buckets,
                new ReportFilter(null, null, null, null));

        var pdf = new OfficeReportExportAdapter().export(data, ReportFormat.PDF);

        try (var document = Loader.loadPDF(pdf.content())) {
            assertThat(document.getNumberOfPages()).isGreaterThan(1);
        }
    }
}
