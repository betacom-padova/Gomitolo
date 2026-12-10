package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.dto.output.ProductTypeDTO;

public interface IProductTypeServices {
    void create(ProductTypeReq req) throws Exception;
    void update(Integer id, ProductTypeReq req) throws Exception;
    void delete(Integer id) throws Exception;
    ProductTypeDTO getById(Integer id) throws Exception;
    List<ProductTypeDTO> list() throws Exception;
}