package com.gomitolo.be.security.handlers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// manage authentication errors

@Component
public class CustomAuthenticationEntryPoint
        implements AuthenticationEntryPoint {

    // ==============================
    // HANDLE AUTHENTICATION ERRORS
    // ==============================

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException)
            throws IOException, ServletException {

        // Return HTTP 401 Unauthorized
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        // Configure the response content type and encoding
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        // Indicate the required authentication scheme
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");

        // Return a generic authentication error
        response.getWriter().write(
                "{\"msg\":\"Autenticazione richiesta o token non valido.\"}"
        );
    }
}