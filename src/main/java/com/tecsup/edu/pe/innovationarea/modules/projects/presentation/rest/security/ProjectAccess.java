package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.security;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectFeedbackRecipientPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.UUID;

/** Restringe las operaciones del proyecto, además del permiso general del endpoint. */
@Component("projectAccess")
public class ProjectAccess {

    private final ProjectRepositoryPort projects;
    private final ProjectFeedbackRecipientPort teamMembers;

    public ProjectAccess(ProjectRepositoryPort projects, ProjectFeedbackRecipientPort teamMembers) {
        this.projects = projects;
        this.teamMembers = teamMembers;
    }

    public boolean canEdit(UUID projectId, Authentication authentication) {
        if (actor(authentication) == null) {
            return false;
        }
        return projects.findById(projectId)
                .filter(project -> !project.deleted())
                .map(project -> isCoordinator(authentication) || isOwner(project, authentication))
                .orElse(false);
    }

    public boolean canChangeStatus(UUID projectId, String requestedStatus, Authentication authentication) {
        if (actor(authentication) == null || requestedStatus == null) {
            return false;
        }
        String status = requestedStatus.trim().toUpperCase(Locale.ROOT);
        String permission = switch (status) {
            case "DRAFT", "SUBMITTED" -> "PROJECT_SUBMIT";
            case "IN_REVIEW" -> "PROJECT_REVIEW";
            case "APPROVED", "INCUBATION", "COMPLETED" -> "PROJECT_APPROVE";
            case "REJECTED" -> "PROJECT_REJECT";
            case "ARCHIVED" -> "PROJECT_ARCHIVE";
            default -> null;
        };
        if (permission == null || !hasPermission(authentication, permission)) {
            return false;
        }
        return projects.findById(projectId)
                .filter(project -> !project.deleted())
                .map(project -> switch (status) {
                    case "DRAFT", "SUBMITTED" -> isOwner(project, authentication);
                    default -> true;
                })
                .orElse(false);
    }

    public boolean canViewMentoring(UUID projectId, Authentication authentication) {
        if (actor(authentication) == null) {
            return false;
        }
        return projects.findById(projectId)
                .filter(project -> !project.deleted())
                .map(project -> isCoordinator(authentication) || (isTeacher(authentication)
                        ? project.hasActiveMember(new UserId(actor(authentication).id()), ProjectMemberRole.MENTOR)
                        : project.members().stream()
                        .anyMatch(member -> member.active() && member.userId().value().equals(actor(authentication).id()))))
                .orElse(false);
    }

    public boolean canViewSession(UUID projectId, Authentication authentication) {
        if (canViewMentoring(projectId, authentication)) {
            return true;
        }
        return actor(authentication) != null && !isTeacher(authentication)
                && projects.findById(projectId).filter(project -> !project.deleted()).isPresent()
                && java.util.Optional.ofNullable(teamMembers.activeLinkedTeamMemberIds(projectId))
                .orElseGet(java.util.Set::of).contains(actor(authentication).id());
    }

    /** El chat no concede acceso global al coordinador: exige membresía activa de proyecto o equipo. */
    public boolean canUseMessages(UUID projectId, Authentication authentication) {
        if (actor(authentication) == null) {
            return false;
        }
        UUID actorId = actor(authentication).id();
        if (isTeacher(authentication) && !isCoordinator(authentication)) {
            return isMentor(projectId, authentication);
        }
        return projects.findById(projectId)
                .filter(project -> !project.deleted())
                .map(project -> project.members().stream()
                        .anyMatch(member -> member.active() && member.userId().value().equals(actorId))
                        || java.util.Optional.ofNullable(teamMembers.activeLinkedTeamMemberIds(projectId))
                        .orElseGet(java.util.Set::of).contains(actorId))
                .orElse(false);
    }

    /** Docentes y estudiantes consultan los proyectos vinculados a su trabajo. */
    public boolean canViewProject(UUID projectId, Authentication authentication) {
        if (actor(authentication) == null) {
            return false;
        }
        if (isCoordinator(authentication)) return true;
        if (isTeacher(authentication)) return isMentor(projectId, authentication);
        if (actor(authentication).roles().contains("STUDENT")) return canUseMessages(projectId, authentication);
        return true;
    }

    public boolean canCompleteStage(UUID projectId, Authentication authentication) {
        if (isTeacher(authentication) && !isCoordinator(authentication)) {
            return hasPermission(authentication, "PROJECT_STAGE_COMPLETE") && isMentor(projectId, authentication);
        }
        return (hasPermission(authentication, "PROJECT_UPDATE") && canEdit(projectId, authentication))
                || (hasPermission(authentication, "PROJECT_STAGE_COMPLETE") && isMentor(projectId, authentication));
    }

    public boolean isMentor(UUID projectId, Authentication authentication) {
        if (actor(authentication) == null) {
            return false;
        }
        return projects.findById(projectId)
                .filter(project -> !project.deleted())
                .map(project -> project.hasActiveMember(new UserId(actor(authentication).id()), ProjectMemberRole.MENTOR))
                .orElse(false);
    }

    private boolean isOwner(Project project, Authentication authentication) {
        return project.hasActiveMember(new UserId(actor(authentication).id()), ProjectMemberRole.OWNER);
    }

    private boolean isCoordinator(Authentication authentication) {
        return hasPermission(authentication, "PROJECT_APPROVE");
    }

    private boolean isTeacher(Authentication authentication) {
        return actor(authentication) != null && actor(authentication).roles().contains("TEACHER");
    }

    private boolean hasPermission(Authentication authentication, String permission) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> permission.equals(authority.getAuthority()));
    }

    private AuthenticatedUser actor(Authentication authentication) {
        return authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user ? user : null;
    }
}
