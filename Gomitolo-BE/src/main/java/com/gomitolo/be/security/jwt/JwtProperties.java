package com.gomitolo.be.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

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
}