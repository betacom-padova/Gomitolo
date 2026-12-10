package com.gomitolo.be.services.implementations;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.services.interfaces.ICartServices;
import com.gomitolo.be.services.interfaces.IUserServices;
import com.gomitolo.be.dto.input.CartReq;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.dto.output.UserDTO;
import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.UserMap;
import com.gomitolo.be.models.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserImpl implements IUserServices {
	
	private final IUserRepository usrR;

	private final PasswordEncoder passwordEncoder;
	
	private final ICartServices cartS;
	
	@Transactional
	@Override
	public void create(UserReq req) throws Exception {

	    log.debug("create {}", req);

	    if (usrR.existsByUsername(req.getUsername()))
	        throw new GomitoloException("usrn-exists");

	    if (usrR.existsByEmail(req.getEmail()))
	        throw new GomitoloException("email-exists");

	    if (req.getPhoneNumber() != null &&
	    		usrR.existsByPhoneNumber(req.getPhoneNumber()))
	        throw new GomitoloException("phone-exists");

	    User user = new User();

	    user.setUsername(req.getUsername());
	    user.setPassword(passwordEncoder.encode(req.getPassword()));
	    user.setEmail(req.getEmail());
	    user.setPhoneNumber(req.getPhoneNumber());
	    user.setRole(UserRole.CUSTOMER);

	    usrR.save(user);
	    
	    // Automatically creates a cart for the new user
        CartReq cartReq = new CartReq();

        cartS.create(cartReq, user.getIdUser());
        
	}
	
	@Override
	@Transactional
	public void update(UserReq req) throws Exception {
		
		log.debug("update user {}", req.getIdUser());

	    // Find the user by ID
	    User user = usrR.findById(req.getIdUser())
	            .orElseThrow(() -> new GomitoloException("usr-not-found"));

	    // Update username
	    if (req.getUsername() != null) {

	        if (!req.getUsername().equals(user.getUsername()) &&
	        		usrR.existsByUsername(req.getUsername()))
	            throw new GomitoloException("usrn-exists");

	        user.setUsername(req.getUsername());
	    }

	    // Update email
	    if (req.getEmail() != null) {

	        if (!req.getEmail().equals(user.getEmail()) &&
	        		usrR.existsByEmail(req.getEmail()))
	            throw new GomitoloException("email-exists");

	        user.setEmail(req.getEmail());
	    }

	    // Update phone number
	    if (req.getPhoneNumber() != null) {

	        if (!req.getPhoneNumber().equals(user.getPhoneNumber()) &&
	        		usrR.existsByPhoneNumber(req.getPhoneNumber()))
	            throw new GomitoloException("phone-exists");

	        user.setPhoneNumber(req.getPhoneNumber());
	    }

	    // Update password
	    Optional.ofNullable(req.getPassword())
	            .filter(password -> !password.isBlank())
	            .ifPresent(password ->
	                    user.setPassword(passwordEncoder.encode(password)));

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
	    User user = usrR.findById(idUser)
	            .orElseThrow(() ->
	                    new GomitoloException("usr-not-found"));

	    // Return the DTO without password
	    return UserMap.buildUserDTO(user);
	}
	
	@Override
	public UserDTO getByUsername(String username) throws Exception {

	    log.debug("get user by username {}", username);

	    // Retrieve the user by username
	    User user = usrR.findByUsername(username)
	            .orElseThrow(() ->
	                    new GomitoloException("usr-not-found"));

	    // Return the DTO without password
	    return UserMap.buildUserDTO(user);
	}

	@Override
	public void delete(UserReq req) throws Exception {

		log.debug("delete user {}", req.getIdUser());

	    // Check if the user exists
	    User user = usrR.findById(req.getIdUser())
	            .orElseThrow(() ->
	                    new GomitoloException("usr-not-found"));

	    // Delete the cart associated with the user
	    cartS.delete(req.getIdUser());

	    // Delete the user
	    usrR.delete(user);
		
	}

}