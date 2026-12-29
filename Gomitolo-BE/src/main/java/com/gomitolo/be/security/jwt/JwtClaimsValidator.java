package com.gomitolo.be.security.jwt;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

// Validates the required JWT claims and their consistency

@Component
@RequiredArgsConstructor
public class JwtClaimsValidator implements OAuth2TokenValidator<Jwt> {

	private final JwtProperties jwtProperties;

	// ==============================
	// JWT CLAIMS VALIDATION
	// ==============================

	@Override
	public OAuth2TokenValidatorResult validate(Jwt jwt) {

		// Validate the required temporal claims
		if (!hasValidTimestamps(jwt)) {

			return invalidToken("Invalid JWT timestamps");
		}

		// Validate the user identifier
		if (!hasValidSubject(jwt)) {

			return invalidToken("Invalid JWT subject");
		}

		// Validate the unique token identifier
		if (!hasValidJti(jwt)) {

			return invalidToken("Invalid JWT identifier");
		}

		// Validate the token version claim
		if (!hasValidTokenVersion(jwt)) {

			return invalidToken("Invalid JWT token version");
		}

		return OAuth2TokenValidatorResult.success();
	}

	// ==============================
	// TIMESTAMP VALIDATION
	// ==============================

	private boolean hasValidTimestamps(Jwt jwt) {

		Instant issuedAt = jwt.getIssuedAt();
		Instant expiresAt = jwt.getExpiresAt();
		Instant notBefore = jwt.getNotBefore();

		// Require issuance and expiration timestamps
		if (issuedAt == null || expiresAt == null) {

			return false;
		}

		// Expiration must occur after issuance
		if (!expiresAt.isAfter(issuedAt)) {

			return false;
		}

		// Reject tokens issued too far in the future
		Instant latestAllowedIssuance = Instant.now().plusMillis(jwtProperties.getClockSkew());

		if (issuedAt.isAfter(latestAllowedIssuance)) {

			return false;
		}

		// Validate the optional not-before timestamp
		if (notBefore != null && !notBefore.isBefore(expiresAt)) {

			return false;
		}

		// Calculate the original token lifetime
		Duration lifetime = Duration.between(issuedAt, expiresAt);

		Duration maximumLifetime = Duration.ofMillis(jwtProperties.getExpiration());

		// Reject tokens exceeding the configured lifetime
		return lifetime.compareTo(maximumLifetime) <= 0;
	}

	// ==============================
	// SUBJECT VALIDATION
	// ==============================

	private boolean hasValidSubject(Jwt jwt) {

		String subject = jwt.getSubject();

		if (subject == null || subject.isBlank()) {

			return false;
		}

		try {

			int idUser = Integer.parseInt(subject);

			// Require a positive and canonical user identifier
			return idUser > 0 && Integer.toString(idUser).equals(subject);

		} catch (NumberFormatException e) {

			return false;
		}
	}

	// ==============================
	// JWT IDENTIFIER VALIDATION
	// ==============================

	private boolean hasValidJti(Jwt jwt) {

		Object claim = jwt.getClaims().get("jti");

		if (!(claim instanceof String jti) || jti.length() != 36) {

			return false;
		}

		try {

			// Require a canonical UUID representation
			return UUID.fromString(jti).toString().equals(jti);

		} catch (IllegalArgumentException e) {

			return false;
		}
	}

	// ==============================
	// TOKEN VERSION VALIDATION
	// ==============================

	private boolean hasValidTokenVersion(Jwt jwt) {

		Object claim = jwt.getClaims().get("tokenVersion");

		// Require an integer numeric claim
		if (!(claim instanceof Integer) && !(claim instanceof Long)) {

			return false;
		}

		long version = ((Number) claim).longValue();

		// Match the supported database field range
		return version >= 0 && version <= Integer.MAX_VALUE;
	}

	// ==============================
	// INVALID TOKEN RESPONSE
	// ==============================

	private OAuth2TokenValidatorResult invalidToken(String description) {

		return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", description, null));
	}
}
