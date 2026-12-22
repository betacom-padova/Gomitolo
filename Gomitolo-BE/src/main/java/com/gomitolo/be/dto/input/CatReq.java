package com.gomitolo.be.dto.input;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString

public class CatReq {

private Integer idCat;
	
	@NotNull(groups = ValidationGroup.Create.class , message = "usrn-ntfnd")
	private String name;
	
	private LocalDate birthYear;

	@NotNull(groups = ValidationGroup.Create.class , message = "gen-ntfnd")
	private Boolean gender;
	
	private Integer shelterEntryYear;
	
	private Boolean sterilized = false;
	
	private String imageUrl;
	
	private String description;
	
	@NotNull(groups = ValidationGroup.Create.class , message = "adopted-ntfnd")
	private Boolean adopted = false;

}
