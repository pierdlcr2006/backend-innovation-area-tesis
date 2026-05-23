package com.tecsup.edu.pe.innovationarea.modules.auth.domain.service;

public class PasswordPolicy {

    public boolean isStrong(String rawPassword) {
        return rawPassword != null
                && rawPassword.length() >= 10
                && rawPassword.chars().anyMatch(Character::isUpperCase)
                && rawPassword.chars().anyMatch(Character::isLowerCase)
                && rawPassword.chars().anyMatch(Character::isDigit);
    }
}
