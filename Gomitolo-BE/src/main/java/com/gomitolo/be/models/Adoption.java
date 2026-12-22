package com.gomitolo.be.models;

import com.gomitolo.be.enums.AdoptionStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "adoption")
@Getter
@Setter
@NoArgsConstructor
public class Adoption {
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer idAdoption;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_user", nullable = false)
	private User user;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_cat", nullable = false)
	private Cat cat;
	
	@Column(nullable = false, length = 100)
	private String applicantFirstName;
	
	@Column(nullable = false, length = 100)
	private String applicantLastName;
	
	@Column(nullable = false, length = 150)
	private String applicantEmail;
	
	@Column(nullable = false, length = 20)
	private String applicantPhoneNumber;
	
	@Column(length = 500)
	private String message;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AdoptionStatus requestStatus = AdoptionStatus.SUBMITTED;


}

