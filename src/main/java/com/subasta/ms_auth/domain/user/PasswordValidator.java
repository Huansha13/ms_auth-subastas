package com.subasta.ms_auth.domain.user;

public class PasswordValidator {

    private PasswordValidator() {}

    public static boolean isValid(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        int criteria = 0;
        if (password.chars().anyMatch(Character::isUpperCase)) criteria++;
        if (password.chars().anyMatch(Character::isLowerCase)) criteria++;
        if (password.chars().anyMatch(Character::isDigit)) criteria++;
        if (password.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch))) criteria++;
        return criteria >= 3;
    }
}
