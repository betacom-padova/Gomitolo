package com.gomitolo.be.dto.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class AdoptionDTO {
	private Integer adoptionID; //AGGIUNTO
	private String username;
	private String catname;
	private String applicantFirstName;
	private String applicantLastName;
	private String applicantEmail;
	private String applicantPhoneNumber;
	private String message;
	private String status;
}
