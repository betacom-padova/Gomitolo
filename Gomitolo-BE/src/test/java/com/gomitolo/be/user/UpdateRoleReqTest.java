package com.gomitolo.be.user;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gomitolo.be.dto.input.UpdateRoleReq;
import com.gomitolo.be.enums.UserRole;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

public class UpdateRoleReqTest {

	private static ValidatorFactory factory;
	private static Validator validator;

	private UpdateRoleReq req;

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

		req = new UpdateRoleReq();

		req.setIdUser(1);
		req.setRole(UserRole.CUSTOMER);
	}

	// ==============================
	// HELPER METHODS
	// ==============================

	private void assertViolation(Set<ConstraintViolation<UpdateRoleReq>> violations, String field, String message) {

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
	void updateRoleToCustomer() {

		req.setRole(UserRole.CUSTOMER);

		var violations = validator.validate(req);

		assertTrue(violations.isEmpty());
	}

	@Test
	void updateRoleToAdmin() {

		req.setRole(UserRole.ADMIN);

		var violations = validator.validate(req);

		assertTrue(violations.isEmpty());
	}

	// ==============================
	// REQUIRED FIELD VALIDATION TESTS
	// ==============================

	@Test
	void updateRoleWithoutId() {

		req.setIdUser(null);

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "idUser", "usr-no-id");
	}

	@Test
	void updateRoleWithoutRole() {

		req.setRole(null);

		var violations = validator.validate(req);

		assertEquals(1, violations.size());

		assertViolation(violations, "role", "role-ntfnd");
	}

	@Test
	void updateRoleWithoutRequiredFields() {

		UpdateRoleReq emptyReq = new UpdateRoleReq();

		var violations = validator.validate(emptyReq);

		assertEquals(2, violations.size());

		assertViolation(violations, "idUser", "usr-no-id");

		assertViolation(violations, "role", "role-ntfnd");
	}

}