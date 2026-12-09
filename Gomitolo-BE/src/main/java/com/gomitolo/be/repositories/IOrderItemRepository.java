package com.gomitolo.be.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.OrderItem;

public interface IOrderItemRepository extends JpaRepository<OrderItem, Integer>{

}
