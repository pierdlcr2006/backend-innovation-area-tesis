package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.ParsedUserImportRow;

import java.util.List;

public interface UserImportParserPort {

    List<ParsedUserImportRow> parse(byte[] content);
}
