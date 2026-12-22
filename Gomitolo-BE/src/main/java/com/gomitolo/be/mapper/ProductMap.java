package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.ProductDTO;
import com.gomitolo.be.models.Accessory;
import com.gomitolo.be.models.Food;
import com.gomitolo.be.models.Product;

public class ProductMap {

	public static ProductDTO buildProductDTO(Product p) {
		if (p == null) {
			return null;
		}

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