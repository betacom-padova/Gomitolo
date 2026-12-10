package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.UserDTO;
import com.gomitolo.be.models.User;

public class UserMap {
	
	// converts a single User into a UserDTO
	public static UserDTO buildUserDTO(User a) {

		return UserDTO.builder()
				.idUser(a.getIdUser())
				.username(a.getUsername())
				.email(a.getEmail())
				.phoneNumber(a.getPhoneNumber())
				.role(a.getRole().toString())
				.build();

	}

	// converts a list of entities User into a DTO list
	public static List<UserDTO> buildUserDTO(List<User> lU) {

		return lU.stream()
				.map(a -> buildUserDTO(a))
				.toList();
	}

}
