package com.gomitolo.be.dto.input;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class OrderItemReq {

	@NotNull(groups = ValidationGroup.Update.class , message = "item-no-id" )
	private Integer id;

	@NotNull(groups = ValidationGroup.Create.class , message = "order-no-id" )	
	private Integer orderID;

	@NotNull(groups = ValidationGroup.Create.class , message = "product-no-id" )	
	private Integer productID;

	@NotNull(groups = ValidationGroup.Create.class , message = "item-no-quantity" )
	@Positive (groups = {ValidationGroup.Create.class, ValidationGroup.Update.class} ,message = "item-invalid-quantity")
	private Integer quantity;

	@NotNull(groups = ValidationGroup.Create.class , message = "cartItem-no-price" )
	@Positive (groups = {ValidationGroup.Create.class, ValidationGroup.Update.class} ,message = "item-invalid-price")
	private BigDecimal unitPrice;

	@NotNull(groups = ValidationGroup.Create.class , message = "cartItem-no-name" )
	private String productName;
}
