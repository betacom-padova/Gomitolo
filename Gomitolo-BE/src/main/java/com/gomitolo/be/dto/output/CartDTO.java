package com.gomitolo.be.dto.output;

import java.util.List;

import com.gomitolo.be.models.CartItem;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class CartDTO {

	private Integer id;
	private List<CartItemDTO> items;

}
