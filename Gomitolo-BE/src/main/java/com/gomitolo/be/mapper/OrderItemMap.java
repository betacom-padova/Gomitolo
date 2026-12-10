package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.OrderItemDTO;
import com.gomitolo.be.models.OrderItem;

public class OrderItemMap {
	
	
	public static List<OrderItemDTO> buildOrderItemDTO(List<OrderItem> lO){
		return lO.stream()
				.map(o -> buildOrderItemDTO(o)).toList();
	}
	
	public static OrderItemDTO buildOrderItemDTO(OrderItem o) {
		return OrderItemDTO.builder()
				.id(o.getId())
				.orderID(o.getOrder().getId())
				.productID(o.getProduct().getId())
				.quantity(o.getQuantity())
				.unitPrice(o.getUnitPrice())
				.productName(o.getProductName())
				.build();
	}
	
}
