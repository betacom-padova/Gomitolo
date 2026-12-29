package com.gomitolo.be.security.jwt;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

// Validates the intended recipient of the JWT

@Component
@RequiredArgsConstructor
public class JwtAudienceValidator implements OAuth2TokenValidator<Jwt> {

	private final JwtProperties jwtProperties;

	@Override
	public OAuth2TokenValidatorResult validate(Jwt jwt) {

		// Verify that the token is intended for this API
		if (jwt.getAudience() != null && jwt.getAudience().contains(jwtProperties.getAudience())) {

			return OAuth2TokenValidatorResult.success();
		}

		return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Invalid JWT audience", null));
	}
}
