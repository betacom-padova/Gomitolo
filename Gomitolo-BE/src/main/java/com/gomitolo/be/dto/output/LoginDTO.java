package com.gomitolo.be.dto.output;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LoginDTO {

    // Authenticated user information
    private Integer idUser;
    private String username;
    private String role;

    // Login result message
    private String msg;

    // Signed JWT used to access protected resources
    private String accessToken;

    // Authentication scheme used in HTTP requests
    private String tokenType;

    // Access token validity in seconds
    private long expiresIn;
}