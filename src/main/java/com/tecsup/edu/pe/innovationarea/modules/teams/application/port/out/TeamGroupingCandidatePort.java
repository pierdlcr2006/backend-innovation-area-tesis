package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.util.List;
import java.util.UUID;

public interface TeamGroupingCandidatePort {

    List<GroupingCandidate> suggest(UUID teamId, UUID leaderId, String campusCode, String careerCode, String areaCode, int limit);

    record GroupingCandidate(UUID userId, String fullName, String institutionalEmail,
                             String campusCode, String careerCode, String areaCode,
                             String photoUrl, int affinityScore) {
    }
}
