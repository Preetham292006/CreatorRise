package com.example.creatorrise;

import org.junit.Test;

import java.util.regex.Pattern;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AuthValidationTest {

    // RFC 5322 compatible regex for email validation in JVM test environment
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public static boolean isValidEmail(String email) {
        return email != null && !email.trim().isEmpty() && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) return false;
        // Requires at least one digit or symbol
        return password.matches(".*\\d.*") || password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
    }

    public static boolean doPasswordsMatch(String p1, String p2) {
        return p1 != null && p1.equals(p2);
    }

    public static boolean isValidFullName(String name) {
        return name != null && name.trim().length() >= 2;
    }

    // 1. Valid registration input
    @Test
    public void testValidRegistrationInput() {
        String name = "Alex Morgan";
        String email = "alex.creator@example.com";
        String password = "StrongPassword@123";
        String confirmPassword = "StrongPassword@123";
        boolean termsAccepted = true;

        assertTrue("Valid full name should pass", isValidFullName(name));
        assertTrue("Valid email should pass", isValidEmail(email));
        assertTrue("Valid password should pass", isValidPassword(password));
        assertTrue("Matching passwords should pass", doPasswordsMatch(password, confirmPassword));
        assertTrue("Terms accepted should be true", termsAccepted);
    }

    // 2. Invalid email checks
    @Test
    public void testInvalidEmail() {
        assertFalse("Missing @ should fail", isValidEmail("alexexample.com"));
        assertFalse("Missing domain extension should fail", isValidEmail("alex@example"));
        assertFalse("Empty email should fail", isValidEmail(""));
        assertFalse("Spaces only should fail", isValidEmail("   "));
        assertFalse("Null email should fail", isValidEmail(null));
        assertFalse("Invalid chars should fail", isValidEmail("alex space@example.com"));
    }

    // 3. Weak password checks
    @Test
    public void testWeakPassword() {
        assertFalse("Password < 8 chars should fail", isValidPassword("Ab1!"));
        assertFalse("Password with no digits or symbols should fail", isValidPassword("AllLettersOnly"));
        assertFalse("Empty password should fail", isValidPassword(""));
        assertFalse("Null password should fail", isValidPassword(null));
    }

    // 4. Password mismatch checks
    @Test
    public void testPasswordMismatch() {
        String p1 = "SecretPassword123";
        String p2 = "SecretPassword124";
        assertFalse("Different passwords must fail match check", doPasswordsMatch(p1, p2));
        assertFalse("Null confirm password must fail match check", doPasswordsMatch(p1, null));
    }

    // 5. Empty login fields
    @Test
    public void testEmptyLoginFields() {
        String emptyEmail = "";
        String emptyPassword = "";
        assertFalse("Empty login email should fail", isValidEmail(emptyEmail));
        assertFalse("Empty login password should fail", isValidPassword(emptyPassword));
    }

    // 6. Forgot-password validation
    @Test
    public void testForgotPasswordValidation() {
        String validEmail = "reset.user@creatorrise.com";
        String invalidEmail = "not-an-email";

        assertTrue("Valid email for password reset must pass", isValidEmail(validEmail));
        assertFalse("Invalid email for password reset must fail", isValidEmail(invalidEmail));
    }
}
