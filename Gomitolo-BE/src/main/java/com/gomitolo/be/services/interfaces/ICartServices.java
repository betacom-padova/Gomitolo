package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.CartItemReq;
import com.gomitolo.be.dto.output.CartItemDTO;
import com.gomitolo.be.dto.output.OrderItemDTO;

public interface ICartServices {

	void create(Integer userID) throws Exception;
	void updateItem(CartItemReq req) throws Exception;
	List<CartItemDTO> showCart(Integer cartID) throws Exception;
	
//	void delete(Integer id) throws Exception;
	
}
