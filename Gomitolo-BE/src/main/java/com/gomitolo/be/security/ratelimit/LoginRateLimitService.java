package com.gomitolo.be.security.ratelimit;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoginRateLimitService {

	private final LoginRateLimitProperties properties;

	private final Map<String, LoginAttempt> accountAttempts = new ConcurrentHashMap<>();

	private final Map<String, LoginAttempt> ipAttempts = new ConcurrentHashMap<>();

	// ==============================
	// CONFIGURATION VALIDATION
	// ==============================

	@PostConstruct
	public void validateConfiguration() {

		if (properties.getMaxAccountAttempts() <= 0 || properties.getMaxIpAttempts() <= 0
				|| properties.getObservationWindow() <= 0 || properties.getBlockDuration() <= 0
				|| properties.getCleanupInterval() <= 0 || properties.getMaxTrackedKeys() <= 0) {

			throw new IllegalStateException("Invalid login rate limit configuration");
		}
	}

	// ==============================
	// CHECK LOGIN AVAILABILITY
	// ==============================

	public synchronized void checkAllowed(String username, String ipAddress) {

		Instant now = Instant.now();

		long accountRetry = getRemainingBlock(accountAttempts, buildAccountKey(username, ipAddress), now);

		long ipRetry = getRemainingBlock(ipAttempts, ipAddress, now);

		long retryAfter = Math.max(accountRetry, ipRetry);

		if (retryAfter > 0) {

			throw new LoginRateLimitException(retryAfter);
		}
	}

	// ==============================
	// REGISTER FAILED LOGIN
	// ==============================

	public synchronized void registerFailure(String username, String ipAddress) {

		Instant now = Instant.now();

		registerAttempt(accountAttempts, buildAccountKey(username, ipAddress), properties.getMaxAccountAttempts(), now);

		registerAttempt(ipAttempts, ipAddress, properties.getMaxIpAttempts(), now);
	}

	// ==============================
	// REGISTER SUCCESSFUL LOGIN
	// ==============================

	public synchronized void registerSuccess(String username, String ipAddress) {

		// Reset only the account-specific counter
		accountAttempts.remove(buildAccountKey(username, ipAddress));
	}

	// ==============================
	// REGISTER ATTEMPT
	// ==============================

	private void registerAttempt(Map<String, LoginAttempt> attempts, String key, int maxAttempts, Instant now) {

		LoginAttempt attempt = attempts.get(key);

		// Limit memory consumption
		if (attempt == null && attempts.size() >= properties.getMaxTrackedKeys()) {

			cleanupExpiredAttempts(attempts, now);

			if (attempts.size() >= properties.getMaxTrackedKeys()) {

				throw new LoginRateLimitException(60);
			}
		}

		// Start a new observation window if necessary
		if (attempt == null || isExpired(attempt, now)) {

			attempt = new LoginAttempt();

			attempt.setFailedAttempts(0);
			attempt.setFirstAttemptAt(now);

			attempts.put(key, attempt);
		}

		// Do not extend an existing temporary block
		if (attempt.getBlockedUntil() != null && now.isBefore(attempt.getBlockedUntil())) {

			return;
		}

		// Increment the failed attempt counter
		attempt.setFailedAttempts(attempt.getFailedAttempts() + 1);

		// Temporarily block further login attempts
		if (attempt.getFailedAttempts() >= maxAttempts) {

			attempt.setBlockedUntil(now.plusMillis(properties.getBlockDuration()));
		}
	}

	// ==============================
	// REMAINING BLOCK DURATION
	// ==============================

	private long getRemainingBlock(Map<String, LoginAttempt> attempts, String key, Instant now) {

		LoginAttempt attempt = attempts.get(key);

		if (attempt == null) {
			return 0;
		}

		if (isExpired(attempt, now)) {

			attempts.remove(key);

			return 0;
		}

		if (attempt.getBlockedUntil() == null) {
			return 0;
		}

		long remainingMillis = Duration.between(now, attempt.getBlockedUntil()).toMillis();

		return Math.max(1, (remainingMillis + 999) / 1000);
	}

	// ==============================
	// EXPIRATION VALIDATION
	// ==============================

	private boolean isExpired(LoginAttempt attempt, Instant now) {

		// Block expiration takes priority
		if (attempt.getBlockedUntil() != null) {

			return !now.isBefore(attempt.getBlockedUntil());
		}

		// Check the observation window
		return !now.isBefore(attempt.getFirstAttemptAt().plusMillis(properties.getObservationWindow()));
	}

	// ==============================
	// ACCOUNT KEY
	// ==============================

	private String buildAccountKey(String username, String ipAddress) {

		String normalizedUsername = username == null ? "" : username.toLowerCase(Locale.ROOT);

		return ipAddress + "|" + normalizedUsername;
	}

	// ==============================
	// AUTOMATIC CLEANUP
	// ==============================

	@Scheduled(fixedDelayString = "${security.login.cleanup-interval:60000}")
	public synchronized void cleanup() {

		Instant now = Instant.now();

		cleanupExpiredAttempts(accountAttempts, now);
		cleanupExpiredAttempts(ipAttempts, now);
	}

	private void cleanupExpiredAttempts(Map<String, LoginAttempt> attempts, Instant now) {

		attempts.entrySet().removeIf(entry -> isExpired(entry.getValue(), now));
	}
}
