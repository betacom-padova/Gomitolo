package com.gomitolo.be.dto.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CartItemDTO {
	
	private Integer id;
	
	private Integer cartID;

	private ProductDTO product;

	private Integer quantity;
	
}
