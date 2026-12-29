package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.AdoptionDTO;
import com.gomitolo.be.models.Adoption;

public class AdoptionMap {

	public static List<AdoptionDTO> buildAdoptionDTO(List<Adoption> lC){
		return lC.stream()
				.map(c -> buildAdoptionDTO(c)).toList();
	}
	
	public static AdoptionDTO buildAdoptionDTO(Adoption adoption) {
		return AdoptionDTO.builder()
				.adoptionID(adoption.getIdAdoption()) //aggiunto ID
				.username(adoption.getUser().getUsername())
				.catname(adoption.getCat().getName())
				.applicantFirstName(adoption.getApplicantFirstName())
				.applicantLastName(adoption.getApplicantLastName())
				.applicantEmail(adoption.getApplicantEmail())
				.applicantPhoneNumber(adoption.getApplicantPhoneNumber())
				.message(adoption.getMessage())
				.status(adoption.getRequestStatus().toString())
				.build();
	}
}
