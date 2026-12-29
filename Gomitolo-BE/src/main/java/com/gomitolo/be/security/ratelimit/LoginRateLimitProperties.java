package com.gomitolo.be.security.ratelimit;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "security.login")
public class LoginRateLimitProperties {

    private int maxAccountAttempts = 5;

    private int maxIpAttempts = 20;

    private long observationWindow = 900000;

    private long blockDuration = 300000;

    private long cleanupInterval = 60000;

    private int maxTrackedKeys = 100000;
}
