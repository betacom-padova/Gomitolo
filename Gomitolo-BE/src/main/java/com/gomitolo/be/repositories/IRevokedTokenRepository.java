package com.gomitolo.be.repositories;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gomitolo.be.models.RevokedToken;

public interface IRevokedTokenRepository extends JpaRepository<RevokedToken, String> {

	// Store a revoked token without creating duplicate records
	@Modifying
	@Query(value = """
			INSERT INTO revoked_tokens (jti, expires_at, revoked_at)
			VALUES (:jti, :expiresAt, :revokedAt)
			ON CONFLICT (jti) DO NOTHING
			""", nativeQuery = true)
	void insertIfAbsent(@Param("jti") String jti, @Param("expiresAt") Instant expiresAt,
			@Param("revokedAt") Instant revokedAt);

	// Delete tokens that are no longer eligible for authentication
	@Modifying
	@Query("""
			DELETE FROM RevokedToken rt
			WHERE rt.expiresAt < :cutoff
			""")
	int deleteExpiredTokens(@Param("cutoff") Instant cutoff);
}
