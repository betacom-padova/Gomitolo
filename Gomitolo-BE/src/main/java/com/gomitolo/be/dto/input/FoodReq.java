package com.gomitolo.be.dto.input;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.validation.constraints.NotNull;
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
@JsonPropertyOrder({"id", "name", "description", "price", "imageUrl", "productTypeId",
		"foodType", "expirationDate", "weight", "brand", "ageCategory"})
public class FoodReq extends ProductReq {

	@NotNull(groups = ValidationGroup.Create.class, message = "food-no-foodType")
	private String foodType;

	@NotNull(groups = ValidationGroup.Create.class, message = "food-no-expDate")
	private LocalDate expirationDate;

	@NotNull(groups = ValidationGroup.Create.class, message = "food-no-weight")
	private BigDecimal weight;

	private String brand;

	@NotNull(groups = ValidationGroup.Create.class, message = "food-no-ageCategory")
	private String ageCategory;

}
