package com.tecsup.edu.pe.innovationarea.modules.auth.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaSettings;

import java.util.Optional;

public class MfaPolicy {

    public boolean shouldChallenge(Optional<MfaSettings> settings, boolean mfaEnabled) {
        return mfaEnabled && settings.map(MfaSettings::verified).orElse(false);
    }
}
