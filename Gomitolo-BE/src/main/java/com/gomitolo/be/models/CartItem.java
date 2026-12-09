package com.gomitolo.be.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name="cart_item",
		uniqueConstraints = {
				@UniqueConstraint(
						columnNames = {"id_cart", "id_product"}
				)
		}
)
@Getter
@Setter
public class CartItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@Column(name="id_cart", nullable=false)
	private Cart cart;

	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="id_product", nullable=false)
	private Product product;

	private Integer quantity;
	
	
	
}
