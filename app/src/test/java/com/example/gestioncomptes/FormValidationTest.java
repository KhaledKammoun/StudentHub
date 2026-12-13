package com.example.gestioncomptes;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FormValidationTest {

    @Test
    public void requiredTextRejectsNullEmptyAndWhitespace() {
        assertFalse(FormValidation.isRequired(null));
        assertFalse(FormValidation.isRequired(""));
        assertFalse(FormValidation.isRequired("  "));
        assertTrue(FormValidation.isRequired(" Student "));
    }

    @Test
    public void minimumLengthIncludesTheBoundary() {
        assertFalse(FormValidation.hasMinimumLength("A", 2));
        assertTrue(FormValidation.hasMinimumLength("Al", 2));
        assertFalse(FormValidation.hasMinimumLength("12345", 6));
        assertTrue(FormValidation.hasMinimumLength("123456", 6));
    }

    @Test
    public void passwordConfirmationMustMatchExactly() {
        assertTrue(FormValidation.passwordsMatch("secret1", "secret1"));
        assertFalse(FormValidation.passwordsMatch("secret1", "secret2"));
        assertFalse(FormValidation.passwordsMatch(null, "secret1"));
    }
}
