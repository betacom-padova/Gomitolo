package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.UpdateProfileReq;
import com.gomitolo.be.dto.input.UpdateRoleReq;
import com.gomitolo.be.dto.input.DeleteAccountReq;
import com.gomitolo.be.dto.input.LoginReq;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.dto.input.ChangePasswordReq;
import com.gomitolo.be.dto.output.LoginDTO;
import com.gomitolo.be.dto.output.UserDTO;

public interface IUserServices {
	
	void create(UserReq req) throws Exception; 
	void deleteUser(Integer idUser) throws Exception;
	
	List<UserDTO> list();
	UserDTO getByUsername(String username) throws Exception;
	UserDTO getById(Integer idUser) throws Exception;
	
	LoginDTO login(LoginReq req, String ipAddress) throws Exception;
	
	// Search users by partial username
	List<UserDTO> searchByUsername(String username) throws Exception;

	// Change the user's password after verifying the current password
	void changePassword(ChangePasswordReq req) throws Exception;

	// Delete the user's account after verifying the password
	void deleteAccount(DeleteAccountReq req) throws Exception;
	
	UserDTO getCurrentUser() throws Exception;
	
	void updateProfile(UpdateProfileReq req) throws Exception;

	void updateRole(UpdateRoleReq req) throws Exception;
	
	void logout() throws Exception;
}