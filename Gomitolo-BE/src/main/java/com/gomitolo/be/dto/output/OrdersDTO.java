package com.gomitolo.be.dto.output;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.gomitolo.be.models.User;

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
public class OrdersDTO {

	private Integer id;
	private User user;
	private LocalDateTime createdAt;
	private String status;
	private BigDecimal total;
	private String paymentMethod;
	private String shippingAddress;
}
