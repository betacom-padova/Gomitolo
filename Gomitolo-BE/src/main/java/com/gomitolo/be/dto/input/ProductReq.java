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

// DTO di input base per prodotti e sottoclassi
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder
@JsonPropertyOrder({"id", "code", "name", "description", "price", "imageUrl", "productTypeId"})
public class ProductReq {

    @NotNull(groups = ValidationGroup.Update.class, message = "prod-no-id")
    private Integer id;

    // Obbligatorio in creazione; opzionale in aggiornamento parziale
    @NotNull(groups = ValidationGroup.Create.class, message = "prod-no-code")
    @NotBlank(groups = ValidationGroup.Create.class, message = "prod-no-code")
    private String code;

    @NotNull(groups = ValidationGroup.Create.class, message = "prod-no-name")
    @NotBlank(groups = ValidationGroup.Create.class, message = "prod-no-name")
    private String name;

   
    private String description;

    @NotNull(groups = ValidationGroup.Create.class, message = "prod-no-price")
    @PositiveOrZero(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "prod-price-invalid")
    private BigDecimal price;

    private String imageUrl;

    // Impostato automaticamente dal service in base alla tipologia in creazione; opzionale in update
    private Integer productTypeId;

}