package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.CartItemDTO;
import com.gomitolo.be.models.CartItem;

public class CartItemMap {
	
	public static List<CartItemDTO> buildCartItemDTO(List<CartItem> lC){
		return lC.stream()
				.map(c -> buildCartItemDTO(c)).toList();
	}
	
	public static CartItemDTO buildCartItemDTO(CartItem c) {
		return CartItemDTO.builder()
				.id(c.getId())
				.cartID(c.getCart().getId())
				.product(ProductMap.buildProductDTO(c.getProduct()))
				.quantity(c.getQuantity())
				.build();
	}
	
}
