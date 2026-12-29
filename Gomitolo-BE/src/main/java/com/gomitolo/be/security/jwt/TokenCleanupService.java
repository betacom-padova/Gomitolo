package com.gomitolo.be.security.jwt;

import java.time.Instant;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.repositories.IRevokedTokenRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenCleanupService {

	private final IRevokedTokenRepository revokedTokenR;
	private final JwtProperties jwtProperties;

	// ==============================
	// EXPIRED TOKEN CLEANUP
	// ==============================

	@Scheduled(fixedDelayString = "${security.jwt.cleanup-interval:900000}")
	@Transactional
	public void cleanupExpiredTokens() {

		// Retrieve the retention period validated at application startup
		long retention = jwtProperties.getRevocationRetention();

		// Calculate the safe expiration threshold
		Instant cutoff = Instant.now().minusMillis(retention);

		// Delete revoked tokens that can no longer be accepted
		int deletedTokens = revokedTokenR.deleteExpiredTokens(cutoff);

		// Log the cleanup result without exposing token identifiers
		if (deletedTokens > 0) {

			log.info("JWT cleanup completed: {} expired tokens removed", deletedTokens);

		} else {

			log.debug("JWT cleanup completed: no expired tokens found");
		}
	}

}
