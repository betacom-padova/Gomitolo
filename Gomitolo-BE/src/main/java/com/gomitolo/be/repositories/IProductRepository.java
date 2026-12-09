package com.gomitolo.be.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
  
import com.gomitolo.be.models.Product;

public interface IProductRepository extends JpaRepository<Product, Integer> {
 
    // Cerca tutti i prodotti legati a un certo ProductType.id
    List<Product> findByProductTypeId(Integer productTypeId);

    // Cerca per nome parziale (es. "croccantini", "tiragraffi")
    List<Product> findByNameContainingIgnoreCase(String name);
}
