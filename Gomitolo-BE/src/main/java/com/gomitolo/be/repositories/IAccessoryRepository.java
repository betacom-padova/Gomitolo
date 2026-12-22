package com.gomitolo.be.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.Accessory;

public interface IAccessoryRepository extends JpaRepository<Accessory, Integer> {
	Accessory findByCode(String code);
}
