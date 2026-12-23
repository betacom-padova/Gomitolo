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

import com.gomitolo.be.dto.input.DeleteAccountReq;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

public class DeleteAccountReqTest {

	private static ValidatorFactory factory;
	private static Validator validator;

	private DeleteAccountReq req;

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

		req = new DeleteAccountReq();

		req.setPassword("testPassword");
	}

	// ==============================
	// HELPER METHODS
	// ==============================

	private void assertViolation(Set<ConstraintViolation<DeleteAccountReq>> violations, String field, String message) {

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
	void validDeleteAccountRequest() {

		var violations = validator.validate(req);

		assertTrue(violations.isEmpty());
	}

	// ==============================
	// PASSWORD VALIDATION TESTS
	// ==============================

	@Test
	void deleteAccountWithoutPassword() {

		req.setPassword(null);

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "password", "current-pwd-ntfnd");
	}

	@Test
	void deleteAccountWithEmptyPassword() {

		req.setPassword("");

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "password", "current-pwd-ntfnd");
	}

	@Test
	void deleteAccountWithBlankPassword() {

		req.setPassword("   ");

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "password", "current-pwd-ntfnd");
	}

	// ==============================
	// SECURITY TESTS
	// ==============================

	@Test
	void passwordIsExcludedFromToString() {

		req.setPassword("secretDeletePassword123");

		String result = req.toString();

		assertNotNull(result);

		// Sensitive information must not appear in the string
		assertFalse(result.contains("secretDeletePassword123"));
		assertFalse(result.contains("password="));
	}

}