package com.gomitolo.be.services.interfaces;

import java.util.Optional;

import com.gomitolo.be.dto.input.CartReq;
import com.gomitolo.be.models.Cart;

public interface ICartServices {

	void create(CartReq req, Integer userID) throws Exception; 
	void delete(Integer id) throws Exception;
	
	Optional<Cart> findByUserId(Integer userId) throws Exception;

}
