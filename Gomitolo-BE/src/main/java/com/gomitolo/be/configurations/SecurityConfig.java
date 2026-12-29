package com.gomitolo.be.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.http.HttpMethod;

import com.gomitolo.be.security.handlers.CustomAccessDeniedHandler;
import com.gomitolo.be.security.handlers.CustomAuthenticationEntryPoint;
import com.gomitolo.be.security.jwt.DatabaseJwtAuthenticationConverter;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final DatabaseJwtAuthenticationConverter jwtAuthenticationConverter;
   
    // ==============================
    // PASSWORD ENCODER
    // ==============================

    @Bean
    PasswordEncoder getPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ==============================
    // SECURITY FILTER CHAIN
    // ==============================

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http

            // Disable CSRF for Bearer token authentication
            .csrf(csrf -> csrf.disable())

            // Enable CORS configuration
            .cors(cors -> {})

            // Disable HTTP session creation for security
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Disable request caching
            .requestCache(cache -> cache.disable())

            // Configure security exception handlers
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )

            .authorizeHttpRequests(auth -> auth

            	    // Allow public registration and login
            	    .requestMatchers(
            	        HttpMethod.POST,
            	        "/rest/user/create",
            	        "/rest/user/login"
            	    ).permitAll()

            	    // Allow authenticated users to retrieve their profile
            	    .requestMatchers(
            	        HttpMethod.GET,
            	        "/rest/user/me"
            	    ).authenticated()

            	    // Allow authenticated users to manage their profile
            	    .requestMatchers(
            	        HttpMethod.PATCH,
            	        "/rest/user/me/update",
            	        "/rest/user/me/changePassword"
            	    ).authenticated()

            	    // Allow authenticated users to delete their own account
            	    .requestMatchers(
            	        HttpMethod.POST,
            	        "/rest/user/me/deleteAccount"
            	    ).authenticated()

            	    // Restrict user consultation to administrators
            	    .requestMatchers(
            	        HttpMethod.GET,
            	        "/rest/user/list",
            	        "/rest/user/getByUsername/{username}",
            	        "/rest/user/searchByUsername/{username}"
            	    ).hasRole("ADMIN")

            	    // Restrict role updates to administrators
            	    .requestMatchers(
            	        HttpMethod.PATCH,
            	        "/rest/user/updateRole"
            	    ).hasRole("ADMIN")

            	    // Restrict administrative user deletion
            	    .requestMatchers(
            	        HttpMethod.DELETE,
            	        "/rest/user/delete/{idUser}"
            	    ).hasRole("ADMIN")

            	    // Deny all other user endpoints
            	    .requestMatchers("/rest/user/**").denyAll()

            	    // Temporarily allow endpoints belonging to other controllers
            	    .anyRequest().permitAll()
            	)
            
            // Enable JWT authentication
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(jwtAuthenticationConverter)
                )
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )

            // Disable default authentication mechanisms
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }

    // ==============================
    // CORS CONFIGURATION
    // ==============================

    @Bean
    WebMvcConfigurer corsConfigure() {

        return new WebMvcConfigurer() {

            @Override
            public void addCorsMappings(CorsRegistry registry) {

                registry.addMapping("/**")
                    .allowedOrigins("http://localhost:4200")
                    .allowedMethods(
                        "GET",
                        "POST",
                        "PATCH",
                        "DELETE",
                        "PUT"
                    )
                    .allowedHeaders("*")
                    .allowCredentials(true);
            }
        };
    }
}