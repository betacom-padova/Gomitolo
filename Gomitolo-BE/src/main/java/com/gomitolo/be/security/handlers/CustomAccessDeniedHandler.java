package com.gomitolo.be.security.handlers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// manages requests from authenticated users who do not possess the 
// necessary requirements

@Component
public class CustomAccessDeniedHandler
        implements AccessDeniedHandler {

    // ==============================
    // HANDLE AUTHORIZATION ERRORS
    // ==============================

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException)
            throws IOException, ServletException {

        // Return HTTP 403 Forbidden
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);

        // Configure the response content type and encoding
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        // Return a generic authorization error
        response.getWriter().write(
                "{\"msg\":\"Non disponi dei permessi necessari per accedere a questa risorsa.\"}"
        );
    }
}