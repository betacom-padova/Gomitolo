package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.OrderItem;

public interface IOrderItemRepository extends JpaRepository<OrderItem, Integer>{
	Boolean existsByOrder_IdAndProduct_Id(Integer orderID, Integer prodID);
	List<OrderItem> findByOrder_User_IdUser(Integer id);
	List<OrderItem> findByOrder_Id(Integer id);
	
}
