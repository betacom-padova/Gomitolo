package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import com.gomitolo.be.dto.input.ChangePasswordReq;
import com.gomitolo.be.dto.input.DeleteAccountReq;
import com.gomitolo.be.dto.input.LoginReq;
import com.gomitolo.be.dto.input.UpdateProfileReq;
import com.gomitolo.be.dto.input.UpdateRoleReq;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.dto.output.LoginDTO;
import com.gomitolo.be.dto.output.UserDTO;
import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.UserMap;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.security.authentication.AuthenticatedUserService;
import com.gomitolo.be.security.jwt.JwtService;
import com.gomitolo.be.services.interfaces.ICartServices;
import com.gomitolo.be.services.interfaces.IUserServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserImpl implements IUserServices {

	private final IUserRepository usrR;

	private final PasswordEncoder passwordEncoder;

	private final ICartServices cartS;
	
	// Service responsible for generating JWT access tokens
    private final JwtService jwtService;
    
    private final AuthenticatedUserService authenticatedUserService;

	@Transactional
	@Override
	public void create(UserReq req) throws Exception {

		log.debug("create {}", req);

		if (usrR.existsByUsername(req.getUsername()))
			throw new GomitoloException("usrn-exists");

		if (usrR.existsByEmail(req.getEmail()))
			throw new GomitoloException("email-exists");

		if (req.getPhoneNumber() != null && usrR.existsByPhoneNumber(req.getPhoneNumber()))
			throw new GomitoloException("phone-exists");

		User user = new User();

		user.setUsername(req.getUsername());
		user.setPassword(passwordEncoder.encode(req.getPassword()));
		user.setEmail(req.getEmail());
		user.setPhoneNumber(req.getPhoneNumber());
		user.setRole(UserRole.CUSTOMER);

		usrR.save(user);

		cartS.create(user.getIdUser());

	}

	@Override
	public List<UserDTO> list() {
		requireAdmin();
		log.debug("list");
		List<User> lU = usrR.findAll();
		return UserMap.buildUserDTO(lU);
	}

	@Override
	public UserDTO getById(Integer idUser) throws Exception {

		log.debug("get user by id {}", idUser);

		// Retrieve the user from the database
		User user = usrR.findById(idUser).orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

		// Return the DTO without password
		return UserMap.buildUserDTO(user);
	}

	@Override
	public UserDTO getByUsername(String username) throws Exception {

		requireAdmin();
		
		log.debug("get user by username {}", username);

		// Retrieve the user by username
		User user = usrR.findByUsername(username).orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

		// Return the DTO without password
		return UserMap.buildUserDTO(user);
	}

	// ==============================
	// ADMINISTRATIVE USER DELETION
	// ==============================

	@Override
	@Transactional(
		    rollbackFor = Exception.class,
		    isolation = Isolation.SERIALIZABLE
		)
	public void deleteUser(Integer idUser) throws Exception {

	    // Verify administrator privileges
	    requireAdmin();

	    // Retrieve the authenticated administrator's ID
	    Integer currentUserId =
	            authenticatedUserService.getCurrentUserId();

	    // Prevent administrators from deleting themselves
	    if (currentUserId.equals(idUser)) {

	        throw new AccessDeniedException(
	                "Administrators cannot delete their own account through this operation"
	        );
	    }

	    // Retrieve the target user
	    User user = usrR.findById(idUser)
	            .orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

	    // Prevent deletion of the last administrator
	    ensureAdminRemains(user);

	    // Delete the target user
	    usrR.delete(user);
	}

	@Override
	public LoginDTO login(LoginReq req) throws Exception {

		log.debug("login user {}", req.getUsername());

	    // Retrieve the user from the database
	    User user = usrR.findByUsername(req.getUsername())
	            .orElseThrow(() -> new GomitoloException("user-ntfnd"));

	    // Verify the provided password against the stored password hash
	    if (!passwordEncoder.matches(
	            req.getPassword(), user.getPassword())) {

	        throw new GomitoloException("user-ntfnd");
	    }

	    // Generate a signed JWT only after successful authentication
	    String accessToken = jwtService.generateAccessToken(user);

	    // Return the authenticated user information and access token
	    return LoginDTO.builder()
	            .idUser(user.getIdUser())
	            .username(user.getUsername())
	            .role(user.getRole().name())
	            .msg("login successful")
	            .accessToken(accessToken)
	            // Bearer is the auth scheme used to transmit the JWT to HTTP requests
	            .tokenType("Bearer")
	            .expiresIn(
	                    jwtService.getAccessTokenExpirationInSeconds())
	            .build();
	}

	@Override
	public List<UserDTO> searchByUsername(String username) throws Exception {

		requireAdmin();
		
		log.debug("search users by username {}", username);

		// Retrieve all users matching the partial username
		List<User> users = usrR.findByUsernameContainingIgnoreCase(username);

		// Convert the list of entities into DTOs
		// Passwords are not included in the response
		return UserMap.buildUserDTO(users);
	}

	// ==============================
	// CHANGE CURRENT USER PASSWORD
	// ==============================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void changePassword(ChangePasswordReq req) throws Exception {

	    // Retrieve the authenticated user's ID
	    Integer idUser = authenticatedUserService.getCurrentUserId();

	    // Retrieve the authenticated user
	    User user = usrR.findById(idUser)
	            .orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

	    // Verify the current password
	    if (!passwordEncoder.matches(
	            req.getCurrentPassword(),
	            user.getPassword())) {

	        throw new GomitoloException("current-pwd-invalid");
	    }

	    // Prevent reuse of the current password
	    if (passwordEncoder.matches(
	            req.getNewPassword(),
	            user.getPassword())) {

	        throw new GomitoloException("new-pwd-same");
	    }

	    // Encode the new password
	    user.setPassword(
	            passwordEncoder.encode(req.getNewPassword())
	    );

	    // Save the updated user
	    usrR.save(user);
	}

	// ==============================
	// DELETE CURRENT USER ACCOUNT
	// ==============================

	@Override
	@Transactional(
		    rollbackFor = Exception.class,
		    isolation = Isolation.SERIALIZABLE
		)
	public void deleteAccount(DeleteAccountReq req) throws Exception {

	    // Retrieve the authenticated user's ID
	    Integer idUser = authenticatedUserService.getCurrentUserId();

	    // Retrieve the authenticated user
	    User user = usrR.findById(idUser)
	            .orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

	    // Verify the user's password
	    if (!passwordEncoder.matches(
	            req.getPassword(),
	            user.getPassword())) {

	        throw new GomitoloException("current-pwd-invalid");
	    }

	    // Prevent deletion of the last administrator
	    ensureAdminRemains(user);

	    // Delete the authenticated user
	    usrR.delete(user);
	}
	
	// ==============================
	// GET CURRENT AUTHENTICATED USER
	// ==============================

	@Override
	public UserDTO getCurrentUser() throws Exception {

	    // Retrieve the authenticated user's ID
	    Integer idUser = authenticatedUserService.getCurrentUserId();

	    // Retrieve and return the user details
	    return getById(idUser);
	}
	
	// ==============================
	// UPDATE CURRENT USER PROFILE
	// ==============================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateProfile(UpdateProfileReq req) throws Exception {

	    // Retrieve the authenticated user's ID
	    Integer idUser = authenticatedUserService.getCurrentUserId();

	    // Retrieve the authenticated user
	    User user = usrR.findById(idUser)
	            .orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

	    // Update username
	    if (req.getUsername() != null) {

	        String username = req.getUsername().trim();

	        if (!username.equals(user.getUsername())) {

	            if (usrR.existsByUsername(username)) {
	                throw new GomitoloException("usrn-exists");
	            }

	            user.setUsername(username);
	        }
	    }

	    // Update email
	    if (req.getEmail() != null) {

	        String email = req.getEmail().trim();

	        if (!email.equals(user.getEmail())) {

	            if (usrR.existsByEmail(email)) {
	                throw new GomitoloException("email-exists");
	            }

	            user.setEmail(email);
	        }
	    }

	    // Update phone number
	    if (req.getPhoneNumber() != null) {

	        String phoneNumber = req.getPhoneNumber().trim();

	        if (!phoneNumber.equals(user.getPhoneNumber())) {

	            if (usrR.existsByPhoneNumber(phoneNumber)) {
	                throw new GomitoloException("phone-exists");
	            }

	            user.setPhoneNumber(phoneNumber);
	        }
	    }

	    // Save the updated user
	    usrR.save(user);
	}
	
	// ==============================
	// ADMINISTRATIVE ROLE UPDATE
	// ==============================

	@Override
	@Transactional(
		    rollbackFor = Exception.class,
		    isolation = Isolation.SERIALIZABLE
		)
	public void updateRole(UpdateRoleReq req) throws Exception {

	    // Verify administrator privileges
	    requireAdmin();

	    // Retrieve the authenticated administrator's ID
	    Integer currentUserId =
	            authenticatedUserService.getCurrentUserId();

	    // Prevent administrators from modifying their own role
	    if (currentUserId.equals(req.getIdUser())) {

	        throw new AccessDeniedException(
	                "Administrators cannot modify their own role"
	        );
	    }

	    // Retrieve the target user
	    User user = usrR.findById(req.getIdUser())
	            .orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

	    // Prevent demotion of the last administrator
	    if (user.getRole() == UserRole.ADMIN
	            && req.getRole() == UserRole.CUSTOMER) {

	        ensureAdminRemains(user);
	    }

	    // Update the user's role
	    user.setRole(req.getRole());

	    usrR.save(user);
	}
	
	// ==============================
	// ADMINISTRATOR PRIVILEGES CHECK
	// ==============================

	private void requireAdmin() {

	    if (!authenticatedUserService.isAdmin()) {

	        throw new AccessDeniedException(
	                "Administrator privileges required"
	        );
	    }
	}
	
	// ==============================
	// LAST ADMINISTRATOR PROTECTION
	// ==============================

	private void ensureAdminRemains(User user) throws Exception {

	    // Customers do not affect the administrator count
	    if (user.getRole() != UserRole.ADMIN) {
	        return;
	    }

	    // Prevent removal of the last administrator
	    if (usrR.countByRole(UserRole.ADMIN) <= 1) {

	        throw new GomitoloException("last-admin");
	    }
	}
}