package com.gomitolo.be.services.interfaces;

import java.util.List;

import com.gomitolo.be.dto.input.AccessoryReq;
import com.gomitolo.be.dto.output.AccessoryDTO;

public interface IAccessoryServices {

    void create(AccessoryReq req) throws Exception;
    void update(AccessoryReq req) throws Exception;
    void delete(Integer id) throws Exception;

    List<AccessoryDTO> list() throws Exception;

    List<String> distinctMaterials() throws Exception;

    List<String> distinctColors() throws Exception;

}
