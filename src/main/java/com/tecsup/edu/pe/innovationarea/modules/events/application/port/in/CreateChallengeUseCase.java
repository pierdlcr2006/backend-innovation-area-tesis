package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;

public interface CreateChallengeUseCase {

    ChallengeResult create(CreateChallengeCommand command);
}
