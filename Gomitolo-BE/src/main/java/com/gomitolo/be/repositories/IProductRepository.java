package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gomitolo.be.enums.AccessorySize;
import com.gomitolo.be.enums.AccessoryType;
import com.gomitolo.be.enums.AgeCategory;
import com.gomitolo.be.enums.FoodType;
import com.gomitolo.be.models.Product;

// Repository for Product entities using derived query methods
public interface IProductRepository extends JpaRepository<Product, Integer> {

    boolean existsByCodeIgnoreCase(String code);

    // Find all products linked to a given ProductType id
    List<Product> findByProductTypeId(Integer productTypeId);

    // Search by partial name (es: "croccantini", "tiragraffi")
    List<Product> findByNameContainingIgnoreCase(String name);
    
    // Shop search: every param is optional, null means "don't filter on this field"
    @Query(name="product.filter")
    List<Product> filter(
        @Param("name") String name,
        @Param("code") String code,
        @Param("productType") String productType,
        @Param("accessoryType") AccessoryType accessoryType,
        @Param("foodType") FoodType foodType,
        @Param("brand") String brand,
        @Param("ageCategory") AgeCategory ageCategory,
        @Param("size") AccessorySize size,
        @Param("material") String material,
        @Param("color") String color
    );

}