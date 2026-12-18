package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.OrderItemReq;
import com.gomitolo.be.dto.output.OrderItemDTO;

public interface IOrderItemServices {
	
	List<OrderItemDTO> listByUser(Integer id) throws Exception;
	List<OrderItemDTO> list() throws Exception;
}
