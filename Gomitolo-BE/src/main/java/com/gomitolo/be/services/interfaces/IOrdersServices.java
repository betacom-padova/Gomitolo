package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.OrdersReq;
import com.gomitolo.be.dto.output.OrdersDTO;

public interface IOrdersServices {

	void create(OrdersReq req) throws Exception; 
	void update(OrdersReq req) throws Exception;
	void delete(Integer id) throws Exception;
	
	List<OrdersDTO> list();
	List<OrdersDTO> findByUserId(Integer userId);
}
