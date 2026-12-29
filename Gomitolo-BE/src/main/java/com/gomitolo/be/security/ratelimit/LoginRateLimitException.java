package com.gomitolo.be.security.ratelimit;

import lombok.Getter;

@Getter
public class LoginRateLimitException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final long retryAfterSeconds;

    public LoginRateLimitException(long retryAfterSeconds) {

        super("login-rate-limit");

        this.retryAfterSeconds = retryAfterSeconds;
    }
}
