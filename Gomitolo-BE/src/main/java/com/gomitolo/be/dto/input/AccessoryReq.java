package com.gomitolo.be.dto.input;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AccessoryReq {

	@NotNull(groups = ValidationGroup.Update.class, message = "accessory-no-id")
	private Integer id;

	@NotNull(groups = ValidationGroup.Create.class, message = "accessory-no-name")
	@NotBlank(groups = ValidationGroup.Create.class, message = "accessory-no-name")
	private String name;

	@NotNull(groups = ValidationGroup.Create.class, message = "accessory-no-desc")
	@NotBlank(groups = ValidationGroup.Create.class, message = "accessory-no-desc")
	private String description;

	@NotNull(groups = ValidationGroup.Create.class, message = "accessory-no-price")
	private BigDecimal price;

	private String imageUrl;

	@NotNull(groups = {ValidationGroup.Create.class, ValidationGroup.Update.class}, message = "accessory-no-ptype")
	private Integer productTypeID;

	@NotNull(groups = ValidationGroup.Create.class, message = "accessory-no-mat")
	@NotBlank(groups = ValidationGroup.Create.class, message = "accessory-no-mat")
	private String material;

	@NotNull(groups = ValidationGroup.Create.class, message = "accessory-no-type")
	private String accessoryType;

	@NotNull(groups = ValidationGroup.Create.class, message = "accessory-no-size")
	private String size;

	private String color;

}
