package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gomitolo.be.models.Product;

// Repository for Product entities using derived query methods
public interface IProductRepository extends JpaRepository<Product, Integer> {

    boolean existsByCodeIgnoreCase(String code);

    // Find all products linked to a given ProductType id
    List<Product> findByProductTypeId(Integer productTypeId);

    // Search by partial name (e.g. "croccantini", "tiragraffi")
    List<Product> findByNameContainingIgnoreCase(String name);

}