package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.campus;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.CampusLookupPort;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;

@Component
public class StaticProjectCampusLookupAdapter implements CampusLookupPort {

    private static final Set<String> ENABLED_CAMPUSES = Set.of("LIMA");

    @Override
    public boolean existsByCode(String campusCode) {
        return campusCode != null && ENABLED_CAMPUSES.contains(campusCode.trim().toUpperCase(Locale.ROOT));
    }
}
