package com.gomitolo.be.security.ratelimit;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginAttempt {

    private int failedAttempts;

    private Instant firstAttemptAt;

    private Instant blockedUntil;
}
