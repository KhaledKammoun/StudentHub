package com.example.gestioncomptes;

import org.junit.Test;

import java.security.GeneralSecurityException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class PasswordHasherTest {

    @Test
    public void hashUsesSaltAndVerifiesOnlyMatchingPassword() throws GeneralSecurityException {
        String password = "correct horse battery staple";
        String firstHash = PasswordHasher.hash(password);
        String secondHash = PasswordHasher.hash(password);

        assertNotEquals(firstHash, secondHash);
        assertEquals(3, firstHash.split(":", -1).length);
        assertTrue(PasswordHasher.verify(password, firstHash));
        assertFalse(PasswordHasher.verify("different password", firstHash));
    }

    @Test
    public void verifyRejectsMalformedHashes() throws GeneralSecurityException {
        assertFalse(PasswordHasher.verify("password", null));
        assertFalse(PasswordHasher.verify("password", "not-a-password-hash"));
        assertFalse(PasswordHasher.verify("password", "999999999:abcd:abcd"));
    }
}
