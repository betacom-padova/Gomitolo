package com.gomitolo.be.models;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "revoked_tokens", indexes = { @Index(name = "idx_revoked_tokens_expires_at", columnList = "expires_at") })
@Getter
@Setter
@NoArgsConstructor
public class RevokedToken {

	// Unique identifier of the revoked JWT
	@Id
	@Column(name = "jti", nullable = false, length = 36)
	private String jti;

	// Original expiration timestamp of the JWT
	@Column(name = "expires_at", nullable = false)
	private Instant expiresAt;

	// Timestamp at which the JWT was revoked
	@Column(name = "revoked_at", nullable = false)
	private Instant revokedAt;
}
