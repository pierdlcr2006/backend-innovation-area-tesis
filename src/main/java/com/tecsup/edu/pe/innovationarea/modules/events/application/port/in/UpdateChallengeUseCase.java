package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;

public interface UpdateChallengeUseCase {

    ChallengeResult update(UpdateChallengeCommand command);
}
