package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.OrderItemDTO;
import com.gomitolo.be.models.CartItem;
import com.gomitolo.be.models.OrderItem;
import com.gomitolo.be.models.Orders;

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

	public static OrderItem transform(CartItem cI, Orders orders) {
		
		OrderItem on = new OrderItem();
		on.setOrder(orders);
		on.setProduct(cI.getProduct());
		on.setQuantity(cI.getQuantity());
		on.setUnitPrice(cI.getProduct().getPrice());
		on.setProductName(cI.getProduct().getName());
		return on;
	}
	
	public static List<OrderItem> transform(List<CartItem> lCI, Orders orders){
		return lCI.stream()
				.map(cI -> transform(cI, orders)).toList();
	}

	
	
}
