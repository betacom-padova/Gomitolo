package com.gomitolo.be.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.Orders;

public interface IOrdersRepository extends JpaRepository<Orders, Integer> {

}
