package com.gomitolo.be.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.Food;

public interface IFoodRepository extends JpaRepository<Food, Integer> {
	Food findByCode(String code);
}
