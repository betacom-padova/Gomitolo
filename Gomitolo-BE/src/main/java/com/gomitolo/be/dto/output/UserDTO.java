package com.gomitolo.be.dto.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
	
	private Integer idUser;
	private String username;
	private String email;
	private String phoneNumber;
	private String role;

}
