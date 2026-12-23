package com.gomitolo.be.security.jwt;

import java.util.List;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.IUserRepository;

import lombok.RequiredArgsConstructor;

// after token validation gets user from DB by subject and assigns role based on current role

@Component
@RequiredArgsConstructor
public class DatabaseJwtAuthenticationConverter
		//Converter is a Spring interface that allows to convert object types
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final IUserRepository usrR;

    // ==============================
    // JWT AUTHENTICATION CONVERSION
    // ==============================

    // AbstractAuthenticationToken is a Spring Security abstract class that represent 
    // different types of authentication
    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {

        Integer idUser;

        try {

            // Extract the user ID from the JWT subject claim
            idUser = Integer.valueOf(jwt.getSubject());

        } catch (NumberFormatException e) {

            // Reject tokens containing a missing or invalid user ID
            throw invalidToken();
        }

        // Retrieve the current user from the database
        User user = usrR.findById(idUser)
                .orElseThrow(this::invalidToken);

        // Retrieve the current role directly from the database
        String role = "ROLE_" + user.getRole().name();

        // Convert the user role into a Spring Security authority
        List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority(role));

        // Create the authenticated Spring Security identity
        return new JwtAuthenticationToken(
                jwt,
                authorities,
                user.getIdUser().toString());
    }

    // ==============================
    // INVALID TOKEN HANDLING
    // ==============================

    private OAuth2AuthenticationException invalidToken() {

        // Return a generic authentication error
        return new OAuth2AuthenticationException(
                new OAuth2Error(
                        "invalid_token",
                        "Invalid authentication token",
                        null));
    }
}