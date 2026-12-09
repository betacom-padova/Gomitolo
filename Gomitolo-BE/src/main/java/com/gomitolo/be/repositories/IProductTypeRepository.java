package com.gomitolo.be.repositories;
 
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
 
import com.gomitolo.be.models.ProductType;
 
public interface IProductTypeRepository extends JpaRepository<ProductType, Integer> {

    Optional<ProductType> findByDescriptionIgnoreCase(String description);
}