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

}