package com.gomitolo.be.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.dto.input.ValidationGroup;
import com.gomitolo.be.dto.output.ResponseDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.services.interfaces.IProductTypeServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/rest/productType")
public class ProductTypeController {

    private final IProductTypeServices prodTypeS;

    @PostMapping("/create")
    public ResponseEntity<ResponseDTO> create(
            @Validated(ValidationGroup.Create.class)
            @RequestBody ProductTypeReq req) throws GomitoloException {

        prodTypeS.create(req);
        return ResponseEntity.ok(ResponseDTO.builder()
                .msg("create successful")
                .build());
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<ResponseDTO> update(
            @PathVariable Integer id,
            @Validated(ValidationGroup.Update.class)
            @RequestBody ProductTypeReq req) throws GomitoloException {

        prodTypeS.update(id, req);
        return ResponseEntity.ok(ResponseDTO.builder()
                .msg("update successful")
                .build());
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ResponseDTO> delete(@PathVariable Integer id) throws GomitoloException {

        prodTypeS.delete(id);
        return ResponseEntity.ok(ResponseDTO.builder()
                .msg("delete successful")
                .build());
    }

    @GetMapping("/list")
    public ResponseEntity<Object> list() throws GomitoloException {
        return ResponseEntity.ok(prodTypeS.list());
    }

}