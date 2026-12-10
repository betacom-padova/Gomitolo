package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;

import com.gomitolo.be.dto.input.OrdersReq;
import com.gomitolo.be.dto.output.CartDTO;
import com.gomitolo.be.repositories.IOrdersRepository;
import com.gomitolo.be.services.interfaces.IOrdersServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrdersImpl implements IOrdersServices {
	
	private final IOrdersRepository ordersR;
	
	@Override
	public void create(OrdersReq req) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void update(OrdersReq req) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void delete(OrdersReq req) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<CartDTO> list() {
		// TODO Auto-generated method stub
		return null;
	}

}
