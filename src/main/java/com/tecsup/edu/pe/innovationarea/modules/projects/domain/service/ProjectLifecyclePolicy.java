package com.tecsup.edu.pe.innovationarea.modules.projects.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.InvalidProjectStatusTransitionException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStatus;

import java.util.Map;
import java.util.Set;

public class ProjectLifecyclePolicy {

    private static final Map<ProjectStatus, Set<ProjectStatus>> ALLOWED_TRANSITIONS = Map.of(
            ProjectStatus.DRAFT, Set.of(ProjectStatus.SUBMITTED, ProjectStatus.ARCHIVED),
            ProjectStatus.SUBMITTED, Set.of(ProjectStatus.IN_REVIEW, ProjectStatus.REJECTED, ProjectStatus.ARCHIVED),
            ProjectStatus.IN_REVIEW, Set.of(ProjectStatus.APPROVED, ProjectStatus.REJECTED, ProjectStatus.ARCHIVED),
            ProjectStatus.APPROVED, Set.of(ProjectStatus.INCUBATION, ProjectStatus.COMPLETED, ProjectStatus.ARCHIVED),
            ProjectStatus.REJECTED, Set.of(ProjectStatus.DRAFT, ProjectStatus.ARCHIVED),
            ProjectStatus.INCUBATION, Set.of(ProjectStatus.COMPLETED, ProjectStatus.ARCHIVED),
            ProjectStatus.COMPLETED, Set.of(ProjectStatus.ARCHIVED),
            ProjectStatus.ARCHIVED, Set.of()
    );

    public void ensureTransitionAllowed(ProjectStatus current, ProjectStatus next) {
        if (current == next) {
            return;
        }
        if (!ALLOWED_TRANSITIONS.getOrDefault(current, Set.of()).contains(next)) {
            throw new InvalidProjectStatusTransitionException(current, next);
        }
    }
}
