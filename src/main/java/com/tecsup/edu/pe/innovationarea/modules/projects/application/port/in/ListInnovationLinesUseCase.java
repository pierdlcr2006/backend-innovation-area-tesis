package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.InnovationLineResult;

import java.util.List;

public interface ListInnovationLinesUseCase {

    List<InnovationLineResult> listActive();
}
