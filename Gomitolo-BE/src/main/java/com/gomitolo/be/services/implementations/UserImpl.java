package com.gomitolo.be.services.implementations;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.DeleteAccountReq;
import com.gomitolo.be.dto.input.ChangePasswordReq;
import com.gomitolo.be.dto.input.LoginReq;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.dto.output.LoginDTO;
import com.gomitolo.be.dto.output.UserDTO;
import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.UserMap;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.services.interfaces.ICartServices;
import com.gomitolo.be.services.interfaces.IUserServices;
import com.gomitolo.be.security.jwt.JwtService;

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
	@Transactional(rollbackFor = Exception.class)
	public void update(UserReq req) throws Exception {

		log.debug("update user {}", req.getIdUser());

		// Find the user by ID
		User user = usrR.findById(req.getIdUser()).orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

		// Update username
		if (req.getUsername() != null) {
			if (usrR.existsByUsername(req.getUsername()))
				throw new GomitoloException("usrn-exists");
			user.setUsername(req.getUsername());
		}

		// Update email
		if (req.getEmail() != null) {
			// !req.getEmail().equals(user.getEmail()) &&
			if (usrR.existsByEmail(req.getEmail()))
				throw new GomitoloException("email-exists");
			user.setEmail(req.getEmail());
		}

		// Update phone number
		if (req.getPhoneNumber() != null) {

			if (usrR.existsByPhoneNumber(req.getPhoneNumber()))
				throw new GomitoloException("phone-exists");

			user.setPhoneNumber(req.getPhoneNumber());
		}

		// Update password
		Optional.ofNullable(req.getPassword()).filter(password -> !password.isBlank())
				.ifPresent(password -> user.setPassword(passwordEncoder.encode(password)));

		// Update role
		if (req.getRole() != null) {

			try {
				UserRole newRole = UserRole.valueOf(req.getRole().trim().toUpperCase(java.util.Locale.ROOT));

				user.setRole(newRole);

			} catch (IllegalArgumentException e) {
				throw new GomitoloException("role-ntfnd");
			}
		}

		// Save changes
		usrR.save(user);
	}

	@Override
	public List<UserDTO> list() {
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

		log.debug("get user by username {}", username);

		// Retrieve the user by username
		User user = usrR.findByUsername(username).orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

		// Return the DTO without password
		return UserMap.buildUserDTO(user);
	}

	@Override
	public void delete(UserReq req) throws Exception {

		log.debug("delete user {}", req.getIdUser());

		// Check if the user exists
		User user = usrR.findById(req.getIdUser()).orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

		// Delete the user, il Delete Cart viene gestito tramite Hibernate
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

		log.debug("search users by username {}", username);

		// Retrieve all users matching the partial username
		List<User> users = usrR.findByUsernameContainingIgnoreCase(username);

		// Convert the list of entities into DTOs
		// Passwords are not included in the response
		return UserMap.buildUserDTO(users);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void changePassword(ChangePasswordReq req) throws Exception {

		log.debug("change password for user {}", req.getIdUser());

		// Retrieve the user from the database
		User user = usrR.findById(req.getIdUser()).orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

		// Verify the current password
		if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {

			throw new GomitoloException("current-pwd-invalid");
		}

		// Prevent the user from reusing the current password
		if (passwordEncoder.matches(req.getNewPassword(), user.getPassword())) {

			throw new GomitoloException("new-pwd-same");
		}

		// Hash the new password
		user.setPassword(passwordEncoder.encode(req.getNewPassword()));

		// Save the updated user
		usrR.save(user);

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteAccount(DeleteAccountReq req) throws Exception {

		log.debug("delete account for user {}", req.getIdUser());

		// Retrieve the user from the database
		User user = usrR.findById(req.getIdUser()).orElseThrow(() -> new GomitoloException("usrn-ntfnd"));

		// Verify the user's password
		if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {

			throw new GomitoloException("current-pwd-invalid");
		}

		// Delete the user and the associated cart
		usrR.delete(user);

	}

}