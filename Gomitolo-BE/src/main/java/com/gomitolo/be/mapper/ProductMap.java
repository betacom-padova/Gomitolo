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

        // Prima controlliamo le sottoclassi
        if (p instanceof Food food) {
            return FoodMap.buildFoodDTO(food);
        }

        if (p instanceof Accessory accessory) {
            return AccessoryMap.buildAccessoryDTO(accessory);
        }

        // Fallback per eventuali prodotti generici
        return ProductDTO.builder()
                .id(p.getId())
                .code(p.getCode())
                .name(p.getName())
                .description(p.getDescription())
                .price(p.getPrice())
                .imageUrl(p.getImageUrl())
                .productType(ProductTypeMap.buildProductTypeDTO(p.getProductType()))
                .build();
    }

    public static List<ProductDTO> buildProductDTO(List<Product> l) {
        return l.stream()
                .map(ProductMap::buildProductDTO)
                .toList();
    }

}