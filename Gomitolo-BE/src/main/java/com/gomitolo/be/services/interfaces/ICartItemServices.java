package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.CartItemReq;
import com.gomitolo.be.dto.output.CartItemDTO;

public interface ICartItemServices {

//	void create(CartItemReq req) throws Exception;
//	void update(CartItemReq req) throws Exception;
//	void delete(Integer id) throws Exception;
	
	List<CartItemDTO> list() throws Exception;
	List<CartItemDTO> listByCart(Integer id) throws Exception;
	
}
