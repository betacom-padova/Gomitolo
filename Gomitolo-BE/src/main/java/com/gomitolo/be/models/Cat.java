package com.gomitolo.be.models;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cat")
@Getter
@Setter
@NoArgsConstructor
public class Cat {


	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer idCat;
	
	@Column(nullable = false, length = 100)
	private String name;
	
	@Column
	private LocalDate birthYear;
	
	@Column(nullable = false)
	private Boolean gender;
	
	@Column
	private Integer shelterEntryYear;
	
	@Column(nullable = false)
	private Boolean sterilized = false;
	
	@Column(length = 500)
	private String imageUrl;
	
	@Column(columnDefinition = "TEXT")
	private String description;
	
	@Column(nullable = false)
	private Boolean adopted = false;

	@OneToMany(mappedBy = "cat")
	private List<Adoption> adoptions;
	
}
