package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.CartItem;

public interface ICartItemRepository extends JpaRepository<CartItem, Integer>{

	Boolean existCartProduct(Integer cartID, Integer prodID);
	List<CartItem> findByName(String name);
	List<CartItem> findByCart_Id(Integer id);
}
