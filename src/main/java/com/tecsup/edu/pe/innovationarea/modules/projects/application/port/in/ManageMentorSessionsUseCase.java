package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ScheduleMentorSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UpdateMentorSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UploadProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ManageMentorSessionsUseCase {
    MentorSession schedule(ScheduleMentorSessionCommand command);
    MentorSession update(UpdateMentorSessionCommand command);
    MentorSession uploadMinutes(UUID sessionId, UploadProjectDocumentCommand command);
    List<MentorSession> listByProject(UUID projectId);
    List<MentorSession> listMine(UUID mentorId, Instant from, Instant to);
}
