package com.gomitolo.be.mapper;

import java.util.List;

import com.gomitolo.be.dto.output.AccessoryDTO;
import com.gomitolo.be.models.Accessory;

public class AccessoryMap {

    public static AccessoryDTO buildAccessoryDTO(Accessory a) {
        if (a == null)
            return null;
        return AccessoryDTO.builder()
                .id(a.getId())
                .code(a.getCode()) // aggiunto code per codice prodotto
                .name(a.getName())
                .description(a.getDescription())
                .price(a.getPrice())
                .imageUrl(a.getImageUrl())
                .productType(ProductTypeMap.buildProductTypeDTO(a.getProductType()))
                .material(a.getMaterial())
                .accessoryType(a.getAccessoryType().toString())
                .size(a.getSize().toString())
                .color(a.getColor())
                .build();
    }

    public static List<AccessoryDTO> buildAccessoryDTO(List<Accessory> l) {
        return l.stream().map(AccessoryMap::buildAccessoryDTO).toList();
    }
}
