package com.gomitolo.be.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.gomitolo.be.security.cors.CorsProperties;

import lombok.RequiredArgsConstructor;

// Configures cross-origin access to the REST API

@Configuration
@RequiredArgsConstructor
public class CorsConfig {

	private final CorsProperties corsProperties;

	// ==============================
	// CORS CONFIGURATION SOURCE
	// ==============================

	@Bean
	UrlBasedCorsConfigurationSource corsConfigurationSource() {

		CorsConfiguration configuration = new CorsConfiguration();

		// Configure explicitly authorized origins
		configuration.setAllowedOrigins(corsProperties.getAllowedOrigins());

		// Configure allowed HTTP methods
		configuration.setAllowedMethods(corsProperties.getAllowedMethods());

		// Configure allowed request headers
		configuration.setAllowedHeaders(corsProperties.getAllowedHeaders());

		// Configure exposed response headers
		configuration.setExposedHeaders(corsProperties.getExposedHeaders());

		// Configure credential-based requests
		configuration.setAllowCredentials(corsProperties.isAllowCredentials());

		// Configure preflight cache duration
		configuration.setMaxAge(corsProperties.getMaxAge());

		// Register CORS configuration for REST endpoints
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

		source.registerCorsConfiguration("/rest/**", configuration);

		return source;
	}
}
