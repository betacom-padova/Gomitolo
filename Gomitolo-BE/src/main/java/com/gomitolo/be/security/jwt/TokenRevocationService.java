package com.gomitolo.be.security.jwt;

import java.time.Instant;
import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.repositories.IRevokedTokenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TokenRevocationService {

    private final IRevokedTokenRepository revokedTokenR;

    // ==============================
    // REVOKE ACCESS TOKEN
    // ==============================

    @Transactional
    public void revokeToken(Jwt jwt) {

        // Retrieve the token identifier
        String jti = jwt.getId();

        // Retrieve the original expiration timestamp
        Instant expiresAt = jwt.getExpiresAt();

        // Reject tokens without the required claims
        if (!isValidJti(jti) || expiresAt == null) {

            throw new IllegalArgumentException(
                    "Invalid JWT revocation claims"
            );
        }

        // Store the token identifier in the revocation list
        revokedTokenR.insertIfAbsent(
                jti,
                expiresAt,
                Instant.now()
        );
    }

    // ==============================
    // CHECK TOKEN REVOCATION
    // ==============================

    @Transactional(readOnly = true)
    public boolean isRevoked(String jti) {

        // Check whether the token exists in the revocation list
        return revokedTokenR.existsById(jti);
    }

    // ==============================
    // VALIDATE TOKEN IDENTIFIER
    // ==============================

    public boolean isValidJti(String jti) {

        // Reject missing or incorrectly sized identifiers
        if (jti == null || jti.length() != 36) {
            return false;
        }

        try {

            // Verify that the identifier is a canonical UUID
            return UUID.fromString(jti)
                    .toString()
                    .equals(jti);

        } catch (IllegalArgumentException e) {

            return false;
        }
    }
}
