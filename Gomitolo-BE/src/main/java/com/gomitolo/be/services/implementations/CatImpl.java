package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;

import com.gomitolo.be.dto.input.CatReq;
import com.gomitolo.be.dto.output.CatDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.CatMap;
import com.gomitolo.be.models.Cat;
import com.gomitolo.be.repositories.ICatRepository;
import com.gomitolo.be.services.interfaces.ICatServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class CatImpl implements ICatServices{
	
	private final ICatRepository catR;

	@Transactional
	@Override
	public void create(CatReq req) throws Exception {
		log.debug("create {}", req);
		Cat cat = new Cat();
		cat.setName(req.getName());
		cat.setBirthYear(req.getBirthYear());
		cat.setGender(req.getGender());
		cat.setShelterEntryYear(req.getShelterEntryYear());
		cat.setSterilized(req.getSterilized());
		cat.setImageUrl(req.getImageUrl());
		cat.setDescription(req.getDescription());
		cat.setAdopted(req.getAdopted());
		catR.save(cat);
		
	}

	@Transactional
	@Override
	public void update(CatReq req) throws Exception {
		log.debug("update {}", req);
		Cat cat = catR.findById(req.getIdCat())
				.orElseThrow(()-> new GomitoloException("cat-ntfnd"));
		
		if(req.getName() != null) cat.setName(req.getName());
		if(req.getBirthYear() != null) cat.setBirthYear(req.getBirthYear());
		if(req.getGender() != null) cat.setGender(req.getGender());
		if(req.getShelterEntryYear() != null) cat.setShelterEntryYear(req.getShelterEntryYear());
		if(req.getSterilized() != null) cat.setSterilized(req.getSterilized());
		if(req.getImageUrl() != null) cat.setImageUrl(req.getImageUrl());
		if(req.getDescription() != null) cat.setDescription(req.getDescription());
		if(req.getAdopted() != null) cat.setAdopted(req.getAdopted());
		catR.save(cat);
	}

	@Override
	public void delete(Integer catID) throws Exception {
		log.debug("delete {}", catID);
		Cat cat = catR.findById(catID)
				.orElseThrow(()-> new GomitoloException("cat-ntfnd"));
		catR.delete(cat);
		
	}

	@Override
	public List<CatDTO> list(String name, Boolean gender, Boolean sterilized, Boolean adopted) {
		return CatMap.buildCartDTO(catR.list(name, gender, sterilized, adopted));
	}

	@Override
	public List<CatDTO> available() {
		List<Cat> cats = catR.findByAdoptedTrue();
		return CatMap.buildCartDTO(cats);
	}

	@Override
	public List<CatDTO> adopted() {
		List<Cat> cats = catR.findByAdoptedFalse();
		return CatMap.buildCartDTO(cats);
	}
	
	

}
