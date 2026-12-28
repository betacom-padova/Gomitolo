package com.gomitolo.be.user;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gomitolo.be.dto.input.LoginReq;
import com.gomitolo.be.dto.input.ValidationGroup;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

public class LoginReqTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private LoginReq req;

    // =========================================================
    // TEST CONFIGURATION
    // =========================================================

    // Initialize the validator before executing all tests
    @BeforeAll
    static void initializeValidator() {

        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // Release validator resources after all tests
    @AfterAll
    static void closeValidator() {

        if (factory != null) {
            factory.close();
        }
    }

    // Initialize a valid login request before each test
    @BeforeEach
    void setUp() {

        req = new LoginReq();

        req.setUsername("testUser");
        req.setPassword("testPassword");
    }

    // =========================================================
    // HELPER METHODS
    // =========================================================

    // Verify that a specific field contains the expected violation
    private void assertViolation(
            Set<ConstraintViolation<LoginReq>> violations,
            String field,
            String message) {

        assertFalse(violations.isEmpty());

        assertTrue(
                violations.stream().anyMatch(violation ->
                        violation.getPropertyPath().toString().equals(field)
                        && violation.getMessage().equals(message)),
                "Expected violation: " + field + " - " + message
        );
    }

    // =========================================================
    // VALID LOGIN REQUEST
    // =========================================================

    // 1. Verify that valid credentials produce no validation errors
    @Test
    void validLoginRequest() {

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertTrue(violations.isEmpty());
    }

    // =========================================================
    // USERNAME VALIDATION TESTS
    // =========================================================

    // 2. Reject a null username
    @Test
    void loginWithoutUsername() {

        req.setUsername(null);

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertEquals(1, violations.size());
        assertViolation(violations, "username", "user-ntfnd");
    }

    // 3. Reject an empty username
    @Test
    void loginWithEmptyUsername() {

        req.setUsername("");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertEquals(1, violations.size());
        assertViolation(violations, "username", "user-ntfnd");
    }

    // 4. Reject a username containing only whitespace
    @Test
    void loginWithBlankUsername() {

        req.setUsername("   ");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertEquals(1, violations.size());
        assertViolation(violations, "username", "user-ntfnd");
    }

    // =========================================================
    // PASSWORD VALIDATION TESTS
    // =========================================================

    // 5. Reject a null password
    @Test
    void loginWithoutPassword() {

        req.setPassword(null);

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertEquals(1, violations.size());
        assertViolation(violations, "password", "user-ntfnd");
    }

    // 6. Reject an empty password
    @Test
    void loginWithEmptyPassword() {

        req.setPassword("");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertEquals(1, violations.size());
        assertViolation(violations, "password", "user-ntfnd");
    }

    // 7. Reject a password containing only whitespace
    @Test
    void loginWithBlankPassword() {

        req.setPassword("   ");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertEquals(1, violations.size());
        assertViolation(violations, "password", "user-ntfnd");
    }

    // =========================================================
    // MULTIPLE VALIDATION ERRORS
    // =========================================================

    // 8. Verify that both missing credentials produce violations
    @Test
    void loginWithoutCredentials() {

        req.setUsername(null);
        req.setPassword(null);

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        // Both fields must produce a validation error
        assertEquals(2, violations.size());

        assertViolation(violations, "username", "user-ntfnd");
        assertViolation(violations, "password", "user-ntfnd");
    }

    // =========================================================
    // SECURITY TESTS
    // =========================================================

    // 9. Verify that the password is excluded from toString()
    @Test
    void passwordIsExcludedFromToString() {

        req.setPassword("secretLoginPassword123");

        String result = req.toString();

        assertNotNull(result);

        // The password must not appear in the generated string
        assertFalse(result.contains("secretLoginPassword123"));
        assertFalse(result.contains("password="));

        // The username must still be included
        assertTrue(result.contains("testUser"));
    }
    
    @Test
    void loginValidationUsesCreateGroup() {

        LoginReq req = new LoginReq();

        // Validate using the default validation group
        Set<ConstraintViolation<LoginReq>> defaultViolations =
                validator.validate(req);

        assertTrue(defaultViolations.isEmpty());

        // Validate using the Create validation group
        Set<ConstraintViolation<LoginReq>> createViolations =
                validator.validate(
                        req,
                        ValidationGroup.Create.class
                );

        assertEquals(2, createViolations.size());
    }
}