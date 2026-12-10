package com.gomitolo.be.dto.input;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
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
@JsonPropertyOrder({"id", "name", "description", "price", "imageUrl", "productTypeId"})
public class ProductReq {

    @NotNull(groups = ValidationGroup.Update.class, message = "prod-no-id")
    private Integer id;

    @NotBlank(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "prod-no-name")
    private String name;

    @NotBlank(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "prod-no-description")
    private String description;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "prod-no-price")
    @PositiveOrZero(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "prod-price-invalid")
    private BigDecimal price;

    private String imageUrl;

    @NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "prod-no-type-id")
    private Integer productTypeId;
}