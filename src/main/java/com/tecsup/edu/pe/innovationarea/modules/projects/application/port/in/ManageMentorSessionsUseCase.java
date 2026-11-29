package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ScheduleMentorSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UpdateMentorSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UploadProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ManageMentorSessionsUseCase {
    MentorSession schedule(ScheduleMentorSessionCommand command);
    MentorSession update(UpdateMentorSessionCommand command);
    MentorSession uploadMinutes(UUID sessionId, UploadProjectDocumentCommand command);
    java.util.Optional<SessionRow> findSession(UUID sessionId);
    List<MentorSession> listByProject(UUID projectId);
    enum Filter { SCHEDULED, TO_CLOSE, MISSING_MINUTES, DONE, CANCELLED, ACTION_REQUIRED }
    record SessionRow(MentorSession session, String projectName) { }
    record MinutesFile(String fileName, byte[] content) { }

    PagedResult<SessionRow> pageMine(UUID mentorId, Instant from, Instant to, String query, Filter filter,
                                    UUID containing, int page, int size);
    MinutesFile downloadMinutes(UUID projectId, UUID sessionId, UUID mentorId);
    List<MentorSession> listMine(UUID mentorId, Instant from, Instant to);
}
