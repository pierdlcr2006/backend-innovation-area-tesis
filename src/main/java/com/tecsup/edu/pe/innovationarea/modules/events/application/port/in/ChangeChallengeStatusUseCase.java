package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.ChangeChallengeStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;

public interface ChangeChallengeStatusUseCase {

    ChallengeResult change(ChangeChallengeStatusCommand command);
}
