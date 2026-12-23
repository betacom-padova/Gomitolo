package com.gomitolo.be.mapper;


import lombok.extern.slf4j.Slf4j;

import java.util.List;

import com.gomitolo.be.dto.output.ProductDTO;
import com.gomitolo.be.models.Accessory;
import com.gomitolo.be.models.Food;
import com.gomitolo.be.models.Product;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProductMap {

	public static ProductDTO buildProductDTO(Product p) {
		if (p == null) {
			return null;
		}
		log.debug("Product class: {}", p.getClass().getName());
	    log.debug("Is Food: {}", p instanceof Food);
	    log.debug("Is Accessory: {}", p instanceof Accessory);

		if (p instanceof Food) {
			return FoodMap.buildFoodDTO((Food) p);
		}

		if (p instanceof Accessory) {
			return AccessoryMap.buildAccessoryDTO((Accessory) p);
		}

		return null;
	}

	public static List<ProductDTO> buildProductDTO(List<Product> l) {
		return l.stream().map(ProductMap::buildProductDTO).toList();
	}
	

}