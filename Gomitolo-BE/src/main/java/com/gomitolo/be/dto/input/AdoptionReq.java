package com.gomitolo.be.dto.input;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AdoptionReq {
	 // CORRETTO: L'ID è obbligatorio solo in Update, non in Create
	@NotNull(groups = {ValidationGroup.Update.class}, message = "adoption-no-id")
	private Integer adoptionID;
	
	@NotNull(groups = ValidationGroup.Create.class, message = "usrn-ntfnd")
	private Integer userID;
	
	@NotNull(groups = ValidationGroup.Create.class , message = "cat-no-id")
	private Integer catID;
	
	@NotNull(groups = ValidationGroup.Create.class, message = "no-name")
	private String applicantFirstName;
	
	@NotNull(groups = ValidationGroup.Create.class, message = "no-name")
	private String applicantLastName;
	
	@NotBlank(groups = ValidationGroup.Create.class, message = "email-ntfnd")
	@Email(groups = ValidationGroup.Create.class, message = "email-invalid")
	private String applicantEmail;
	
	@NotNull(groups = ValidationGroup.Create.class, message = "no-number")
	private String applicantPhoneNumber;

	private String message;
	
	private String requestStatus;
}
