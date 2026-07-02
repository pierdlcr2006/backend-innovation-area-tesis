package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.imports.excel;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportTemplateResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportTemplatePort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Component
public class ApachePoiUserImportTemplateAdapter implements UserImportTemplatePort {

    private static final String CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @Override
    public UserImportTemplateResult generateTemplate() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet users = workbook.createSheet(UserImportExcelColumns.SHEET_USERS);
            createHeader(users, headerStyle(workbook));
            createExample(users);
            autosize(users);
            createCatalogs(workbook);
            workbook.write(output);
            return new UserImportTemplateResult("usuarios-import-template.xlsx", CONTENT_TYPE, output.toByteArray());
        } catch (IOException exception) {
            throw new BusinessException("USER_IMPORT_TEMPLATE_ERROR", "No se pudo generar la plantilla de usuarios");
        }
    }

    private void createHeader(Sheet sheet, CellStyle style) {
        Row row = sheet.createRow(0);
        for (int index = 0; index < UserImportExcelColumns.HEADERS.length; index++) {
            Cell cell = row.createCell(index);
            cell.setCellValue(UserImportExcelColumns.HEADERS[index]);
            cell.setCellStyle(style);
        }
    }

    private void createExample(Sheet sheet) {
        Row row = sheet.createRow(1);
        String[] example = {
                "Juan",
                "Perez",
                "juan.perez@tecsup.edu.pe",
                "juan.personal@gmail.com",
                "12345678",
                "987654321",
                "LIMA",
                "SOFTWARE",
                "INNOVATION",
                "STUDENT",
                "ACTIVE"
        };
        for (int index = 0; index < example.length; index++) {
            row.createCell(index).setCellValue(example[index]);
        }
    }

    private void createCatalogs(Workbook workbook) {
        Sheet sheet = workbook.createSheet(UserImportExcelColumns.SHEET_CATALOGS);
        sheet.createRow(0).createCell(0).setCellValue("userType");
        sheet.getRow(0).createCell(1).setCellValue("status");
        sheet.getRow(0).createCell(2).setCellValue("campusCode");
        String[] userTypes = {"STUDENT", "TEACHER", "ADMIN", "STAFF", "COORDINATOR"};
        String[] statuses = {"ACTIVE", "INACTIVE", "DISABLED"};
        for (int index = 0; index < userTypes.length; index++) {
            sheet.createRow(index + 1).createCell(0).setCellValue(userTypes[index]);
        }
        for (int index = 0; index < statuses.length; index++) {
            Row row = sheet.getRow(index + 1) == null ? sheet.createRow(index + 1) : sheet.getRow(index + 1);
            row.createCell(1).setCellValue(statuses[index]);
        }
        Row campusRow = sheet.getRow(1) == null ? sheet.createRow(1) : sheet.getRow(1);
        campusRow.createCell(2).setCellValue("LIMA");
        autosize(sheet);
    }

    private CellStyle headerStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        return style;
    }

    private void autosize(Sheet sheet) {
        int columns = sheet.getRow(0) == null ? 0 : sheet.getRow(0).getLastCellNum();
        for (int index = 0; index < columns; index++) {
            sheet.autoSizeColumn(index);
        }
    }
}
