package com.gomitolo.be.services.implementations;
import java.util.List;

import org.springframework.stereotype.Service;

import com.gomitolo.be.dto.input.AdoptionReq;
import com.gomitolo.be.dto.output.AdoptionDTO;
import com.gomitolo.be.enums.AdoptionStatus;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.AdoptionMap;
import com.gomitolo.be.models.Adoption;
import com.gomitolo.be.models.Cat;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.IAdoptionRepository;
import com.gomitolo.be.repositories.ICatRepository;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.services.interfaces.IAdoptionServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class AdoptionImpl implements IAdoptionServices{

	private final IAdoptionRepository adoptionR;
	private final IUserRepository userR;
	private final ICatRepository catR;
	
	@Override
	public void create(AdoptionReq req) throws Exception {
		log.debug("create {}", req);
		Adoption adoption = new Adoption();
		User user = userR.findById(req.getUserID())
				.orElseThrow(() -> new GomitoloException("usr-no-id"));
		Cat cat = catR.findById(req.getCatID())
				.orElseThrow(() -> new GomitoloException("cat-no-id"));
		adoption.setUser(user);
		adoption.setCat(cat);
		adoption.setApplicantFirstName(req.getApplicantFirstName());
		adoption.setApplicantLastName(req.getApplicantLastName());
		adoption.setApplicantEmail(req.getApplicantEmail());
		adoption.setApplicantPhoneNumber(req.getApplicantPhoneNumber());
		adoption.setMessage(req.getMessage());
		if (req.getRequestStatus() != null) {
		    adoption.setRequestStatus(AdoptionStatus.valueOf(req.getRequestStatus()));
		}
		adoptionR.save(adoption);
	}

	@Override
	public void update(AdoptionReq req) throws Exception {
		log.debug("update {}", req);
		Adoption adoption = adoptionR.findById(req.getAdoptionID())
				.orElseThrow(() -> new GomitoloException("adoption-no-id"));
		if(req.getUserID() !=null) {
			User user = userR.findById(req.getUserID())
					.orElseThrow(() -> new GomitoloException("usr-no-id"));
			adoption.setUser(user);
		}
			
		if(req.getCatID() !=null) {
			Cat cat = catR.findById(req.getCatID())
					.orElseThrow(() -> new GomitoloException("cat-no-id"));
			adoption.setCat(cat);
		}
		if(req.getApplicantFirstName() != null) adoption.setApplicantFirstName(req.getApplicantFirstName());
		if(req.getApplicantLastName() != null) adoption.setApplicantLastName(req.getApplicantLastName());
		if(req.getApplicantEmail() != null) adoption.setApplicantEmail(req.getApplicantEmail());
		if(req.getApplicantPhoneNumber() != null) adoption.setApplicantPhoneNumber(req.getApplicantPhoneNumber());
		if(req.getMessage() != null) adoption.setMessage(req.getMessage());
		if(req.getRequestStatus() != null) adoption.setRequestStatus(AdoptionStatus.valueOf(req.getRequestStatus()));
		adoptionR.save(adoption);
	}

	@Override
	public void delete(Integer adoptionID) throws Exception {
		log.debug("delete {}", adoptionID);
		Adoption adoption = adoptionR.findById(adoptionID)
				.orElseThrow(() -> new GomitoloException("adoption-no-id"));
		adoptionR.delete(adoption);
	}

	@Override
	public List<AdoptionDTO> list(Integer idCat, Integer idUser, String status) {
		
		return AdoptionMap.buildAdoptionDTO(adoptionR.list(idCat, idUser, status));
	}

	
}
