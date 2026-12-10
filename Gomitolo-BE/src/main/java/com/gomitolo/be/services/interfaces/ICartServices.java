package com.gomitolo.be.services.interfaces;

import com.gomitolo.be.dto.input.CartReq;

public interface ICartServices {

	void create(CartReq req, Integer userID) throws Exception; 
	void delete(Integer id) throws Exception;
	
}
