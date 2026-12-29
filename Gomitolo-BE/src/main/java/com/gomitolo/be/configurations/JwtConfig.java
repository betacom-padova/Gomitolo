package com.gomitolo.be.configurations;

import java.time.Duration;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.gomitolo.be.security.jwt.JwtAudienceValidator;
import com.gomitolo.be.security.jwt.JwtClaimsValidator;
import com.gomitolo.be.security.jwt.JwtProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class JwtConfig {

	private final JwtProperties jwtProperties;
	private final JwtAudienceValidator jwtAudienceValidator;
	private final JwtClaimsValidator jwtClaimsValidator;

	// ==============================
	// JWT SECRET KEY -> decode and verify the secret key
	// ==============================

	@Bean
	SecretKey jwtSecretKey() {

		// Retrieve the Base64-encoded secret from application properties
		String secret = jwtProperties.getSecret();

		// Prevent application startup if the secret is missing
		if (secret == null || secret.isBlank()) {
			throw new IllegalStateException("JWT secret is missing");
		}

		byte[] keyBytes;

		try {

			// Decode the Base64 secret into its original bytes
			keyBytes = Base64.getDecoder().decode(secret);

		} catch (IllegalArgumentException e) {

			throw new IllegalStateException("JWT secret must be a valid Base64 string", e);
		}

		// HS256 requires a secret key of at least 256 bits
		if (keyBytes.length < 32) {
			throw new IllegalStateException("JWT secret must be at least 256 bits long");
		}

		// Create the cryptographic key used for JWT signing
		return new SecretKeySpec(keyBytes, "HmacSHA256");
	}

	// ==============================
	// JWT ENCODER -> signs and generates the JWT tokens
	// ==============================

	@Bean
	JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {

		// Configure the encoder with the symmetric signing key
		return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
	}

	// ==============================
	// JWT DECODER
	// ==============================

	@Bean
	JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {

		// Configure the decoder to accept HS256 signed tokens
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey).macAlgorithm(MacAlgorithm.HS256)
				.build();

		// Configure the allowed timestamp tolerance
		JwtTimestampValidator timestampValidator = new JwtTimestampValidator(
				Duration.ofMillis(jwtProperties.getClockSkew()));

		// Validate the expected token issuer
		JwtIssuerValidator issuerValidator = new JwtIssuerValidator(jwtProperties.getIssuer());

		// Combine all JWT validation rules
		OAuth2TokenValidator<Jwt> validator = new DelegatingOAuth2TokenValidator<>(timestampValidator, issuerValidator,
				jwtAudienceValidator, jwtClaimsValidator);

		// Apply the validators to the decoder
		decoder.setJwtValidator(validator);

		return decoder;
	}

}