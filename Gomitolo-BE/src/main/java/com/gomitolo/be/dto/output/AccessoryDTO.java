package com.gomitolo.be.dto.output;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class AccessoryDTO {

	private Integer id;
	private String name;
	private String description;
	private BigDecimal price;
	private String imageUrl;
	private String productType;

	private String material;
	private String accessoryType;
	private String size;
	private String color;

}
