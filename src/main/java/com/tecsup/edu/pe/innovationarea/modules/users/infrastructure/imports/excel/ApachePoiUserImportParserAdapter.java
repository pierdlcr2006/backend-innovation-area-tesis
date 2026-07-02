package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.imports.excel;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.ParsedUserImportRow;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportParserPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRowData;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class ApachePoiUserImportParserAdapter implements UserImportParserPort {

    private final DataFormatter formatter = new DataFormatter();

    @Override
    public List<ParsedUserImportRow> parse(byte[] content) {
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(content))) {
            Sheet sheet = workbook.getSheet(UserImportExcelColumns.SHEET_USERS);
            if (sheet == null) {
                throw new BusinessException("USER_IMPORT_INVALID_TEMPLATE", "El archivo debe tener una hoja llamada usuarios");
            }
            validateHeaders(sheet.getRow(0));
            List<ParsedUserImportRow> rows = new ArrayList<>();
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isBlank(row)) {
                    continue;
                }
                rows.add(new ParsedUserImportRow(rowIndex + 1, new UserImportRowData(
                        value(row, 0),
                        value(row, 1),
                        value(row, 2),
                        value(row, 3),
                        value(row, 4),
                        value(row, 5),
                        value(row, 6),
                        value(row, 7),
                        value(row, 8),
                        value(row, 9),
                        value(row, 10)
                )));
            }
            return rows;
        } catch (BusinessException exception) {
            throw exception;
        } catch (IOException | RuntimeException exception) {
            throw new BusinessException("USER_IMPORT_INVALID_FILE", "El archivo Excel no pudo ser leido");
        }
    }

    private void validateHeaders(Row header) {
        if (header == null) {
            throw new BusinessException("USER_IMPORT_INVALID_TEMPLATE", "El archivo no tiene encabezados");
        }
        for (int index = 0; index < UserImportExcelColumns.HEADERS.length; index++) {
            String actual = value(header, index);
            String expected = UserImportExcelColumns.HEADERS[index];
            if (!expected.equals(actual)) {
                throw new BusinessException("USER_IMPORT_INVALID_TEMPLATE", "Encabezado invalido en columna " + (index + 1) + ": se esperaba " + expected);
            }
        }
    }

    private boolean isBlank(Row row) {
        for (int index = 0; index < UserImportExcelColumns.HEADERS.length; index++) {
            String value = value(row, index);
            if (value != null && !value.isBlank()) {
                return false;
            }
        }
        return true;
    }

    private String value(Row row, int index) {
        if (row == null || row.getCell(index) == null) {
            return null;
        }
        String value = formatter.formatCellValue(row.getCell(index));
        return value == null || value.isBlank() ? null : value.trim();
    }
}
