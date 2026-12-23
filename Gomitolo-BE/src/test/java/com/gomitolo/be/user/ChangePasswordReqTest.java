package com.gomitolo.be.user;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gomitolo.be.dto.input.ChangePasswordReq;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

public class ChangePasswordReqTest {

	private static ValidatorFactory factory;
	private static Validator validator;

	private ChangePasswordReq req;

	// ==============================
	// TEST CONFIGURATION
	// ==============================

	@BeforeAll
	static void initializeValidator() {

		factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
	}

	@AfterAll
	static void closeValidator() {

		if (factory != null) {
			factory.close();
		}
	}

	@BeforeEach
	void setUp() {

		req = new ChangePasswordReq();

		req.setCurrentPassword("testPassword");
		req.setNewPassword("newTestPassword");
	}

	// ==============================
	// HELPER METHODS
	// ==============================

	private void assertViolation(Set<ConstraintViolation<ChangePasswordReq>> violations, String field, String message) {

		assertFalse(violations.isEmpty());

		assertTrue(
				violations.stream()
						.anyMatch(violation -> violation.getPropertyPath().toString().equals(field)
								&& violation.getMessage().equals(message)),
				"Expected violation: " + field + " - " + message);
	}

	// ==============================
	// VALID REQUEST TESTS
	// ==============================

	@Test
	void validChangePasswordRequest() {

		var violations = validator.validate(req);

		assertTrue(violations.isEmpty());
	}

	// ==============================
	// CURRENT PASSWORD VALIDATION TESTS
	// ==============================

	@Test
	void changePasswordWithoutCurrentPassword() {

		req.setCurrentPassword(null);

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "currentPassword", "current-pwd-ntfnd");
	}

	@Test
	void changePasswordWithEmptyCurrentPassword() {

		req.setCurrentPassword("");

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "currentPassword", "current-pwd-ntfnd");
	}

	@Test
	void changePasswordWithBlankCurrentPassword() {

		req.setCurrentPassword("   ");

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "currentPassword", "current-pwd-ntfnd");
	}

	// ==============================
	// NEW PASSWORD VALIDATION TESTS
	// ==============================

	@Test
	void changePasswordWithoutNewPassword() {

		req.setNewPassword(null);

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "newPassword", "new-pwd-ntfnd");
	}

	@Test
	void changePasswordWithEmptyNewPassword() {

		req.setNewPassword("");

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "newPassword", "new-pwd-ntfnd");
	}

	@Test
	void changePasswordWithBlankNewPassword() {

		req.setNewPassword("   ");

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "newPassword", "new-pwd-ntfnd");
	}

	// ==============================
	// REQUIRED FIELD VALIDATION TESTS
	// ==============================

	@Test
	void changePasswordWithoutRequiredFields() {

		ChangePasswordReq emptyReq = new ChangePasswordReq();

		var violations = validator.validate(emptyReq);

		assertEquals(2, violations.size());

		assertViolation(violations, "currentPassword", "current-pwd-ntfnd");

		assertViolation(violations, "newPassword", "new-pwd-ntfnd");
	}

	// ==============================
	// SECURITY TESTS
	// ==============================

	@Test
	void currentPasswordIsExcludedFromToString() {

		req.setCurrentPassword("secretCurrentPassword123");

		String result = req.toString();

		assertNotNull(result);

		// The current password must not appear in the string
		assertFalse(result.contains("secretCurrentPassword123"));
		assertFalse(result.contains("currentPassword="));
	}

	@Test
	void newPasswordIsExcludedFromToString() {

		req.setNewPassword("secretNewPassword456");

		String result = req.toString();

		assertNotNull(result);

		// The new password must not appear in the string
		assertFalse(result.contains("secretNewPassword456"));
		assertFalse(result.contains("newPassword="));
	}

	@Test
	void bothPasswordsAreExcludedFromToString() {

		req.setCurrentPassword("secretCurrentPassword123");
		req.setNewPassword("secretNewPassword456");

		String result = req.toString();

		assertNotNull(result);

		// Neither password must appear in the string
		assertFalse(result.contains("secretCurrentPassword123"));
		assertFalse(result.contains("secretNewPassword456"));

		assertFalse(result.contains("currentPassword="));
		assertFalse(result.contains("newPassword="));
	}

}