package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.config.UserImportProperties;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.imports.ValidateUserImportCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.CampusLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.InstitutionalEmailPolicyPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportBatchRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatch;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatchStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRow;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRowStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.imports.excel.ApachePoiUserImportParserAdapter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ValidateUserImportServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-07-01T20:00:00Z"), ZoneOffset.UTC);

    @Test
    void validatesRowsAndDetectsDuplicatedEmailInsideFile() {
        InMemoryBatchRepository repository = new InMemoryBatchRepository();
        var service = service(repository, Set.of(), Set.of());

        var result = service.validate(command(workbook(
                row("Juan", "Perez", "juan@tecsup.edu.pe", "juan@gmail.com", "12345678", "987654321", "LIMA", "SOFTWARE", "INNOVATION", "STUDENT", "ACTIVE"),
                row("Juan", "Duplicado", "juan@tecsup.edu.pe", "juan2@gmail.com", "12345679", "987654322", "LIMA", "SOFTWARE", "INNOVATION", "STUDENT", "ACTIVE")
        )));

        assertThat(result.totalRows()).isEqualTo(2);
        assertThat(result.validRows()).isEqualTo(1);
        assertThat(result.invalidRows()).isEqualTo(1);
        assertThat(repository.rows).extracting(UserImportRow::status).contains(UserImportRowStatus.INVALID);
    }

    @Test
    void validatesExistingEmailAgainstDatabaseLookup() {
        InMemoryBatchRepository repository = new InMemoryBatchRepository();
        var service = service(repository, Set.of("existente@tecsup.edu.pe"), Set.of());

        var result = service.validate(command(workbook(
                row("Ana", "Torres", "existente@tecsup.edu.pe", null, "12345678", "987654321", "LIMA", "SOFTWARE", null, "TEACHER", "ACTIVE")
        )));

        assertThat(result.validRows()).isZero();
        assertThat(result.invalidRows()).isEqualTo(1);
        assertThat(repository.rows.getFirst().errors()).anyMatch(error -> error.field().equals("institutionalEmail"));
    }

    @Test
    void validatesDuplicatedDniInsideFile() {
        InMemoryBatchRepository repository = new InMemoryBatchRepository();
        var service = service(repository, Set.of(), Set.of());

        var result = service.validate(command(workbook(
                row("Luis", "Ramos", "luis@tecsup.edu.pe", null, "12345678", "987654321", "LIMA", "SOFTWARE", null, "STUDENT", "ACTIVE"),
                row("Maria", "Ramos", "maria@tecsup.edu.pe", null, "12345678", "987654322", "LIMA", "SOFTWARE", null, "STUDENT", "ACTIVE")
        )));

        assertThat(result.validRows()).isEqualTo(1);
        assertThat(result.invalidRows()).isEqualTo(1);
        assertThat(repository.rows.get(1).errors()).anyMatch(error -> error.field().equals("dni"));
    }

    @Test
    void validatesExistingDniAgainstDatabaseLookup() {
        InMemoryBatchRepository repository = new InMemoryBatchRepository();
        var service = service(repository, Set.of(), Set.of("12345678"));

        var result = service.validate(command(workbook(
                row("Ana", "Torres", "ana@tecsup.edu.pe", null, "12345678", "987654321", "LIMA", "SOFTWARE", null, "TEACHER", "ACTIVE")
        )));

        assertThat(result.validRows()).isZero();
        assertThat(result.invalidRows()).isEqualTo(1);
        assertThat(repository.rows.getFirst().errors()).anyMatch(error -> error.field().equals("dni"));
    }

    private ValidateUserImportService service(InMemoryBatchRepository repository, Set<String> existingEmails, Set<String> existingDnis) {
        UserImportUserLookupPort userLookup = new UserImportUserLookupPort() {
            @Override
            public boolean existsByEmail(String email) {
                return existingEmails.contains(email);
            }

            @Override
            public boolean existsByDni(String dni) {
                return existingDnis.contains(dni);
            }
        };
        CampusLookupPort campusLookup = campusCode -> "LIMA".equals(campusCode);
        InstitutionalEmailPolicyPort emailPolicy = email -> email.belongsToDomain("tecsup.edu.pe");
        return new ValidateUserImportService(
                new ApachePoiUserImportParserAdapter(),
                repository,
                userLookup,
                campusLookup,
                emailPolicy,
                new UserImportProperties(null, 1000, 25, 5),
                CLOCK
        );
    }

    private ValidateUserImportCommand command(byte[] content) {
        return new ValidateUserImportCommand("usuarios.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", content.length, content, UUID.randomUUID());
    }

    private String[] row(String firstName, String lastName, String institutionalEmail, String personalEmail, String dni, String phone, String campusCode, String careerCode, String areaCode, String userType, String status) {
        return new String[]{firstName, lastName, institutionalEmail, personalEmail, dni, phone, campusCode, careerCode, areaCode, userType, status};
    }

    private byte[] workbook(String[]... rows) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("usuarios");
            Row header = sheet.createRow(0);
            String[] headers = {"firstName", "lastName", "institutionalEmail", "personalEmail", "dni", "phone", "campusCode", "careerCode", "areaCode", "userType", "status"};
            for (int index = 0; index < headers.length; index++) {
                header.createCell(index).setCellValue(headers[index]);
            }
            for (int rowIndex = 0; rowIndex < rows.length; rowIndex++) {
                Row row = sheet.createRow(rowIndex + 1);
                for (int column = 0; column < rows[rowIndex].length; column++) {
                    if (rows[rowIndex][column] != null) {
                        row.createCell(column).setCellValue(rows[rowIndex][column]);
                    }
                }
            }
            workbook.write(output);
            return output.toByteArray();
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static class InMemoryBatchRepository implements UserImportBatchRepositoryPort {
        private UserImportBatch batch;
        private final List<UserImportRow> rows = new ArrayList<>();

        @Override
        public UserImportBatch saveBatch(UserImportBatch batch) {
            this.batch = batch;
            return batch;
        }

        @Override
        public void saveRows(List<UserImportRow> rows) {
            this.rows.addAll(rows);
        }

        @Override
        public Optional<UserImportBatch> findBatchById(UUID batchId) {
            return Optional.ofNullable(batch);
        }

        @Override
        public PagedResult<UserImportRow> findRows(UUID batchId, int page, int size) {
            return new PagedResult<>(rows, 0, rows.size(), rows.size(), 1, true, true);
        }

        @Override
        public List<UserImportRow> findRowsByStatus(UUID batchId, UserImportRowStatus status) {
            return rows.stream().filter(row -> row.status() == status).toList();
        }

        @Override
        public UserImportBatch markProcessing(UUID batchId, UUID actorId, Instant now) {
            batch = new UserImportBatch(batch.id(), batch.originalFileName(), UserImportBatchStatus.PROCESSING, batch.totalRows(), batch.validRows(), batch.invalidRows(), batch.createdRows(), batch.failedRows(), batch.errorMessage(), batch.createdBy(), actorId, batch.createdAt(), now, now, null);
            return batch;
        }

        @Override
        public void markRowCreated(UUID rowId, UUID createdUserId, Instant now) {
        }

        @Override
        public void markRowFailed(UUID rowId, String errorMessage, Instant now) {
        }

        @Override
        public UserImportBatch finishBatch(UUID batchId, UserImportBatchStatus status, int createdRows, int failedRows, String errorMessage, Instant now) {
            batch = new UserImportBatch(batch.id(), batch.originalFileName(), status, batch.totalRows(), batch.validRows(), batch.invalidRows(), createdRows, failedRows, errorMessage, batch.createdBy(), batch.confirmedBy(), batch.createdAt(), batch.confirmedAt(), batch.startedAt(), now);
            return batch;
        }
    }
}
