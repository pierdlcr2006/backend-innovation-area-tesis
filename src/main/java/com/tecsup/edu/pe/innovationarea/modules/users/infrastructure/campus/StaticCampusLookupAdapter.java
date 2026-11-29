package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.campus;

import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.CampusLookupPort;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class StaticCampusLookupAdapter implements CampusLookupPort {

    private static final Set<String> CAMPUS_CODES = Set.of("LIMA", "AREQUIPA", "TRUJILLO", "CENTRO");

    @Override
    public boolean existsByCode(String campusCode) {
        return campusCode != null && CAMPUS_CODES.contains(campusCode.trim().toUpperCase());
    }
}
