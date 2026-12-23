package com.gomitolo.be.user;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.dto.input.ValidationGroup;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

public class UserReqTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    private UserReq req;

    // =========================================================
    // TEST CONFIGURATION
    // =========================================================

    // Initialize the validator before executing the tests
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

    // Initialize a valid request before each test
    @BeforeEach
    void setUp() {

        req = new UserReq();

        req.setUsername("testUser");
        req.setPassword("testPassword");
        req.setEmail("testuser@example.com");
        req.setPhoneNumber("3331234567");
        req.setRole("CUSTOMER");
    }

    // =========================================================
    // HELPER METHODS
    // =========================================================

    // Verify that a specific field contains the expected violation
    private void assertViolation(
            Set<ConstraintViolation<UserReq>> violations,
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
    // CREATE VALIDATION TESTS
    // =========================================================

    // 1. Verify that a valid create request has no violations
    @Test
    void validCreateRequest() {

        Set<ConstraintViolation<UserReq>> violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertTrue(violations.isEmpty());
    }

    // 2. Verify that the ID is not required during registration
    @Test
    void createWithoutId() {

        req.setIdUser(null);

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertTrue(violations.isEmpty());
    }

    // 3. Reject a null username
    @Test
    void createWithoutUsername() {

        req.setUsername(null);

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertViolation(violations, "username", "usrn-ntfnd");
    }

    // 4. Reject an empty username
    @Test
    void createWithEmptyUsername() {

        req.setUsername("");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertViolation(violations, "username", "usrn-ntfnd");
    }

    // 5. Reject a username containing only whitespace
    @Test
    void createWithBlankUsername() {

        req.setUsername("   ");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertViolation(violations, "username", "usrn-ntfnd");
    }

    // 6. Reject a null password
    @Test
    void createWithoutPassword() {

        req.setPassword(null);

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertViolation(violations, "password", "pwd-ntfnd");
    }

    // 7. Reject an empty password
    @Test
    void createWithEmptyPassword() {

        req.setPassword("");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertViolation(violations, "password", "pwd-ntfnd");
    }

    // 8. Reject a password containing only whitespace
    @Test
    void createWithBlankPassword() {

        req.setPassword("   ");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertViolation(violations, "password", "pwd-ntfnd");
    }

    // 9. Reject a null email
    @Test
    void createWithoutEmail() {

        req.setEmail(null);

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertViolation(violations, "email", "email-ntfnd");
    }

    // 10. Reject an empty email
    @Test
    void createWithEmptyEmail() {

        req.setEmail("");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertViolation(violations, "email", "email-ntfnd");
    }

    // 11. Reject an email containing only whitespace
    @Test
    void createWithBlankEmail() {

        req.setEmail("   ");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertViolation(violations, "email", "email-ntfnd");
    }

    // 12. Reject an invalid email format
    @Test
    void createWithInvalidEmail() {

        req.setEmail("invalidEmail");

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertViolation(violations, "email", "email-invalid");
    }

    // 13. Verify that the phone number is optional
    @Test
    void createWithoutPhoneNumber() {

        req.setPhoneNumber(null);

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertTrue(violations.isEmpty());
    }

    // 14. Verify that the role is optional during registration
    @Test
    void createWithoutRole() {

        req.setRole(null);

        var violations =
                validator.validate(req, ValidationGroup.Create.class);

        assertTrue(violations.isEmpty());
    }
    
    @Test
    void createWithoutRequiredFields() {

        UserReq emptyReq = new UserReq();

        var violations = validator.validate(
                emptyReq,
                ValidationGroup.Create.class
        );

        // Verify that all required fields are validated
        assertEquals(3, violations.size());

        assertViolation(
                violations,
                "username",
                "usrn-ntfnd"
        );

        assertViolation(
                violations,
                "password",
                "pwd-ntfnd"
        );

        assertViolation(
                violations,
                "email",
                "email-ntfnd"
        );
    }
    
    @Test
    void createWithAdminRole() {

        req.setRole("ADMIN");

        var violations = validator.validate(
                req,
                ValidationGroup.Create.class
        );

        // Role assignment is handled by the service
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void createWithOnlyRequiredFields() {

        UserReq minimalReq = new UserReq();

        minimalReq.setUsername("testUser");
        minimalReq.setPassword("testPassword");
        minimalReq.setEmail("testuser@example.com");

        var violations = validator.validate(
                minimalReq,
                ValidationGroup.Create.class
        );

        // Optional fields must not be required
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void registrationValidationUsesCreateGroup() {

        UserReq emptyReq = new UserReq();

        // Validate using the default group
        var defaultViolations = validator.validate(emptyReq);

        assertTrue(defaultViolations.isEmpty());

        // Validate using the Create group
        var createViolations = validator.validate(
                emptyReq,
                ValidationGroup.Create.class
        );

        assertEquals(3, createViolations.size());
    }
    
    

    // =========================================================
    // UPDATE VALIDATION TESTS
    // =========================================================

    // 15. Verify that a valid update request has no violations
    @Test
    void validUpdateRequest() {

        req.setIdUser(1);

        var violations =
                validator.validate(req, ValidationGroup.Update.class);

        assertTrue(violations.isEmpty());
    }

    // 16. Reject an update request without a user ID
    @Test
    void updateWithoutId() {

        req.setIdUser(null);

        var violations =
                validator.validate(req, ValidationGroup.Update.class);

        assertViolation(violations, "idUser", "usr-no-id");
    }

    // 17. Verify that partial updates are allowed
    @Test
    void updateWithOnlyId() {

        UserReq updateReq = new UserReq();
        updateReq.setIdUser(1);

        var violations =
                validator.validate(
                        updateReq,
                        ValidationGroup.Update.class
                );

        // All fields except the ID are optional during an update
        assertTrue(violations.isEmpty());
    }

    // 18. Reject an invalid email during an update
    @Test
    void updateWithInvalidEmail() {

        req.setIdUser(1);
        req.setEmail("invalidEmail");

        var violations =
                validator.validate(req, ValidationGroup.Update.class);

        assertViolation(violations, "email", "email-invalid");
    }

    // =========================================================
    // DELETE VALIDATION TESTS
    // =========================================================

    // 19. Verify that only the user ID is required for deletion
    @Test
    void validDeleteRequest() {

        UserReq deleteReq = new UserReq();
        deleteReq.setIdUser(1);

        var violations =
                validator.validate(
                        deleteReq,
                        ValidationGroup.Delete.class
                );

        assertTrue(violations.isEmpty());
    }

    // 20. Reject a delete request without a user ID
    @Test
    void deleteWithoutId() {

        UserReq deleteReq = new UserReq();

        var violations =
                validator.validate(
                        deleteReq,
                        ValidationGroup.Delete.class
                );

        assertViolation(violations, "idUser", "usr-no-id");
    }

    // =========================================================
    // SECURITY TESTS
    // =========================================================

    // 21. Verify that the password is excluded from toString()
    @Test
    void passwordIsExcludedFromToString() {

        req.setPassword("secretTestPassword123");

        String result = req.toString();

        assertNotNull(result);

        // Sensitive information must not appear in application logs
        assertFalse(result.contains("secretTestPassword123"));
        assertFalse(result.contains("password="));

        // Verify that non-sensitive fields are still included
        assertTrue(result.contains("testUser"));
    }
}