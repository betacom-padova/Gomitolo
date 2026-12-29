package com.gomitolo.be.configurations;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.header.writers.ContentSecurityPolicyHeaderWriter;
import org.springframework.security.web.header.writers.DelegatingRequestMatcherHeaderWriter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.header.writers.StaticHeadersWriter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import com.gomitolo.be.security.headers.SecurityHeadersProperties;

import lombok.RequiredArgsConstructor;

// Configures HTTP security headers and resource-specific security policies

@Configuration
@RequiredArgsConstructor
public class SecurityHeadersConfig {

    private final SecurityHeadersProperties headersProperties;

    // ==============================
    // SECURITY HEADERS CONFIGURATION
    // ==============================

    public void configure(HeadersConfigurer<HttpSecurity> headers) {

        headers

                // Prevent MIME type sniffing
                .contentTypeOptions(options -> {})

                // Prevent clickjacking
                .frameOptions(frame -> frame.deny())

                // Preserve default cache protection
                .cacheControl(cache -> {})

                // Configure HTTP Strict Transport Security
                .httpStrictTransportSecurity(hsts -> hsts
                        .maxAgeInSeconds(headersProperties.getHstsMaxAge())
                        .includeSubDomains(
                                headersProperties.isHstsIncludeSubdomains())
                        .preload(headersProperties.isHstsPreload()))

                // Prevent referrer information disclosure
                .referrerPolicy(referrer -> referrer
                        .policy(ReferrerPolicy.NO_REFERRER))

                // Restrict unnecessary browser features
                .addHeaderWriter(new StaticHeadersWriter(
                        "Permissions-Policy",
                        headersProperties.getPermissionsPolicy()));

        // Configure resource-specific content security policies
        configureContentSecurityPolicies(headers);
    }

    // ==============================
    // CONTENT SECURITY POLICIES
    // ==============================

    private void configureContentSecurityPolicies(
            HeadersConfigurer<HttpSecurity> headers) {

        PathPatternRequestMatcher.Builder matcher =
                PathPatternRequestMatcher.withDefaults();

        // Apply restrictive CSP to REST API responses
        headers.addHeaderWriter(
                new DelegatingRequestMatcherHeaderWriter(
                        matcher.matcher("/rest/**"),
                        new ContentSecurityPolicyHeaderWriter(
                                headersProperties
                                        .getApiContentSecurityPolicy())));

        // Apply Swagger-specific CSP
        headers.addHeaderWriter(
                new DelegatingRequestMatcherHeaderWriter(
                        matcher.matcher("/swagger-ui/**"),
                        new ContentSecurityPolicyHeaderWriter(
                                headersProperties
                                        .getSwaggerContentSecurityPolicy())));

        // Apply restrictive CSP to uploaded images
        headers.addHeaderWriter(
                new DelegatingRequestMatcherHeaderWriter(
                        matcher.matcher("/images/**"),
                        new ContentSecurityPolicyHeaderWriter(
                                headersProperties
                                        .getImageContentSecurityPolicy())));
    }
}
