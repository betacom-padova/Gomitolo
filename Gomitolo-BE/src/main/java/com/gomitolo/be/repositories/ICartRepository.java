package com.gomitolo.be.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.Cart;

public interface ICartRepository extends JpaRepository<Cart, Integer> {

	Optional<Cart> findByUser_IdUser(Integer userId);
	boolean existsById(Integer cartID);
	Optional<Cart> findByUser_Username(String username);
}
