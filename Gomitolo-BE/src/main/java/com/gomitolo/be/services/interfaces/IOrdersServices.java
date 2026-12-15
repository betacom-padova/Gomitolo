package com.gomitolo.be.services.interfaces;

import java.util.List;
import java.util.Optional;

import com.gomitolo.be.dto.input.OrdersReq;
import com.gomitolo.be.dto.output.OrdersDTO;
import com.gomitolo.be.models.Orders;

public interface IOrdersServices {

	void create(OrdersReq req) throws Exception; 
	void update(OrdersReq req) throws Exception;
	void delete(Integer id) throws Exception;
	
	List<OrdersDTO> list();
	Optional<Orders> findByUserId(Integer userId);
}
