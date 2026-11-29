package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface UserLookupPort {

    boolean existsActiveById(UUID userId);

    boolean isActiveTeacher(UUID userId);

    List<MentorCandidate> searchActiveTeachers(String search);

    Map<UUID, MemberProfile> findMemberProfiles(List<UUID> userIds);

    record MemberProfile(String fullName, String photoUrl) {}

    record MentorCandidate(UUID id, String fullName, String institutionalEmail) {}

}
