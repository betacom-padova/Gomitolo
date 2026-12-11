package com.gomitolo.be.dto.output;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LoginDTO {
	
	private Integer idUser;
    private String username;
    private String role;
    private String msg;

}
