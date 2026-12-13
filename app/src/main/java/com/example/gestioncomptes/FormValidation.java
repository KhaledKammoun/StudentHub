package com.example.gestioncomptes;

import android.util.Patterns;

public final class FormValidation {

    private FormValidation() {
    }

    public static boolean isRequired(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean hasMinimumLength(String value, int minimumLength) {
        return value != null && value.length() >= minimumLength;
    }

    public static boolean passwordsMatch(String password, String confirmation) {
        return password != null && password.equals(confirmation);
    }

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}
