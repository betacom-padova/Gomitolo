package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.CartItem;

public interface ICartItemRepository extends JpaRepository<CartItem, Integer>{

	Boolean existsByCart_IdAndProduct_Id(Integer cartID, Integer prodID);
	CartItem findByCart_IdAndProduct_Id(Integer cartID, Integer prodID);
	List<CartItem> findByCart_Id(Integer id);
	
}
