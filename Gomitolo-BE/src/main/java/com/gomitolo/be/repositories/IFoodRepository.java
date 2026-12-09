package com.gomitolo.be.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.Food;

public interface IFoodRepository extends JpaRepository<Food, Integer> {

}
