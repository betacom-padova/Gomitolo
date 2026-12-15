package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.dto.output.ProductTypeDTO;
import com.gomitolo.be.exceptions.GomitoloException;

public interface IProductTypeServices {

    void create(ProductTypeReq req) throws GomitoloException;

    void update(Integer id, ProductTypeReq req) throws GomitoloException;

    void delete(Integer id) throws GomitoloException;

    ProductTypeDTO getById(Integer id) throws GomitoloException;

    List<ProductTypeDTO> list() throws GomitoloException;

}