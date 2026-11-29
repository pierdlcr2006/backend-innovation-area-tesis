package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.config.UserImportProperties;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.imports.ValidateUserImportCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.ParsedUserImportRow;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportBatchResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserImportApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports.ValidateUserImportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.CampusLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.InstitutionalEmailPolicyPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportBatchRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportParserPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.AuthProvider;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserType;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatch;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatchStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportError;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRow;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRowData;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRowStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Dni;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.PhoneNumber;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class ValidateUserImportService implements ValidateUserImportUseCase {

    private static final Set<String> ALLOWED_STATUSES = Set.of("ACTIVE", "INACTIVE", "DISABLED");
    private static final String DEFAULT_GOOGLE_STATUS = "ACTIVE";
    private static final String LOCAL_PENDING_STATUS = "PENDING";
    private static final String MVP_CAMPUS = "LIMA";

    private final UserImportParserPort parser;
    private final UserImportBatchRepositoryPort repository;
    private final UserImportUserLookupPort userLookup;
    private final CampusLookupPort campusLookup;
    private final InstitutionalEmailPolicyPort institutionalEmailPolicy;
    private final UserImportProperties properties;
    private final Clock clock;

    public ValidateUserImportService(
            UserImportParserPort parser,
            UserImportBatchRepositoryPort repository,
            UserImportUserLookupPort userLookup,
            CampusLookupPort campusLookup,
            InstitutionalEmailPolicyPort institutionalEmailPolicy,
            UserImportProperties properties,
            Clock clock
    ) {
        this.parser = parser;
        this.repository = repository;
        this.userLookup = userLookup;
        this.campusLookup = campusLookup;
        this.institutionalEmailPolicy = institutionalEmailPolicy;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public UserImportBatchResult validate(ValidateUserImportCommand command) {
        ensureXlsx(command);
        List<ParsedUserImportRow> parsedRows = parser.parse(command.content());
        if (parsedRows.isEmpty()) {
            throw new BusinessException("USER_IMPORT_EMPTY_FILE", "El archivo no contiene usuarios para importar");
        }
        if (parsedRows.size() > properties.maxRows()) {
            throw new BusinessException("USER_IMPORT_TOO_MANY_ROWS", "El archivo supera el maximo de " + properties.maxRows() + " filas");
        }

        UUID batchId = UUID.randomUUID();
        Instant now = clock.instant();
        Set<String> emailsInFile = new HashSet<>();
        Set<String> dniInFile = new HashSet<>();
        List<UserImportRow> rows = new ArrayList<>();
        int validRows = 0;
        int invalidRows = 0;

        for (ParsedUserImportRow parsedRow : parsedRows) {
            var validation = validateRow(parsedRow.data(), emailsInFile, dniInFile);
            UserImportRowStatus rowStatus = validation.errors().isEmpty() ? UserImportRowStatus.VALID : UserImportRowStatus.INVALID;
            if (rowStatus == UserImportRowStatus.VALID) {
                validRows++;
            } else {
                invalidRows++;
            }
            rows.add(new UserImportRow(
                    UUID.randomUUID(),
                    batchId,
                    parsedRow.rowNumber(),
                    rowStatus,
                    validation.data(),
                    validation.resolvedProvider(),
                    validation.resolvedStatus(),
                    validation.errors(),
                    null,
                    null,
                    now
            ));
        }

        UserImportBatch batch = new UserImportBatch(
                batchId,
                originalFileName(command.originalFileName()),
                UserImportBatchStatus.VALIDATED,
                parsedRows.size(),
                validRows,
                invalidRows,
                0,
                0,
                null,
                command.actorId(),
                null,
                now,
                null,
                null,
                null
        );
        repository.saveBatch(batch);
        repository.saveRows(rows);
        return UserImportApplicationMapper.toResult(batch);
    }

    private void ensureXlsx(ValidateUserImportCommand command) {
        if (command.content() == null || command.content().length == 0) {
            throw new BusinessException("USER_IMPORT_EMPTY_FILE", "El archivo no puede estar vacio");
        }
        if (command.size() > properties.maxFileSize().toBytes()) {
            throw new BusinessException("USER_IMPORT_FILE_TOO_LARGE", "El archivo supera el tamano maximo permitido");
        }
        String fileName = command.originalFileName() == null ? "" : command.originalFileName().toLowerCase(Locale.ROOT);
        if (!fileName.endsWith(".xlsx")) {
            throw new BusinessException("USER_IMPORT_INVALID_FORMAT", "Solo se permite importar archivos .xlsx");
        }
    }

    private RowValidation validateRow(UserImportRowData rawData, Set<String> emailsInFile, Set<String> dniInFile) {
        UserImportRowData data = normalize(rawData);
        List<UserImportError> errors = new ArrayList<>();
        require(data.firstName(), "firstName", "El nombre es obligatorio", errors);
        require(data.lastName(), "lastName", "El apellido es obligatorio", errors);
        require(data.institutionalEmail(), "institutionalEmail", "El correo principal es obligatorio", errors);
        require(data.campusCode(), "campusCode", "La sede es obligatoria", errors);
        require(data.userType(), "userType", "El tipo de usuario es obligatorio", errors);

        Email email = null;
        if (hasText(data.institutionalEmail())) {
            try {
                email = new Email(data.institutionalEmail());
                String normalizedEmail = email.value();
                if (!emailsInFile.add(normalizedEmail)) {
                    errors.add(new UserImportError("institutionalEmail", "El correo esta duplicado dentro del archivo"));
                }
                if (userLookup.existsByEmail(normalizedEmail)) {
                    errors.add(new UserImportError("institutionalEmail", "Ya existe un usuario con este correo"));
                }
            } catch (RuntimeException exception) {
                errors.add(new UserImportError("institutionalEmail", "El correo no tiene un formato valido"));
            }
        }

        validateOptionalEmail(data.personalEmail(), errors);
        validateDni(data.dni(), dniInFile, errors);
        validatePhone(data.phone(), errors);
        validateCampus(data.campusCode(), errors);
        validateUserType(data.userType(), errors);
        validateStatus(data.requestedStatus(), errors);

        String resolvedProvider = email != null && institutionalEmailPolicy.isInstitutional(email)
                ? AuthProvider.GOOGLE.name()
                : AuthProvider.LOCAL.name();
        String resolvedStatus = AuthProvider.LOCAL.name().equals(resolvedProvider)
                ? LOCAL_PENDING_STATUS
                : normalizedStatus(data.requestedStatus());
        return new RowValidation(data, resolvedProvider, resolvedStatus, errors);
    }

    private void validateOptionalEmail(String value, List<UserImportError> errors) {
        if (!hasText(value)) {
            return;
        }
        try {
            new Email(value);
        } catch (RuntimeException exception) {
            errors.add(new UserImportError("personalEmail", "El correo personal no tiene un formato valido"));
        }
    }

    private void validateDni(String value, Set<String> dniInFile, List<UserImportError> errors) {
        try {
            Dni dni = new Dni(value);
            if (dni.value() == null) {
                return;
            }
            if (!dniInFile.add(dni.value())) {
                errors.add(new UserImportError("dni", "El DNI esta duplicado dentro del archivo"));
            }
            if (userLookup.existsByDni(dni.value())) {
                errors.add(new UserImportError("dni", "Ya existe un usuario con este DNI"));
            }
        } catch (RuntimeException exception) {
            errors.add(new UserImportError("dni", "El DNI debe tener exactamente 8 digitos"));
        }
    }

    private void validatePhone(String value, List<UserImportError> errors) {
        try {
            new PhoneNumber(value);
        } catch (RuntimeException exception) {
            errors.add(new UserImportError("phone", "El celular debe tener exactamente 9 digitos"));
        }
    }

    private void validateCampus(String value, List<UserImportError> errors) {
        if (!hasText(value)) {
            return;
        }
        if (!campusLookup.existsByCode(value)) {
            errors.add(new UserImportError("campusCode", "La sede no existe"));
            return;
        }
        if (!MVP_CAMPUS.equals(value.trim().toUpperCase(Locale.ROOT))) {
            errors.add(new UserImportError("campusCode", "Para el MVP solo se permite la sede LIMA"));
        }
    }

    private void validateUserType(String value, List<UserImportError> errors) {
        if (!hasText(value)) {
            return;
        }
        try {
            UserType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (RuntimeException exception) {
            errors.add(new UserImportError("userType", "Tipo de usuario no permitido"));
        }
    }

    private void validateStatus(String value, List<UserImportError> errors) {
        if (!hasText(value)) {
            return;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_STATUSES.contains(normalized)) {
            errors.add(new UserImportError("status", "Estado no permitido. Use ACTIVE, INACTIVE o DISABLED"));
        }
    }

    private UserImportRowData normalize(UserImportRowData data) {
        return new UserImportRowData(
                text(data.firstName()),
                text(data.lastName()),
                lower(data.institutionalEmail()),
                lower(data.personalEmail()),
                text(data.dni()),
                text(data.phone()),
                upper(data.campusCode()),
                upper(data.careerCode()),
                upper(data.areaCode()),
                upper(data.userType()),
                upper(data.requestedStatus())
        );
    }

    private String normalizedStatus(String status) {
        return hasText(status) ? status.trim().toUpperCase(Locale.ROOT) : DEFAULT_GOOGLE_STATUS;
    }

    private void require(String value, String field, String message, List<UserImportError> errors) {
        if (!hasText(value)) {
            errors.add(new UserImportError(field, message));
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String text(String value) {
        return hasText(value) ? value.trim() : null;
    }

    private String lower(String value) {
        return hasText(value) ? value.trim().toLowerCase(Locale.ROOT) : null;
    }

    private String upper(String value) {
        return hasText(value) ? value.trim().toUpperCase(Locale.ROOT) : null;
    }

    private String originalFileName(String fileName) {
        return hasText(fileName) ? fileName.trim() : "usuarios-import.xlsx";
    }

    private record RowValidation(
            UserImportRowData data,
            String resolvedProvider,
            String resolvedStatus,
            List<UserImportError> errors
    ) {
    }
}
