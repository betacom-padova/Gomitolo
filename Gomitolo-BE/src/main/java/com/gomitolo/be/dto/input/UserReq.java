package com.gomitolo.be.dto.input;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class UserReq {

	@NotNull(groups = ValidationGroup.Update.class, message = "usr-no-id")
	private Integer idUser;

	@NotBlank(groups = { ValidationGroup.Update.class, ValidationGroup.Create.class }, message = "usrn-ntfnd")
	private String username;

	@ToString.Exclude
	@NotBlank(groups = ValidationGroup.Create.class, message = "pwd-ntfnd")
	private String password;

	@NotBlank(groups = { ValidationGroup.Create.class, ValidationGroup.Update.class }, message = "email-ntfnd")
	@Email(groups = { ValidationGroup.Create.class, ValidationGroup.Update.class }, message = "email-invalid")
	private String email;

	private String phoneNumber;

	private String role;
}