package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.CartDTO;
import com.gomitolo.be.models.Cart;

public class CartMap {

	public static List<CartDTO> buildCartDTO(List<Cart> lC){
		return lC.stream()
				.map(c -> buildCartDTO(c)).toList();
	}
	
	public static CartDTO buildCartDTO(Cart c) {
		return CartDTO.builder()
				.id(c.getId())
				.items(CartItemMap.buildCartItemDTO(c.getItems()))
				.build();
	}
}
