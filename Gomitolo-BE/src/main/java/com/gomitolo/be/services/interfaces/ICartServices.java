package com.gomitolo.be.services.interfaces;

import com.gomitolo.be.dto.input.CartReq;

public interface ICartServices {

	void create(CartReq req) throws Exception; 
	void delete(CartReq req) throws Exception;

}
