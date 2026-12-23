package com.gomitolo.be.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.gomitolo.be.models.Food;

public interface IFoodRepository extends JpaRepository<Food, Integer> {
	Food findByCode(String code);

	@Query(name = "food.distinctBrands")
	List<String> distinctBrands();
}
