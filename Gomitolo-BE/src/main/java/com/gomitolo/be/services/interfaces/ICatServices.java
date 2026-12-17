package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.CatReq;
import com.gomitolo.be.dto.output.CatDTO;

public interface ICatServices {
	
	void create(CatReq req) throws Exception; 
	void update(CatReq req) throws Exception;
	void delete(Integer catID) throws Exception;
	
	List<CatDTO> list(String name, Boolean gender, Boolean sterilized, Boolean adopted);
	List<CatDTO> available();
	List<CatDTO> adopted();
}
