package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.FoodReq;
import com.gomitolo.be.dto.output.FoodDTO;

public interface IFoodServices {

    void create(FoodReq req) throws Exception;
    void update(FoodReq req) throws Exception;
    void delete(Integer id) throws Exception;

    List<FoodDTO> list() throws Exception;

    List<String> distinctBrands() throws Exception;

}
