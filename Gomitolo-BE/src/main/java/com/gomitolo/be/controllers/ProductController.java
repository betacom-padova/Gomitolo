package com.gomitolo.be.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public ResponseEntity<Object> filter(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String code,
        @RequestParam(required = false) String productType,
        @RequestParam(required = false) String accessoryType,
        @RequestParam(required = false) String foodType,
        @RequestParam(required = false) String brand,
        @RequestParam(required = false) String ageCategory,
        @RequestParam(required = false) String size,
        @RequestParam(required = false) String material,
        @RequestParam(required = false) String color
    ) {
        return ResponseEntity.ok(prodS.filter(
            name, code, productType, accessoryType,
            foodType, brand, ageCategory, size, material, color
        ));
    }

}