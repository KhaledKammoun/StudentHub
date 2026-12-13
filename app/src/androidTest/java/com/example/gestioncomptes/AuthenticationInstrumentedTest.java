package com.example.gestioncomptes;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.security.GeneralSecurityException;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class AuthenticationInstrumentedTest {

    @Test
    public void loginAcceptsValidCredentialsAndEmailCaseVariations()
            throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "authentication_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);
        String email = "login-" + System.nanoTime() + "@example.com";
        String password = "valid-password";

        try {
            assertTrue(database.insererUtilisateurHache(
                    "Test", "Login", email, PasswordHasher.hash(password)));

            assertNotNull(AuthenticationService.authenticate(database, email, password));
            assertNotNull(AuthenticationService.authenticate(
                    database, email.toUpperCase(java.util.Locale.ROOT), password));
            assertNull(AuthenticationService.authenticate(database, email, "wrong-password"));
            assertNull(AuthenticationService.authenticate(
                    database, "unknown-" + email, password));
            assertNull(AuthenticationService.authenticate(database, email, null));
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void emailValidationUsesAndroidEmailPattern() {
        assertTrue(FormValidation.isValidEmail("student@example.com"));
        assertFalse(FormValidation.isValidEmail("student.example.com"));
        assertFalse(FormValidation.isValidEmail("student@"));
    }
}
