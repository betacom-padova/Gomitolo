package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.ProductReq;
import com.gomitolo.be.dto.output.ProductDTO;
import com.gomitolo.be.enums.AccessorySize;
import com.gomitolo.be.enums.AccessoryType;
import com.gomitolo.be.enums.AgeCategory;
import com.gomitolo.be.enums.FoodType;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.models.Product;

// Service contract for delegating base Product fields and reading/filtering products
public interface IProductServices {

    void create(Product p, ProductReq req, String productTypeDesc) throws GomitoloException;

    void update(Product p, ProductReq req) throws GomitoloException;

    ProductDTO getById(Integer id) throws GomitoloException;

    List<ProductDTO> list() throws GomitoloException;

    List<ProductDTO> listBy(
            Integer id,
            String name,
            Integer productTypeId) throws GomitoloException;
    
    List<ProductDTO> filter(
    	    		String name,
    	    		String code,
    	    		String productType,
    	    		AccessoryType accessoryType,
    	    		FoodType foodType,
    	    		String brand,
    	    		AgeCategory ageCategory,
    	    		AccessorySize size,
    	    		String material,
    	    		String color) throws GomitoloException;

}