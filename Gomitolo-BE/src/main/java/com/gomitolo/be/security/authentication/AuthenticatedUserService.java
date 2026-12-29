package com.gomitolo.be.security.authentication;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedUserService {
 
	// ==============================
	// GET CURRENT AUTHENTICATION
	// ==============================

	private JwtAuthenticationToken getAuthentication() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)
				|| !jwtAuthentication.isAuthenticated()) {

			throw new AuthenticationCredentialsNotFoundException("Authentication required");
		}

		return jwtAuthentication;
	}

	// ==============================
	// GET CURRENT USER ID
	// ==============================

	public Integer getCurrentUserId() {

		return Integer.valueOf(getAuthentication().getToken().getSubject());
	}

	// ==============================
	// CHECK CURRENT USER ROLE
	// ==============================

	public boolean isAdmin() {

		return getAuthentication().getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
	}

	public boolean isCustomer() {

		return getAuthentication().getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_CUSTOMER"));
	}

	// ==============================
	// AUTHORIZATION REQUIREMENTS
	// ==============================

	/**
	 * Requires a valid authenticated user.
	 */
	public void requireAuthenticated() {

		getAuthentication();
	}

	/**
	 * Requires administrator privileges.
	 */
	public void requireAdmin() {

		if (!isAdmin()) {

			throw new AccessDeniedException("Administrator privileges required");
		}
	}

	/**
	 * Requires customer privileges.
	 */
	public void requireCustomer() {

		if (!isCustomer()) {

			throw new AccessDeniedException("Customer privileges required");
		}
	}
	
	// ==============================
	// RESOURCE OWNERSHIP CHECKS
	// ==============================

	/**
	 * Checks whether the authenticated user owns the resource.
	 *
	 * @param ownerId the ID of the resource owner
	 * @return true if the authenticated user owns the resource
	 */
	public boolean isOwner(Integer ownerId) {

	    Integer currentUserId = getCurrentUserId();

	    return ownerId != null
	            && ownerId.equals(currentUserId);
	}

	/**
	 * Requires ownership of the resource.
	 *
	 * @param ownerId the ID of the resource owner
	 */
	public void requireOwner(Integer ownerId) {

	    if (!isOwner(ownerId)) {

	        throw new AccessDeniedException(
	                "Resource ownership required"
	        );
	    }
	}

	/**
	 * Requires resource ownership or administrator privileges.
	 *
	 * @param ownerId the ID of the resource owner
	 */
	public void requireOwnerOrAdmin(Integer ownerId) {

	    if (!isOwner(ownerId) && !isAdmin()) {

	        throw new AccessDeniedException(
	                "Resource ownership or administrator privileges required"
	        );
	    }
	}
	
	// ==============================
	// CURRENT JWT
	// ==============================

	public Jwt getCurrentJwt() {

	    // Retrieve the JWT from the authenticated security context
	    return getAuthentication().getToken();
	}
}