package com.gomitolo.be.controllers;

import java.util.List;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;

import com.gomitolo.be.dto.input.UpdateProfileReq;
import com.gomitolo.be.dto.input.UpdateRoleReq;
import com.gomitolo.be.dto.input.DeleteAccountReq;
import com.gomitolo.be.dto.input.ChangePasswordReq;
import com.gomitolo.be.dto.input.LoginReq;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.dto.input.ValidationGroup;
import com.gomitolo.be.dto.output.LoginDTO;
import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.services.interfaces.IUserServices;
import com.gomitolo.be.dto.output.UserDTO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/user")
public class UserController {

	private final IUserServices usrS;

	// ==============================
	// CREATE USER
	// ==============================

	@PostMapping("/create")
	public ResponseEntity<ResponseDTO> create(@Validated(ValidationGroup.Create.class) @RequestBody UserReq req)
			throws Exception {

		usrS.create(req);

		return ResponseEntity.status(HttpStatus.CREATED).body(ResponseDTO.builder().msg("create successful").build());
	}

	// ==============================
	// USER LIST
	// ==============================

	@GetMapping("/list")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<Object> list() throws Exception {
		return ResponseEntity.ok(usrS.list());
	}

	// ==============================
	// ADMINISTRATIVE USER DELETION
	// ==============================

	@DeleteMapping("/delete/{idUser}")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<ResponseDTO> deleteUser(@PathVariable("idUser") Integer idUser) throws Exception {

		usrS.deleteUser(idUser);

		return ResponseEntity.ok(ResponseDTO.builder().msg("delete successful").build());
	}

	// ==============================
	// LOGIN USER
	// ==============================

	@PostMapping("/login")
	public ResponseEntity<LoginDTO> login(@Validated(ValidationGroup.Create.class) @RequestBody LoginReq req,
			HttpServletRequest request) throws Exception {

		// Retrieve the client IP address
		String ipAddress = request.getRemoteAddr();

		// Authenticate the user with rate limiting
		return ResponseEntity.ok(usrS.login(req, ipAddress));
	}

	// ==============================
	// LOGOUT
	// ==============================

	@SecurityRequirement(name = "bearerAuth")
	@PostMapping("/logout")
	public ResponseEntity<Object> logout() throws Exception {

		// Revoke the currently authenticated access token
		usrS.logout();

		// Return a successful logout response
		return ResponseEntity.ok(ResponseDTO.builder().msg("logout successful").build());
	}

	// ==============================
	// GET USER BY USERNAME
	// ==============================

	@GetMapping("/getByUsername/{username}")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<UserDTO> getByUsername(@PathVariable String username) throws Exception {

		// Retrieve the user by username through the service
		UserDTO user = usrS.getByUsername(username);

		// Return HTTP 200 with the user information
		// The DTO does not contain the user's password
		return ResponseEntity.ok(user);
	}

	// ==============================
	// SEARCH USERS BY USERNAME
	// ==============================

	@GetMapping("/searchByUsername/{username}")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<List<UserDTO>> searchByUsername(@PathVariable String username) throws Exception {

		// Search for users matching the provided text
		List<UserDTO> users = usrS.searchByUsername(username);

		// Return HTTP 200 with the matching users
		return ResponseEntity.ok(users);
	}

	// ==============================
	// CHANGE CURRENT USER PASSWORD
	// ==============================

	@PatchMapping("/me/changePassword")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<ResponseDTO> changePassword(@Valid @RequestBody ChangePasswordReq req) throws Exception {

		usrS.changePassword(req);

		return ResponseEntity.ok(ResponseDTO.builder().msg("password update successful").build());
	}

	// ==============================
	// DELETE CURRENT USER ACCOUNT
	// ==============================

	@PostMapping("/me/deleteAccount")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<ResponseDTO> deleteAccount(@Valid @RequestBody DeleteAccountReq req) throws Exception {

		usrS.deleteAccount(req);

		return ResponseEntity.ok(ResponseDTO.builder().msg("account delete successful").build());
	}

	// ==============================
	// GET CURRENT AUTHENTICATED USER
	// ==============================

	@GetMapping("/me")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<UserDTO> getCurrentUser() throws Exception {

		return ResponseEntity.ok(usrS.getCurrentUser());
	}

	// ==============================
	// UPDATE CURRENT USER PROFILE
	// ==============================

	@PatchMapping("/me/update")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<ResponseDTO> updateProfile(@Valid @RequestBody UpdateProfileReq req) throws Exception {

		usrS.updateProfile(req);

		return ResponseEntity.ok(ResponseDTO.builder().msg("profile update successful").build());
	}

	// ==============================
	// UPDATE USER ROLE
	// ==============================

	@PatchMapping("/updateRole")
	@SecurityRequirement(name = "bearerAuth")
	public ResponseEntity<ResponseDTO> updateRole(@Valid @RequestBody UpdateRoleReq req) throws Exception {

		usrS.updateRole(req);

		return ResponseEntity.ok(ResponseDTO.builder().msg("role update successful").build());
	}

}
