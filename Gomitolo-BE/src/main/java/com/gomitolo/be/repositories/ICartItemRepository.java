package com.gomitolo.be.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.CartItem;

public interface ICartItemRepository extends JpaRepository<CartItem, Integer>{

}
