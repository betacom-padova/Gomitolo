package com.gomitolo.be.security.password;

import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;

import com.gomitolo.be.exceptions.GomitoloException;

@Service
public class PasswordPolicyService {

	private static final int MIN_PASSWORD_LENGTH = 15;
	private static final int MAX_PASSWORD_BYTES = 72;

	// ==============================
	// NEW PASSWORD VALIDATION
	// ==============================

	public void validateNewPassword(String password) {

		// Reject missing or blank passwords
		if (password == null || password.isBlank()) {
			throw new GomitoloException("pwd-ntfnd");
		}

		// Count Unicode characters
		int characterCount = password.codePointCount(0, password.length());

		// Verify the minimum password length
		if (characterCount < MIN_PASSWORD_LENGTH) {
			throw new GomitoloException("pwd-too-short");
		}

		// Verify compatibility with BCrypt
		validateBcryptLength(password);
	}

	// ==============================
	// BCRYPT LENGTH VALIDATION
	// ==============================

	public void validateBcryptLength(String password) {

		// Reject missing passwords
		if (password == null) {
			throw new GomitoloException("pwd-ntfnd");
		}

		// Calculate the password size in UTF-8 bytes
		int byteCount = password.getBytes(StandardCharsets.UTF_8).length;

		// Reject passwords exceeding the BCrypt limit
		if (byteCount > MAX_PASSWORD_BYTES) {
			throw new GomitoloException("pwd-too-long");
		}
	}
}
