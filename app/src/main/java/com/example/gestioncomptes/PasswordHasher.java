package com.example.gestioncomptes;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA1";
    private static final int ITERATIONS = 1_300_000;
    private static final int MIN_ITERATIONS = 100_000;
    private static final int MAX_ITERATIONS = 5_000_000;
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int HASH_LENGTH_BYTES = 32;
    private static final int HASH_LENGTH_BITS = HASH_LENGTH_BYTES * 8;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    public static String hash(String password) throws GeneralSecurityException {
        if (password == null) {
            throw new IllegalArgumentException("Password must not be null.");
        }

        byte[] salt = new byte[SALT_LENGTH_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        byte[] derivedKey = derive(password, salt, ITERATIONS);
        return ITERATIONS + ":" + toHex(salt) + ":" + toHex(derivedKey);
    }

    public static boolean verify(String password, String encodedHash)
            throws GeneralSecurityException {
        if (password == null) {
            return false;
        }

        EncodedHash parsed = parse(encodedHash);
        if (parsed == null) {
            return false;
        }

        byte[] derivedKey = derive(password, parsed.salt, parsed.iterations);
        return MessageDigest.isEqual(derivedKey, parsed.hash);
    }

    static boolean isEncodedHash(String value) {
        return parse(value) != null;
    }

    private static byte[] derive(String password, byte[] salt, int iterations)
            throws GeneralSecurityException {
        char[] passwordChars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(
                passwordChars, salt, iterations, HASH_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM)
                    .generateSecret(spec)
                    .getEncoded();
        } finally {
            spec.clearPassword();
            Arrays.fill(passwordChars, '\0');
        }
    }

    private static EncodedHash parse(String value) {
        if (value == null) {
            return null;
        }

        String[] parts = value.split(":", -1);
        if (parts.length != 3) {
            return null;
        }

        final int iterations;
        try {
            iterations = Integer.parseInt(parts[0]);
        } catch (NumberFormatException exception) {
            return null;
        }
        if (iterations < MIN_ITERATIONS || iterations > MAX_ITERATIONS) {
            return null;
        }

        byte[] salt = fromHex(parts[1]);
        byte[] hash = fromHex(parts[2]);
        if (salt == null || salt.length != SALT_LENGTH_BYTES
                || hash == null || hash.length != HASH_LENGTH_BYTES) {
            return null;
        }
        return new EncodedHash(iterations, salt, hash);
    }

    private static String toHex(byte[] bytes) {
        char[] result = new char[bytes.length * 2];
        char[] digits = "0123456789abcdef".toCharArray();
        for (int i = 0; i < bytes.length; i++) {
            int value = bytes[i] & 0xff;
            result[i * 2] = digits[value >>> 4];
            result[i * 2 + 1] = digits[value & 0x0f];
        }
        return new String(result);
    }

    private static byte[] fromHex(String value) {
        if (value.length() % 2 != 0) {
            return null;
        }

        byte[] result = new byte[value.length() / 2];
        for (int i = 0; i < result.length; i++) {
            int high = Character.digit(value.charAt(i * 2), 16);
            int low = Character.digit(value.charAt(i * 2 + 1), 16);
            if (high < 0 || low < 0) {
                return null;
            }
            result[i] = (byte) ((high << 4) | low);
        }
        return result;
    }

    private static final class EncodedHash {
        private final int iterations;
        private final byte[] salt;
        private final byte[] hash;

        private EncodedHash(int iterations, byte[] salt, byte[] hash) {
            this.iterations = iterations;
            this.salt = salt;
            this.hash = hash;
        }
    }
}
