package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ScheduleMentorSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UpdateMentorSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UploadProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageMentorSessionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.service.ProjectDocumentPolicy;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ManageMentorSessionsService implements ManageMentorSessionsUseCase {
    private static final Logger LOGGER = LoggerFactory.getLogger(ManageMentorSessionsService.class);
    private final MentorSessionRepositoryPort sessions;
    private final ProjectRepositoryPort projects;
    private final ProjectFeedbackRecipientPort teamMembers;
    private final SessionNotificationPort notification;
    private final ProjectAuditPort audit;
    private final ProjectDocumentStoragePort storage;
    private final Clock clock;

    public ManageMentorSessionsService(MentorSessionRepositoryPort sessions, ProjectRepositoryPort projects,
                                       ProjectFeedbackRecipientPort teamMembers, SessionNotificationPort notification,
                                       ProjectAuditPort audit, ProjectDocumentStoragePort storage, Clock clock) {
        this.sessions = sessions;
        this.projects = projects;
        this.teamMembers = teamMembers;
        this.notification = notification;
        this.audit = audit;
        this.storage = storage;
        this.clock = clock;
    }

    @Override
    @Transactional
    public MentorSession schedule(ScheduleMentorSessionCommand command) {
        Project project = activeMentorship(command.projectId(), command.mentorId());
        MentorSession session = MentorSession.schedule(command.projectId(), command.mentorId(),
                command.startsAt(), command.durationMinutes(), command.modality(), command.meetingUrl(),
                command.agenda(), clock.instant());
        sessions.lockMentor(command.mentorId());
        ensureNoOverlap(session, null);
        sessions.save(session);
        audit.recordProjectUpdated(command.projectId(), command.mentorId());
        notification.scheduled(command.projectId(), session.id(), participantIds(project, command.mentorId()),
                project.name(), session.startsAt(), false);
        return session;
    }

    @Override
    @Transactional
    public MentorSession update(UpdateMentorSessionCommand command) {
        Project project = activeMentorship(command.projectId(), command.mentorId());
        sessions.lockMentor(command.mentorId());
        MentorSession current = sessions.findById(command.sessionId())
                .filter(session -> session.projectId().equals(command.projectId()))
                .orElseThrow(() -> new ResourceNotFoundException("MENTOR_SESSION_NOT_FOUND", "No se encontró la sesión de asesoría"));
        if (command.attendeeIds() != null) {
            Set<UUID> allowed = participantIds(project, command.mentorId());
            allowed.add(command.mentorId());
            if (!allowed.containsAll(command.attendeeIds())) {
                throw new BusinessException("MENTOR_SESSION_ATTENDEES_INVALID", "Los asistentes deben pertenecer al proyecto o al equipo vinculado");
            }
        }
        MentorSession updated = current.revise(command.mentorId(), command.startsAt(), command.durationMinutes(),
                command.modality(), command.meetingUrl(), command.agenda(), command.status(),
                command.attendeeIds(), command.minutesText(), command.agreements(), null, clock.instant(),
                command.attendeeNotes(), command.commitments(), command.followUpDate());
        if (updated.status() == MentorSession.Status.SCHEDULED) {
            ensureNoOverlap(updated, updated.id());
        }
        sessions.save(updated);
        audit.recordProjectUpdated(command.projectId(), command.mentorId());
        if (updated.status() == MentorSession.Status.SCHEDULED && !updated.startsAt().equals(current.startsAt())) {
            notification.scheduled(command.projectId(), updated.id(), participantIds(project, command.mentorId()),
                    project.name(), updated.startsAt(), true);
        }
        if (current.status() == MentorSession.Status.SCHEDULED && updated.status() != MentorSession.Status.SCHEDULED) {
            notification.closed(updated.id(), participantIds(project, command.mentorId()), project.name(),
                    updated.status() == MentorSession.Status.CANCELLED);
        }
        return updated;
    }

    @Override
    @Transactional
    public MentorSession uploadMinutes(UUID sessionId, UploadProjectDocumentCommand command) {
        Project project = activeMentorship(command.projectId(), command.actorId());
        if (command.content() == null) {
            throw new BusinessException("MENTOR_SESSION_FILE_REQUIRED", "Seleccione el archivo del acta");
        }
        ProjectDocumentPolicy.validate(command.fileName(), command.contentType(), command.size());
        sessions.lockMentor(command.actorId());
        MentorSession current = sessions.findById(sessionId)
                .filter(session -> session.projectId().equals(command.projectId()))
                .orElseThrow(() -> new ResourceNotFoundException("MENTOR_SESSION_NOT_FOUND", "No se encontró la sesión de asesoría"));
        if (!current.mentorId().equals(command.actorId()) || current.status() == MentorSession.Status.CANCELLED || current.minutesDocumentId() != null) {
            throw new BusinessException("MENTOR_SESSION_FILE_CLOSED", "Solo puedes adjuntar un acta a tu sesión y cargarla una vez");
        }
        ProjectDocumentStorageResult stored = storage.store(new ProjectDocumentStorageRequest(command.projectId(),
                command.fileName(), command.contentType(), command.size(), command.content()));
        try {
            var document = project.addMentorSessionMinutes(stored.fileName(), stored.fileUrl(),
                    stored.contentType(), stored.size(), new UserId(command.actorId()), clock.instant());
            MentorSession updated = current.attachMinutesDocument(command.actorId(), document.id().value(), clock.instant());
            projects.save(project);
            sessions.save(updated);
            audit.recordProjectUpdated(command.projectId(), command.actorId());
            return updated;
        } catch (RuntimeException exception) {
            try {
                storage.delete(new ProjectDocumentStorageDeleteRequest(command.projectId(), stored.fileName(), stored.fileUrl()));
            } catch (RuntimeException cleanupError) {
                LOGGER.warn("No se pudo limpiar el acta después de fallar su registro", cleanupError);
            }
            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Optional<SessionRow> findSession(UUID sessionId) {
        return sessions.findById(sessionId).flatMap(session -> projects.findById(session.projectId())
                .map(project -> new SessionRow(session, project.name())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentorSession> listByProject(UUID projectId) {
        projects.findById(projectId).orElseThrow(() -> new ProjectNotFoundException(projectId));
        return sessions.findByProject(projectId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentorSession> listMine(UUID mentorId, Instant from, Instant to) {
        if (from != null && to != null && !from.isBefore(to)) {
            throw new BusinessException("MENTOR_SESSION_RANGE_INVALID", "El inicio del filtro debe ser anterior al fin");
        }
        return sessions.findByMentor(mentorId, from, to);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<SessionRow> pageMine(UUID mentorId, Instant from, Instant to, String query, Filter filter,
                                          UUID containing, int page, int size) {
        if (page < 0 || size < 1 || size > 50 || (query != null && query.length() > 120)) {
            throw new BusinessException("MENTOR_SESSION_FILTER_INVALID", "Usa una página no negativa, entre 1 y 50 resultados y hasta 120 caracteres");
        }
        String term = query == null ? "" : searchable(query.strip());
        var now = clock.instant();
        var names = new HashMap<UUID, String>();
        var matches = listMine(mentorId, from, to).stream()
                .filter(session -> matches(session, filter, now))
                .sorted(Comparator.comparing(MentorSession::startsAt).reversed().thenComparing(MentorSession::id))
                .map(session -> new SessionRow(session, names.computeIfAbsent(session.projectId(), id ->
                        projects.findById(id).map(Project::name).orElse("Proyecto"))))
                .filter(row -> term.isEmpty() || searchable(row.projectName()).contains(term)
                        || searchable(row.session().agenda()).contains(term))
                .toList();
        int totalPages = Math.ceilDiv(matches.size(), size);
        int current = Math.min(page, Math.max(0, totalPages - 1));
        if (containing != null) {
            for (int index = 0; index < matches.size(); index++) {
                if (containing.equals(matches.get(index).session().id())) {
                    current = index / size;
                    break;
                }
            }
        }
        int start = current * size;
        int end = start + Math.min(size, matches.size() - start);
        return new PagedResult<>(matches.subList(start, end), current, size, matches.size(), totalPages,
                current == 0, current >= totalPages - 1);
    }

    private static boolean matches(MentorSession session, Filter filter, Instant now) {
        if (filter == null) return true;
        boolean scheduled = session.status() == MentorSession.Status.SCHEDULED;
        boolean done = session.status() == MentorSession.Status.DONE;
        boolean toClose = scheduled && !session.endsAt().isAfter(now);
        boolean missingMinutes = done && session.attendeeNotes() == null && session.minutesDocumentId() == null;
        return switch (filter) {
            case SCHEDULED -> scheduled && !toClose;
            case TO_CLOSE -> toClose;
            case MISSING_MINUTES -> missingMinutes;
            case DONE -> done && !missingMinutes;
            case CANCELLED -> session.status() == MentorSession.Status.CANCELLED;
            case ACTION_REQUIRED -> toClose || missingMinutes;
        };
    }

    private static String searchable(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }

    @Override
    @Transactional(readOnly = true)
    public MinutesFile downloadMinutes(UUID projectId, UUID sessionId, UUID mentorId) {
        var project = activeMentorship(projectId, mentorId);
        var session = sessions.findById(sessionId)
                .filter(item -> projectId.equals(item.projectId()) && mentorId.equals(item.mentorId()))
                .orElseThrow(() -> new ResourceNotFoundException("MENTOR_SESSION_NOT_FOUND", "No se encontró la sesión"));
        var document = project.documents().stream()
                .filter(item -> item.id().value().equals(session.minutesDocumentId()))
                .findFirst().orElseThrow(() -> new ResourceNotFoundException("MENTOR_SESSION_FILE_NOT_FOUND", "No se encontró el acta"));
        return new MinutesFile(document.fileName(), storage.read(projectId, document.fileName()));
    }

    private Project activeMentorship(UUID projectId, UUID mentorId) {
        Project project = projects.findById(projectId).orElseThrow(() -> new ProjectNotFoundException(projectId));
        if (!project.hasActiveMember(new UserId(mentorId), ProjectMemberRole.MENTOR)) {
            throw new BusinessException("MENTOR_SESSION_FORBIDDEN", "Solo el mentor activo puede gestionar sesiones de este proyecto");
        }
        return project;
    }

    private void ensureNoOverlap(MentorSession session, UUID excludingSessionId) {
        if (sessions.overlaps(session.mentorId(), session.startsAt(), session.endsAt(), excludingSessionId)) {
            throw new BusinessException("MENTOR_SESSION_OVERLAP", "El docente ya tiene otra sesión en ese horario");
        }
    }

    private Set<UUID> participantIds(Project project, UUID mentorId) {
        Set<UUID> recipients = new LinkedHashSet<>();
        project.members().stream().filter(member -> member.active()
                && (member.role() == ProjectMemberRole.OWNER || member.role() == ProjectMemberRole.MEMBER))
                .map(member -> member.userId().value()).forEach(recipients::add);
        recipients.addAll(teamMembers.activeLinkedTeamMemberIds(project.id().value()));
        recipients.remove(mentorId);
        return recipients;
    }
}
