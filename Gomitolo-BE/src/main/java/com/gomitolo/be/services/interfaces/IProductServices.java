package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.ProductReq;
import com.gomitolo.be.dto.output.ProductDTO;
import com.gomitolo.be.exceptions.GomitoloException;

public interface IProductServices {
    void create(ProductReq req) throws GomitoloException;
    void update(Integer id, ProductReq req) throws GomitoloException;
    ProductDTO getById(Integer id) throws GomitoloException;
    List<ProductDTO> list() throws GomitoloException;
    List<ProductDTO> listBy(
            Integer id,
            String name,
            Integer productTypeId) throws GomitoloException;
}