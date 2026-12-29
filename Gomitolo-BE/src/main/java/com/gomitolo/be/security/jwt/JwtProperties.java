package com.gomitolo.be.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;

// Reads and groups all the JWT properties found in application.properties

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "security.jwt")
public class JwtProperties {

	// Base64-encoded secret key used for JWT signing
	private String secret;

	// Access token validity in milliseconds
	private long expiration;

	// Identifies the application that issues the token
	private String issuer;

	// Identifies the intended recipient of the token
	private String audience;

	// Allowed clock difference during JWT validation
	private long clockSkew = 30000;

	// Interval between revoked token cleanup executions
	private long cleanupInterval = 900000;

	// Retention period after the original token expiration
	private long revocationRetention = 120000;

	// JWT configuration limits in milliseconds
	private static final long MIN_EXPIRATION = 1000;
	private static final long MAX_EXPIRATION = 3600000;
	private static final long MAX_CLOCK_SKEW = 60000;
	private static final long REVOCATION_SAFETY_MARGIN = 60000;

	// ==============================
	// JWT CONFIGURATION VALIDATION
	// ==============================

	@PostConstruct
	public void validateConfiguration() {

		// Require a configured signing secret
		if (secret == null || secret.isBlank()) {

			throw new IllegalStateException("JWT secret must be configured");
		}

		// Validate the access token lifetime
		if (expiration < MIN_EXPIRATION || expiration > MAX_EXPIRATION || expiration % 1000 != 0) {

			throw new IllegalStateException(
					"JWT expiration must be between 1000 and " + "3600000 milliseconds and use whole seconds");
		}

		// Require a valid issuer
		if (issuer == null || issuer.isBlank()) {

			throw new IllegalStateException("JWT issuer must be configured");
		}

		// Require a valid audience
		if (audience == null || audience.isBlank()) {

			throw new IllegalStateException("JWT audience must be configured");
		}

		// Validate the allowed clock skew
		if (clockSkew < 0 || clockSkew > MAX_CLOCK_SKEW) {

			throw new IllegalStateException("JWT clock skew must be between " + "0 and 60000 milliseconds");
		}

		// Validate the revoked token cleanup interval
		if (cleanupInterval <= 0) {

			throw new IllegalStateException("JWT cleanup interval must be greater than zero");
		}

		// Ensure revoked tokens remain stored beyond their validity
		if (revocationRetention < clockSkew + REVOCATION_SAFETY_MARGIN) {

			throw new IllegalStateException(
					"JWT revocation retention must cover " + "the clock skew and safety margin");
		}
	}

}