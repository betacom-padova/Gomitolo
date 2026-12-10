package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.OrderItemDTO;
import com.gomitolo.be.models.OrderItem;

public class OrderItemMap {
	
	
	public static List<OrderItemDTO> buildCartItemDTO(List<OrderItem> lC){
		return lC.stream()
				.map(c -> buildCartItemDTO(c)).toList();
	}
	
	public static OrderItemDTO buildCartItemDTO(OrderItem c) {
		return OrderItemDTO.builder()
				.id(c.getId())
				.orderID(c.getOrder().getId())
				.productID(c.getProduct().getId())
				.quantity(c.getQuantity())
				.unitPrice(c.getUnitPrice())
				.productName(c.getProductName())
				.build();
	}
	
}
