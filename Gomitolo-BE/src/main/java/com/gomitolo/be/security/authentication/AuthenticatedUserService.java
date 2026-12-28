package com.gomitolo.be.security.authentication;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedUserService {

    // ==============================
    // GET CURRENT AUTHENTICATION
    // ==============================

    private JwtAuthenticationToken getAuthentication() {

        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)
                || !jwtAuthentication.isAuthenticated()) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication required"
            );
        }

        return jwtAuthentication;
    }

    // ==============================
    // GET CURRENT USER ID
    // ==============================

    public Integer getCurrentUserId() {

        return Integer.valueOf(
                getAuthentication().getToken().getSubject()
        );
    }

    // ==============================
    // CHECK CURRENT USER ROLE
    // ==============================

    public boolean isAdmin() {

        return getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
    }

    public boolean isCustomer() {

        return getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CUSTOMER")
                );
    }
}