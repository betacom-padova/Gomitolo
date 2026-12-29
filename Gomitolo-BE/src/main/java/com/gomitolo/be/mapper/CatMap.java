package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.CatDTO;
import com.gomitolo.be.models.Cat;

public class CatMap {

	public static List<CatDTO> buildCartDTO(List<Cat> lC){
		return lC.stream()
				.map(c -> buildCatDTO(c)).toList();
	}
	
	public static CatDTO buildCatDTO(Cat c) {
		return CatDTO.builder()
				.idCat(c.getIdCat()) // <--- AGGIUNTO
				.name(c.getName())
				.birthYear(c.getBirthYear())
				.gender(c.getGender())
				.shelterEntryYear(c.getShelterEntryYear())
				.sterilized(c.getSterilized())
				.imageUrl(c.getImageUrl())
				.description(c.getDescription())
				.adopted(c.getAdopted())
				.build();
	}
}
