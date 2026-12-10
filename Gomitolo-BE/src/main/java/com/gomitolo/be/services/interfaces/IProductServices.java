package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.ProductReq;
import com.gomitolo.be.dto.output.ProductDTO;

public interface IProductServices {
    void create(ProductReq req) throws Exception;
    void update(Integer id, ProductReq req) throws Exception;
    ProductDTO getById(Integer id) throws Exception;
    List<ProductDTO> list() throws Exception;
}