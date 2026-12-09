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
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderItemDTO {

	private Integer id;

	private Integer orderID;

	private Integer productID;

	private Integer quantity;

	private BigDecimal unitPrice;

	private String productName;
}
