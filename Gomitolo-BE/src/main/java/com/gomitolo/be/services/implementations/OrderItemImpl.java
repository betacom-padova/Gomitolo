package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;

import com.gomitolo.be.dto.input.OrderItemReq;
import com.gomitolo.be.dto.output.OrderItemDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.OrderItemMap;
import com.gomitolo.be.models.OrderItem;
import com.gomitolo.be.models.Orders;
import com.gomitolo.be.models.Product;
import com.gomitolo.be.repositories.IOrderItemRepository;
import com.gomitolo.be.repositories.IOrdersRepository;
import com.gomitolo.be.repositories.IProductRepository;
import com.gomitolo.be.services.interfaces.IOrderItemServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderItemImpl implements IOrderItemServices{

	private final IOrderItemRepository oiR;

	@Override
	public List<OrderItemDTO> list() throws Exception {
		List<OrderItem> lCI = oiR.findAll();
		return OrderItemMap.buildOrderItemDTO(lCI);
	}
	
	@Override
	public List<OrderItemDTO> listByUser(Integer id) throws Exception {
		List<OrderItem> lCI = oiR.findByOrder_User_IdUser(id);
		return OrderItemMap.buildOrderItemDTO(lCI);
	}
	


}
