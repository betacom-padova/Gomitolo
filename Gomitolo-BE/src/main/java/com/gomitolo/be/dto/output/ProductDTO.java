package com.gomitolo.be.dto.output;

import java.math.BigDecimal;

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
@JsonPropertyOrder({"id", "code", "name", "description", "price", "imageUrl", "productType"})
public class ProductDTO {

    private Integer id;
    private String code;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private ProductTypeDTO productType;

}