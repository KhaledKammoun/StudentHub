package com.example.gestioncomptes;

import java.security.GeneralSecurityException;

public final class AuthenticationService {

    private AuthenticationService() {
    }

    public static User authenticate(
            DatabaseHelper database,
            String email,
            String password
    ) throws GeneralSecurityException {
        if (email == null || password == null || email.trim().isEmpty()) {
            return null;
        }

        User user = database.chercherParEmail(DatabaseHelper.normalizeEmail(email));
        if (user == null || !PasswordHasher.verify(password, user.getPassword())) {
            return null;
        }
        return user;
    }
}
