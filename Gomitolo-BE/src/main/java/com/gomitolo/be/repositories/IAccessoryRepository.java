package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.gomitolo.be.models.Accessory;

public interface IAccessoryRepository extends JpaRepository<Accessory, Integer> {
	Accessory findByCode(String code);

	// the actual query is in jpa-named-queries.properties, this just calls it by name
	@Query(name = "accessory.distinctMaterials")
	List<String> distinctMaterials();

	@Query(name = "accessory.distinctColors")
	List<String> distinctColors();
}
