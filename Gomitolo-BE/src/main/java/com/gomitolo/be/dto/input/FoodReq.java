package com.gomitolo.be.dto.input;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class FoodReq {

	@NotNull(groups = ValidationGroup.Update.class, message = "food-no-id")
	private Integer id;

	@NotNull(groups = ValidationGroup.Create.class, message = "food-no-name")
	@NotBlank(groups = ValidationGroup.Create.class, message = "food-no-name")
	private String name;

	@NotNull(groups = ValidationGroup.Create.class, message = "food-no-description")
	@NotBlank(groups = ValidationGroup.Create.class, message = "food-no-description")
	private String description;

	@NotNull(groups = ValidationGroup.Create.class, message = "food-no-price")
	private BigDecimal price;

	private String imageUrl;

	@NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "food-no-ptype")
	private Integer productTypeID;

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
