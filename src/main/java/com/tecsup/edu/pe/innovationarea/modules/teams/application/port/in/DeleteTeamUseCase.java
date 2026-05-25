package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.DeleteTeamCommand;

public interface DeleteTeamUseCase {
    void delete(DeleteTeamCommand command);
}
