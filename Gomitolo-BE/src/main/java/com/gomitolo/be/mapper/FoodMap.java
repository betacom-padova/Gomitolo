package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.FoodDTO;
import com.gomitolo.be.models.Food;

public class FoodMap {

    public static FoodDTO buildFoodDTO(Food f) {
        if (f == null)
            return null;
        return FoodDTO.builder()
                .id(f.getId())
                .code(f.getCode()) // aggiunto code per codice prodotto
                .name(f.getName())
                .description(f.getDescription())
                .price(f.getPrice())
                .imageUrl(f.getImageUrl())
                .productType(ProductTypeMap.buildProductTypeDTO(f.getProductType()))
                .foodType(f.getFoodType().toString())
                .expirationDate(f.getExpirationDate())
                .weight(f.getWeight())
                .brand(f.getBrand())
                .ageCategory(f.getAgeCategory().toString())
                .build();
    }

    public static List<FoodDTO> buildFoodDTO(List<Food> l) {
        return l.stream().map(FoodMap::buildFoodDTO).toList();
    }
}
