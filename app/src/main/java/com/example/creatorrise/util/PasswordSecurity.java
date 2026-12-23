package com.example.creatorrise.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Cryptographic Password Security Utility.
 * Enforces PBKDF2WithHmacSHA256 with cryptographically secure random salt
 * and constant-time comparison to prevent timing attacks.
 * Pure Java 11 — zero third-party dependencies.
 */
public final class PasswordSecurity {

    public static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
    public static final int DEFAULT_ITERATIONS = 12000;
    public static final int KEY_LENGTH_BITS = 256;
    public static final int SALT_BYTES = 16;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PasswordSecurity() {}

    /**
     * Generates a 128-bit (16 bytes) cryptographically secure random salt, Base64 encoded.
     */
    public static String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Computes PBKDF2WithHmacSHA256 hash of password with the given salt and iteration count.
     * Returns Base64 encoded hash string.
     */
    public static String hashPassword(String password, String saltBase64, int iterations) {
        if (password == null || saltBase64 == null) {
            throw new IllegalArgumentException("Password and salt must not be null");
        }
        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(HASH_ALGORITHM);
            byte[] hash = skf.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Cryptographic failure computing password hash", e);
        }
    }

    public static String hashPassword(String password, String saltBase64) {
        return hashPassword(password, saltBase64, DEFAULT_ITERATIONS);
    }

    /**
     * Verifies that the provided raw password matches the stored PBKDF2 hash using constant-time comparison.
     */
    public static boolean verifyPassword(String rawPassword, String storedHashBase64, String saltBase64, int iterations) {
        if (rawPassword == null || storedHashBase64 == null || saltBase64 == null) {
            return false;
        }
        try {
            String computedHashBase64 = hashPassword(rawPassword, saltBase64, iterations);
            byte[] a = Base64.getDecoder().decode(computedHashBase64);
            byte[] b = Base64.getDecoder().decode(storedHashBase64);
            return MessageDigest.isEqual(a, b);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean verifyPassword(String rawPassword, String storedHashBase64, String saltBase64) {
        return verifyPassword(rawPassword, storedHashBase64, saltBase64, DEFAULT_ITERATIONS);
    }
}
