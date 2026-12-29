package com.gomitolo.be.models;

import com.gomitolo.be.enums.UserRole;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_user")
	private Integer idUser;

	@Column(nullable = false, unique = true, length = 150)
	private String email;

	@Column(nullable = false, length = 255)
	private String password;

	@Column(nullable = false, unique = true, length = 50)
	private String username;

	@Column(name = "phone_number", unique = true, length = 20)
	private String phoneNumber;

	@OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private Cart cart;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserRole role = UserRole.CUSTOMER;

	// ==============================
	// SECURITY AND CONCURRENCY
	// ==============================

	// Version used to invalidate previously issued JWT tokens
	@Column(name = "token_version", nullable = false)
	private Integer tokenVersion = 0;

	// Optimistic locking version managed automatically by JPA
	@Version
	@Column(name = "version", nullable = false)
	private Long version;
}
