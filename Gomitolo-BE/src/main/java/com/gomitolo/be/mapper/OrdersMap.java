package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.OrderItemDTO;
import com.gomitolo.be.dto.output.OrdersDTO;
import com.gomitolo.be.models.CartItem;
import com.gomitolo.be.models.Orders;

public class OrdersMap {

	public static List<OrdersDTO> buildOrdersDTO(List<Orders> lO){
		return lO.stream()
				.map(o -> buildOrdersDTO(o)).toList();
	}
	
	public static OrdersDTO buildOrdersDTO(Orders o) {
		return OrdersDTO.builder()
				.id(o.getId())
				.createdAt(o.getCreatedAt())
				.status(o.getStatus().toString())
				.total(o.getTotal())
				.paymentMethod(o.getPaymentMethod().toString())
				.shippingAddress(o.getShippingAddress().toString())
				.build();
	}

	
	
	
}
