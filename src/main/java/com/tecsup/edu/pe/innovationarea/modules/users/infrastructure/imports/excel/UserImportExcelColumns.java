package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.imports.excel;

final class UserImportExcelColumns {

    static final String SHEET_USERS = "usuarios";
    static final String SHEET_CATALOGS = "catalogos";
    static final String[] HEADERS = {
            "firstName",
            "lastName",
            "institutionalEmail",
            "personalEmail",
            "dni",
            "phone",
            "campusCode",
            "careerCode",
            "areaCode",
            "userType",
            "status"
    };

    private UserImportExcelColumns() {
    }
}
