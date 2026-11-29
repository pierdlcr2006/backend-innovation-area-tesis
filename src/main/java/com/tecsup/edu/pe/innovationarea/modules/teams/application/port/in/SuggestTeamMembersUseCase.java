package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamGroupingCandidatePort.GroupingCandidate;

import java.util.List;
import java.util.UUID;

public interface SuggestTeamMembersUseCase {

    List<GroupingCandidate> suggest(UUID teamId, UUID actorId, String careerCode, String areaCode, int limit);
}
