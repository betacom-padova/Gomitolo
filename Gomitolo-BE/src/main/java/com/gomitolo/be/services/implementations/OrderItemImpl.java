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
	private final IOrdersRepository oR;
	private final IProductRepository pR;
	

	@Override
	public void create(OrderItemReq req) throws Exception {
		log.debug("create {}", req);
		OrderItem ci = new OrderItem();
		Integer orderID = req.getOrderID();
		Integer prodID = req.getProductID();
		Orders order = oR.findById(orderID)
				.orElseThrow(()->new GomitoloException("cart-no-id"));
		Product prod = pR.findById(prodID)
				.orElseThrow(()-> new GomitoloException("product-no-id"));
		
		if(oiR.existsByOrders_IdAndProduct_Id(orderID, prodID)) {
			throw new GomitoloException("item-already-exists");
		}
		ci.setOrder(order);
		ci.setProduct(prod);
		ci.setQuantity(req.getQuantity());
		ci.setUnitPrice(req.getUnitPrice());
		ci.setProductName(req.getProductName());
		oiR.save(ci);
	}

	@Override
	public void update(OrderItemReq req) throws Exception {
		log.debug("update {}", req);
		OrderItem ci = oiR.findById(req.getId())
				.orElseThrow(()->new GomitoloException("item-no-id"));
		if(req.getQuantity() <= 0) new GomitoloException("item-invalid-quantity");
		ci.setQuantity(req.getQuantity());
		oiR.save(ci);
	}

	@Override
	public void delete(Integer orderItemID) throws Exception {
		log.debug("delete {}", orderItemID);
		OrderItem oi = oiR.findById(orderItemID)
				.orElseThrow(() -> new GomitoloException("item-no-id"));
		oiR.delete(oi);
	}

	@Override
	public List<OrderItemDTO> list() throws Exception {
		List<OrderItem> lCI = oiR.findAll();
		return OrderItemMap.buildOrderItemDTO(lCI);
	}
	
	@Override
	public List<OrderItemDTO> listByUser(Integer id) throws Exception {
		List<OrderItem> lCI = oiR.listByUser(id);
		return OrderItemMap.buildOrderItemDTO(lCI);
	}
	

	@Override
	public List<OrderItemDTO> listByName(String name) throws Exception {
		List<OrderItem> lCI = oiR.listByName(name);
		return OrderItemMap.buildOrderItemDTO(lCI);
	}

}
