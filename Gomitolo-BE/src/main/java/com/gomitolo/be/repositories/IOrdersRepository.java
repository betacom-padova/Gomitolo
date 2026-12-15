package com.gomitolo.be.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.Orders;

public interface IOrdersRepository extends JpaRepository<Orders, Integer> {

	Optional<Orders> findByUser_IdUser(Integer userId);

}
