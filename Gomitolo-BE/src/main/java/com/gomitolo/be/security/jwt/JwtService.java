package com.gomitolo.be.security.jwt;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.gomitolo.be.models.User;

import lombok.RequiredArgsConstructor;

// Class that generates the JWT tokens

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    // ==============================
    // GENERATE ACCESS TOKEN
    // ============================== 

    public String generateAccessToken(User user) {

        // Retrieve the current timestamp
        Instant now = Instant.now();

        // Calculate the token expiration timestamp
        Instant expiration = now.plusMillis(
                jwtProperties.getExpiration());

        // Build the JWT payload with standard and custom claims
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.getIssuer())
                .subject(user.getIdUser().toString())
                .audience(List.of(jwtProperties.getAudience()))
                .issuedAt(now)
                .expiresAt(expiration)
                .id(UUID.randomUUID().toString())
                .claim("role", user.getRole().name())
                .claim("tokenVersion", user.getTokenVersion())
                .build();

        // Configure the JWT signing algorithm
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        // Sign the JWT and return its encoded representation
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims))
                .getTokenValue();
    }

    // ==============================
    // ACCESS TOKEN VALIDITY
    // ==============================

    public long getAccessTokenExpirationInSeconds() {

        // Convert the configured validity from milliseconds to seconds
        return jwtProperties.getExpiration() / 1000;
    }
}