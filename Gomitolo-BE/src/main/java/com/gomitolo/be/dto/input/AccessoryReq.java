package com.gomitolo.be.dto.input;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.validation.constraints.NotBlank;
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
		"material", "accessoryType", "size", "color"})
public class AccessoryReq extends ProductReq {

	@NotNull(groups = ValidationGroup.Create.class, message = "accessory-no-mat")
	@NotBlank(groups = ValidationGroup.Create.class, message = "accessory-no-mat")
	private String material;

	@NotNull(groups = ValidationGroup.Create.class, message = "accessory-no-type")
	private String accessoryType;

	@NotNull(groups = ValidationGroup.Create.class, message = "accessory-no-size")
	private String size;

	private String color;

}
