package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.AdoptionReq;
import com.gomitolo.be.dto.output.AdoptionDTO;

public interface IAdoptionServices {

	void create(AdoptionReq req) throws Exception; 
	void update(AdoptionReq req) throws Exception;
	void delete(Integer catID) throws Exception;
	
	List<AdoptionDTO> list(Integer idCat, Integer idUser, String status);
}
