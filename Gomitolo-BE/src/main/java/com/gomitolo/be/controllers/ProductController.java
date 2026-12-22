package com.gomitolo.be.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gomitolo.be.dto.output.ProductDTO;
import com.gomitolo.be.enums.AccessorySize;
import com.gomitolo.be.enums.AccessoryType;
import com.gomitolo.be.enums.AgeCategory;
import com.gomitolo.be.enums.FoodType;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.services.interfaces.IProductServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/product")
public class ProductController {

    private final IProductServices prodS;

    @GetMapping("/list")
    public ResponseEntity<Object> list() throws GomitoloException {
        log.info("list products");
        return ResponseEntity.ok(prodS.list());
    }

    @GetMapping("/listBy")
    public ResponseEntity<Object> listBy(
            @RequestParam(required = false) Integer id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer productTypeId) throws GomitoloException {
        log.info("listBy products - id: {}, name: {}, productTypeId: {}", id, name, productTypeId);
        return ResponseEntity.ok(prodS.listBy(id, name, productTypeId));
    }
    
    // single endpoint used by the shop page for both the cibo and accessori tabs
    // every param is optional, null means the query just skips that check
    @GetMapping("/filter")
    public List<ProductDTO> filter(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String code,
        @RequestParam(required = false) String productType,
        @RequestParam(required = false) AccessoryType accessoryType,
        @RequestParam(required = false) FoodType foodType,
        @RequestParam(required = false) String brand,
        @RequestParam(required = false) AgeCategory ageCategory,
        @RequestParam(required = false) AccessorySize size,
        @RequestParam(required = false) String material,
        @RequestParam(required = false) String color
    ) {
        return prodS.filter(
            name, code, productType, accessoryType,
            foodType, brand, ageCategory, size, material, color
        );
    }

}