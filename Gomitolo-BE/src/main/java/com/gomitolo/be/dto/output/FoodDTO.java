package com.gomitolo.be.dto.output;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

// DTO di output per Food che estende ProductDTO
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder
@JsonPropertyOrder({"id", "code", "name", "description", "price", "imageUrl", "productType",
        "foodType", "expirationDate", "weight", "brand", "ageCategory"}) //aggiunto code per codice prodotto
public class FoodDTO extends ProductDTO {

    private String foodType;
    private LocalDate expirationDate;
    private BigDecimal weight;
    private String brand;
    private String ageCategory;

}