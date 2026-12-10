package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.ProductTypeDTO;
import com.gomitolo.be.models.ProductType;

public class ProductTypeMap {

    public static ProductTypeDTO buildProductTypeDTO(ProductType t) {
        if (t == null)
            return null;
        return ProductTypeDTO.builder()
                .id(t.getId())
                .description(t.getDescription())
                .build();
    }

    public static List<ProductTypeDTO> buildProductTypeDTO(List<ProductType> l) {
        return l.stream()
                .map(t -> ProductTypeMap.buildProductTypeDTO(t))
                .toList();
    }
}