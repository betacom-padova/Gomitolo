package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.CartItemReq;
import com.gomitolo.be.dto.output.CartDTO;
import com.gomitolo.be.dto.output.CartItemDTO;

public interface ICartServices {

	void create(Integer userID) throws Exception;
	void updateItem(CartItemReq req) throws Exception;
	List<CartItemDTO> showCart(Integer cartID) throws Exception;
	CartDTO getByUserId(Integer userID) throws Exception;
//	void delete(Integer id) throws Exception;
	
}
