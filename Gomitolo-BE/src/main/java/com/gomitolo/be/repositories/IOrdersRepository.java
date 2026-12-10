package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.Orders;

public interface IOrdersRepository extends JpaRepository<Orders, Integer> {

	List<Orders> findByUser_IdUser(Integer userId);

}
