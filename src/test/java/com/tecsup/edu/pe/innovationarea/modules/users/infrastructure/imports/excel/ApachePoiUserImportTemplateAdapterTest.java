package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.imports.excel;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApachePoiUserImportTemplateAdapterTest {

    @Test
    void generatedTemplateCanBeParsed() {
        var template = new ApachePoiUserImportTemplateAdapter().generateTemplate();
        var rows = new ApachePoiUserImportParserAdapter().parse(template.content());

        assertThat(template.fileName()).isEqualTo("usuarios-import-template.xlsx");
        assertThat(rows).hasSize(1);
        assertThat(rows.getFirst().data().institutionalEmail()).isEqualTo("juan.perez@tecsup.edu.pe");
    }
}
