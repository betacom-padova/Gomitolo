package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.OrderItem;

public interface IOrderItemRepository extends JpaRepository<OrderItem, Integer>{
	List<OrderItem> findByOrder_User_IdUser(Integer id);
	
}
