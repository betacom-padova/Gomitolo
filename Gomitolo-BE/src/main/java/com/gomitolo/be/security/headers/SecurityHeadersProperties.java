package com.gomitolo.be.security.headers;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;

// Centralizes and validates HTTP security header configuration

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "security.headers")
public class SecurityHeadersProperties {

    // ==============================
    // CONFIGURATION LIMITS
    // ==============================

    private static final long MAX_HSTS_AGE = 63072000;

    // ==============================
    // HSTS CONFIGURATION
    // ==============================

    private long hstsMaxAge = 31536000;

    private boolean hstsIncludeSubdomains = false;

    private boolean hstsPreload = false;

    // ==============================
    // REFERRER POLICY
    // ==============================

    private String referrerPolicy = "no-referrer";

    // ==============================
    // PERMISSIONS POLICY
    // ==============================

    private String permissionsPolicy =
            "camera=(), microphone=(), geolocation=(), payment=(), usb=()";

    // ==============================
    // CONTENT SECURITY POLICY
    // ==============================

    private String apiContentSecurityPolicy =
            "default-src 'none'; "
            + "frame-ancestors 'none'; "
            + "base-uri 'none'; "
            + "form-action 'none'";

    private String swaggerContentSecurityPolicy =
            "default-src 'self'; "
            + "script-src 'self'; "
            + "style-src 'self' 'unsafe-inline'; "
            + "img-src 'self' data:; "
            + "font-src 'self' data:; "
            + "connect-src 'self'; "
            + "object-src 'none'; "
            + "frame-ancestors 'none'; "
            + "base-uri 'self'; "
            + "form-action 'none'";

    private String imageContentSecurityPolicy =
            "default-src 'none'; "
            + "frame-ancestors 'none'; "
            + "base-uri 'none'; "
            + "form-action 'none'; "
            + "sandbox";

    // ==============================
    // STARTUP VALIDATION
    // ==============================

    @PostConstruct
    public void validateConfiguration() {

        // Validate HSTS duration
        if (hstsMaxAge < 0 || hstsMaxAge > MAX_HSTS_AGE) {

            throw new IllegalStateException(
                    "HSTS max age must be between 0 and 63072000 seconds");
        }

        // Validate HSTS preload requirements
        if (hstsPreload
                && (!hstsIncludeSubdomains || hstsMaxAge < 31536000)) {

            throw new IllegalStateException(
                    "HSTS preload requires includeSubDomains "
                    + "and a max age of at least one year");
        }

        // Validate referrer policy
        validateHeaderValue(referrerPolicy, "Referrer-Policy");

        // Require the restrictive referrer policy
        if (!"no-referrer".equals(referrerPolicy)) {

            throw new IllegalStateException(
                    "Referrer-Policy must be no-referrer");
        }

        // Validate permissions policy
        validateHeaderValue(permissionsPolicy, "Permissions-Policy");

        // Validate content security policies
        validateHeaderValue(
                apiContentSecurityPolicy,
                "API Content-Security-Policy");

        validateHeaderValue(
                swaggerContentSecurityPolicy,
                "Swagger Content-Security-Policy");

        validateHeaderValue(
                imageContentSecurityPolicy,
                "Image Content-Security-Policy");
    }

    // ==============================
    // HEADER VALUE VALIDATION
    // ==============================

    private void validateHeaderValue(String value, String headerName) {

        if (value == null || value.isBlank()) {

            throw new IllegalStateException(
                    headerName + " must be configured");
        }

        // Prevent control characters in HTTP header values
        if (value.chars().anyMatch(
                character -> character < 32 || character == 127)) {

            throw new IllegalStateException(
                    headerName + " contains invalid characters");
        }
    }
}
