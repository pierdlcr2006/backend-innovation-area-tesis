package com.tecsup.edu.pe.innovationarea.modules.applications.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public class ApplicationLifecyclePolicy {

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED = new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED.put(ApplicationStatus.DRAFT, EnumSet.of(ApplicationStatus.SUBMITTED, ApplicationStatus.PRE_SELECTED, ApplicationStatus.WITHDRAWN));
        ALLOWED.put(ApplicationStatus.SUBMITTED, EnumSet.of(ApplicationStatus.UNDER_REVIEW, ApplicationStatus.OBSERVED, ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN));
        ALLOWED.put(ApplicationStatus.UNDER_REVIEW, EnumSet.of(ApplicationStatus.OBSERVED, ApplicationStatus.ACCEPTED, ApplicationStatus.REJECTED, ApplicationStatus.PRE_SELECTED));
        ALLOWED.put(ApplicationStatus.OBSERVED, EnumSet.of(ApplicationStatus.SUBMITTED));
        ALLOWED.put(ApplicationStatus.PRE_SELECTED, EnumSet.of(ApplicationStatus.ACCEPTED, ApplicationStatus.REJECTED, ApplicationStatus.CONVERTED_TO_PROJECT));
        ALLOWED.put(ApplicationStatus.ACCEPTED, EnumSet.of(ApplicationStatus.CONVERTED_TO_PROJECT));
        ALLOWED.put(ApplicationStatus.REJECTED, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED.put(ApplicationStatus.WITHDRAWN, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED.put(ApplicationStatus.CONVERTED_TO_PROJECT, EnumSet.noneOf(ApplicationStatus.class));
    }

    public void ensureCanTransition(ApplicationStatus current, ApplicationStatus next) {
        if (!ALLOWED.getOrDefault(current, Set.of()).contains(next)) {
            throw new BusinessException("APPLICATION_INVALID_STATUS_TRANSITION",
                    "Application status cannot change from " + current + " to " + next);
        }
    }
}
