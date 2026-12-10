package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.OrderItemReq;
import com.gomitolo.be.dto.output.OrderItemDTO;

public interface IOrderItemServices {

	void create(OrderItemReq req) throws Exception;
	void update(OrderItemReq req) throws Exception;
	void delete(Integer id) throws Exception;
	
	List<OrderItemDTO> listByName(String name) throws Exception;
	List<OrderItemDTO> listByUser(Integer id) throws Exception;
	List<OrderItemDTO> list() throws Exception;
}
