package com.gomitolo.be.dto.input;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class OrdersReq {

	@NotNull(groups = ValidationGroup.Update.class, message = "order-no-id")
	private Integer id;
	
	@NotNull(groups = ValidationGroup.Create.class, message = "order-no-user")
	private Integer userID;
	
	@NotNull(groups = ValidationGroup.Create.class, message = "order-no-status")
	private String status;
	
	@NotNull(groups = ValidationGroup.Create.class, message = "order-no-paymethod")
	private String paymentMethod;
	
	@NotNull(groups = ValidationGroup.Create.class, message = "order-no-address")
	private String shippingAddress;
}
