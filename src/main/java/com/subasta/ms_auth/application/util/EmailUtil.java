package com.subasta.ms_auth.application.util;

import java.util.regex.Pattern;

public final class EmailUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    private EmailUtil() {
    }

    public static String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    public static boolean isValid(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
}
