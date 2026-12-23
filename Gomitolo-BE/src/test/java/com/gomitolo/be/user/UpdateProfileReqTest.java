package com.gomitolo.be.user;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gomitolo.be.dto.input.UpdateProfileReq;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public class UpdateProfileReqTest {

	private static ValidatorFactory factory;
	private static Validator validator;

	private UpdateProfileReq req;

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

		req = new UpdateProfileReq();

		req.setUsername("testUser");
		req.setEmail("testuser@example.com");
		req.setPhoneNumber("3331234567");
	}

	// ==============================
	// HELPER METHODS
	// ==============================

	private void assertViolation(Set<ConstraintViolation<UpdateProfileReq>> violations, String field, String message) {

		assertFalse(violations.isEmpty());

		assertTrue(
				violations.stream()
						.anyMatch(violation -> violation.getPropertyPath().toString().equals(field)
								&& violation.getMessage().equals(message)),
				"Expected violation: " + field + " - " + message);
	}

	private void assertConstraintViolation(Set<ConstraintViolation<UpdateProfileReq>> violations, String field,
			Class<?> constraintType) {

		assertTrue(
				violations.stream()
						.anyMatch(violation -> violation.getPropertyPath().toString().equals(field) && violation
								.getConstraintDescriptor().getAnnotation().annotationType().equals(constraintType)),
				"Expected constraint violation: " + field + " - " + constraintType.getSimpleName());
	}

	// ==============================
	// VALID REQUEST TESTS
	// ==============================

	@Test
	void validUpdateProfileRequest() {

		var violations = validator.validate(req);

		assertTrue(violations.isEmpty());
	}

	@Test
	void emptyUpdateProfileRequest() {

		UpdateProfileReq emptyReq = new UpdateProfileReq();

		var violations = validator.validate(emptyReq);

		// All profile fields are optional
		assertTrue(violations.isEmpty());
	}

	@Test
	void updateWithOnlyUsername() {

		UpdateProfileReq partialReq = new UpdateProfileReq();
		partialReq.setUsername("updatedUser");

		var violations = validator.validate(partialReq);

		assertTrue(violations.isEmpty());
	}

	@Test
	void updateWithOnlyEmail() {

		UpdateProfileReq partialReq = new UpdateProfileReq();
		partialReq.setEmail("updated@example.com");

		var violations = validator.validate(partialReq);

		assertTrue(violations.isEmpty());
	}

	@Test
	void updateWithOnlyPhoneNumber() {

		UpdateProfileReq partialReq = new UpdateProfileReq();
		partialReq.setPhoneNumber("3339999999");

		var violations = validator.validate(partialReq);

		assertTrue(violations.isEmpty());
	}

	// ==============================
	// USERNAME VALIDATION TESTS
	// ==============================
	
	@Test
	void updateWithEmptyUsername() {

	    req.setUsername("");

	    var violations = validator.validate(req);

	    assertViolation(violations, "username", "usrn-ntfnd");
	}
	
	@Test
	void updateWithBlankUsername() {

	    req.setUsername("   ");

	    var violations = validator.validate(req);

	    assertViolation(violations, "username", "usrn-ntfnd");
	}
	
	@Test
	void updateWithMaximumUsernameLength() {

	    req.setUsername("a".repeat(50));

	    var violations = validator.validate(req);

	    assertTrue(violations.isEmpty());
	}
	
	@Test
	void updateWithUsernameExceedingMaximumLength() {

	    req.setUsername("a".repeat(51));

	    var violations = validator.validate(req);

	    assertConstraintViolation(
	            violations,
	            "username",
	            Size.class
	    );
	}
	
	// ==============================
	// EMAIL VALIDATION TESTS
	// ==============================
	
	@Test
	void updateWithEmptyEmail() {

	    req.setEmail("");

	    var violations = validator.validate(req);

	    assertViolation(violations, "email", "email-ntfnd");
	}
	
	@Test
	void updateWithBlankEmail() {

	    req.setEmail("   ");

	    var violations = validator.validate(req);

	    assertViolation(violations, "email", "email-ntfnd");
	}
	
	@Test
	void updateWithInvalidEmail() {

	    req.setEmail("invalidEmail");

	    var violations = validator.validate(req);

	    assertViolation(violations, "email", "email-invalid");
	}
	
	@Test
	void updateWithMaximumEmailLength() {

	    // Generate a valid email containing exactly 150 characters
	    String email = "a".repeat(64)
	            + "@"
	            + "b".repeat(63)
	            + "."
	            + "c".repeat(17)
	            + ".com";

	    req.setEmail(email);

	    var violations = validator.validate(req);

	    assertTrue(violations.isEmpty());
	}
	
	@Test
	void updateWithEmailExceedingMaximumLength() {

	    // Generate an email containing 151 characters
	    String email = "a".repeat(64)
	            + "@"
	            + "b".repeat(63)
	            + "."
	            + "c".repeat(18)
	            + ".com";

	    req.setEmail(email);

	    var violations = validator.validate(req);

	    assertConstraintViolation(
	            violations,
	            "email",
	            Size.class
	    );
	}
	
	// ==============================
	// PHONE NUMBER VALIDATION TESTS
	// ==============================
	
	@Test
	void updateWithEmptyPhoneNumber() {

	    req.setPhoneNumber("");

	    var violations = validator.validate(req);

	    assertConstraintViolation(
	            violations,
	            "phoneNumber",
	            Pattern.class
	    );
	}
	
	@Test
	void updateWithBlankPhoneNumber() {

	    req.setPhoneNumber("   ");

	    var violations = validator.validate(req);

	    assertConstraintViolation(
	            violations,
	            "phoneNumber",
	            Pattern.class
	    );
	}
	
	@Test
	void updateWithMaximumPhoneNumberLength() {

	    req.setPhoneNumber("1".repeat(20));

	    var violations = validator.validate(req);

	    assertTrue(violations.isEmpty());
	}
	
	@Test
	void updateWithPhoneNumberExceedingMaximumLength() {

	    req.setPhoneNumber("1".repeat(21));

	    var violations = validator.validate(req);

	    assertConstraintViolation(
	            violations,
	            "phoneNumber",
	            Size.class
	    );
	}

}
