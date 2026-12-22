package com.gomitolo.be.controllers;

import java.util.List;

import jakarta.validation.Valid;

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
	public ResponseEntity<Object> list() throws Exception {
		return ResponseEntity.ok(usrS.list());
	}

	// ==============================
	// UPDATE USER
	// ==============================

	@PatchMapping("/update")
	public ResponseEntity<ResponseDTO> update(@Validated(ValidationGroup.Update.class) @RequestBody UserReq req)
			throws Exception {

		usrS.update(req);

		return ResponseEntity.ok(ResponseDTO.builder().msg("update successful").build());
	}

	// ==============================
	// DELETE USER
	// ==============================

	@DeleteMapping("/delete/{idUser}")
	public ResponseEntity<ResponseDTO> delete(@PathVariable Integer idUser) throws Exception {

		UserReq req = new UserReq();
		req.setIdUser(idUser);

		usrS.delete(req);

		return ResponseEntity.ok(ResponseDTO.builder().msg("delete successful").build());
	}

	// ==============================
	// LOGIN USER
	// ==============================

	@PostMapping("/login")
	public ResponseEntity<LoginDTO> login(@Validated(ValidationGroup.Create.class) @RequestBody LoginReq req)
			throws Exception {

		return ResponseEntity.ok(usrS.login(req));
	}

	// ==============================
	// GET USER BY USERNAME
	// ==============================

	@GetMapping("/getByUsername/{username}")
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
	public ResponseEntity<List<UserDTO>> searchByUsername(@PathVariable String username) throws Exception {

		// Search for users matching the provided text
		List<UserDTO> users = usrS.searchByUsername(username);

		// Return HTTP 200 with the matching users
		return ResponseEntity.ok(users);
	}

	// ==============================
	// CHANGE USER PASSWORD
	// ==============================

	@PatchMapping("/changePassword")
	public ResponseEntity<ResponseDTO> changePassword(@Valid @RequestBody ChangePasswordReq req) throws Exception {

		usrS.changePassword(req);

		return ResponseEntity.ok(ResponseDTO.builder().msg("password update successful").build());
	}

	// ==============================
	// DELETE PERSONAL ACCOUNT
	// ==============================

	@PostMapping("/deleteAccount")
	public ResponseEntity<ResponseDTO> deleteAccount(@Valid @RequestBody DeleteAccountReq req) throws Exception {

		usrS.deleteAccount(req);

		return ResponseEntity.ok(ResponseDTO.builder().msg("account delete successful").build());
	}

}
