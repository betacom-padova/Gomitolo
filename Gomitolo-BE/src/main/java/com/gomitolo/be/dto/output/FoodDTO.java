package com.gomitolo.be.dto.output;

import java.math.BigDecimal;
import java.time.LocalDate;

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
public class FoodDTO {

	private Integer id;
	private String name;
	private String description;
	private BigDecimal price;
	private String imageUrl;
	private String productType;

	private String foodType;
	private LocalDate expirationDate;
	private BigDecimal weight;
	private String brand;
	private String ageCategory;

}
