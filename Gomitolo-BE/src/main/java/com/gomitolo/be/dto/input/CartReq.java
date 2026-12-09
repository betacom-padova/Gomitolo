package com.gomitolo.be.dto.input;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class CartReq {

	@NotNull(groups = ValidationGroup.Update.class, message = "cart-no-id")
	private Integer id;
	
	@NotNull(groups = ValidationGroup.Create.class, message = "cart-no-user")
	private Integer userID;

}
