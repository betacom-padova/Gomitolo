package com.gomitolo.be.dto.output;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder
@JsonPropertyOrder({"id", "code", "name", "description", "price", "imageUrl", "productType",
        "material", "accessoryType", "size", "color"}) //aggiunto code per codice prodotto
public class AccessoryDTO extends ProductDTO {

    private String material;
    private String accessoryType;
    private String size;
    private String color;

}