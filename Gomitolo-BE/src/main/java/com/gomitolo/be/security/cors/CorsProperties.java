package com.gomitolo.be.security.cors;

import java.net.URI;
import java.util.List;
import java.util.Set;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;

// Centralizes and validates the application's CORS configuration

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "security.cors")
public class CorsProperties {

	// ==============================
	// CONFIGURATION LIMITS
	// ==============================

	private static final long MAX_ALLOWED_AGE = 86400;

	private static final Set<String> SUPPORTED_METHODS = Set.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS",
			"HEAD");

	// ==============================
	// CORS PROPERTIES
	// ==============================

	private List<String> allowedOrigins = List.of();

	private List<String> allowedMethods = List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");

	private List<String> allowedHeaders = List.of("Authorization", "Content-Type", "Accept");

	private List<String> exposedHeaders = List.of("Retry-After", "WWW-Authenticate");

	private boolean allowCredentials = false;

	private long maxAge = 3600;

	// ==============================
	// STARTUP VALIDATION
	// ==============================

	@PostConstruct
	public void validateConfiguration() {

		// Require explicitly configured origins
		if (allowedOrigins == null || allowedOrigins.isEmpty()) {

			throw new IllegalStateException("CORS allowed origins must be configured");
		}

		// Validate every configured origin
		for (String origin : allowedOrigins) {

			if (!isValidOrigin(origin)) {

				throw new IllegalStateException("CORS origins must be valid HTTP or HTTPS origins");
			}
		}

		// Validate allowed HTTP methods
		if (allowedMethods == null || allowedMethods.isEmpty()
				|| allowedMethods.stream().anyMatch(method -> method == null || !SUPPORTED_METHODS.contains(method))) {

			throw new IllegalStateException("CORS allowed methods contain unsupported values");
		}

		// Validate allowed request headers
		validateHeaders(allowedHeaders, "allowed headers");

		// Validate exposed response headers
		validateHeaders(exposedHeaders, "exposed headers");

		// Require the Bearer authentication header
		if (allowedHeaders.stream().noneMatch("Authorization"::equalsIgnoreCase)) {

			throw new IllegalStateException("CORS must allow the Authorization header");
		}

		// Prevent credential-based CORS in the current architecture
		if (allowCredentials) {

			throw new IllegalStateException(
					"CORS credentials must be disabled for the current authentication architecture");
		}

		// Validate preflight cache duration
		if (maxAge < 0 || maxAge > MAX_ALLOWED_AGE) {

			throw new IllegalStateException("CORS max age must be between 0 and 86400 seconds");
		}
	}

	// ==============================
	// ORIGIN VALIDATION
	// ==============================

	private boolean isValidOrigin(String origin) {

		if (origin == null || origin.isBlank() || origin.contains("*")) {

			return false;
		}

		try {

			URI uri = URI.create(origin);

			boolean validScheme = "http".equals(uri.getScheme()) || "https".equals(uri.getScheme());

			int port = uri.getPort();

			return validScheme && uri.getHost() != null && uri.getRawUserInfo() == null && uri.getRawQuery() == null
					&& uri.getRawFragment() == null && (uri.getRawPath() == null || uri.getRawPath().isEmpty())
					&& (port == -1 || (port > 0 && port <= 65535));

		} catch (IllegalArgumentException e) {

			return false;
		}
	}

	// ==============================
	// HEADER VALIDATION
	// ==============================

	private void validateHeaders(List<String> headers, String propertyName) {

		if (headers == null || headers.isEmpty()) {

			throw new IllegalStateException("CORS " + propertyName + " must be configured");
		}

		for (String header : headers) {

			if (header == null || header.isBlank() || header.contains("*")
					|| !header.matches("[!#$%&'+.^_`|~0-9a-zA-Z-]+")) {

				throw new IllegalStateException("CORS " + propertyName + " contain invalid header names");
			}
		}
	}
}
