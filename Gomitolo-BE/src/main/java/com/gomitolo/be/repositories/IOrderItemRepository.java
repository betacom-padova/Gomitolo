package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.OrderItem;

public interface IOrderItemRepository extends JpaRepository<OrderItem, Integer>{
	Boolean existsByOrders_IdAndProduct_Id(Integer orderID, Integer prodID);
	List<OrderItem> listByName(String name);
	List<OrderItem> listByUser(Integer id);
	List<OrderItem> findByOrder_Id(Integer id);
	
}
