package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.AccessoryReq;
import com.gomitolo.be.dto.output.AccessoryDTO;
import com.gomitolo.be.enums.AccessorySize;
import com.gomitolo.be.enums.AccessoryType;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.AccessoryMap;
import com.gomitolo.be.models.Accessory;
// import com.gomitolo.be.models.ProductType; // ProductType lookup delegated to productS
import com.gomitolo.be.repositories.IAccessoryRepository;
// import com.gomitolo.be.repositories.IProductTypeRepository; // Replaced by IProductServices delegation
import com.gomitolo.be.services.interfaces.IAccessoryServices;
import com.gomitolo.be.services.interfaces.IProductServices; // Added base product service dependency

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class AccessoryImpl implements IAccessoryServices {

    private final IAccessoryRepository accessoryR;
    // private final IProductTypeRepository productTypeR; // Delegated to productS
    private final IProductServices productS; // Injected to delegate base Product fields

    @Transactional
    @Override
    public void create(AccessoryReq req) throws Exception {
        log.debug("create {}", req);

        Accessory a = new Accessory();
        // Delegated base Product fields and ACCESSORY productType resolution to productS.create
        /*
        a.setName(req.getName());
        a.setDescription(req.getDescription());
        a.setPrice(req.getPrice());
        a.setImageUrl(req.getImageUrl());

        ProductType productType = productTypeR.findById(req.getProductTypeId())
                .orElseThrow(() -> new GomitoloException("ptype-ntfnd"));
        a.setProductType(productType);
        */
        productS.create(a, req, "ACCESSORY");

        a.setMaterial(req.getMaterial());
        a.setAccessoryType(AccessoryType.valueOf(req.getAccessoryType().toUpperCase()));
        a.setSize(AccessorySize.valueOf(req.getSize().toUpperCase()));
        a.setColor(req.getColor());

        accessoryR.save(a);
    }

    @Transactional
    @Override
    public void update(AccessoryReq req) throws Exception {
        log.debug("update {}", req);

        Accessory a = accessoryR.findById(req.getId())
                .orElseThrow(() -> new GomitoloException("accessory-ntfnd"));

        // Delegated base Product field updates to productS.update
        /*
        if (req.getName() != null) a.setName(req.getName());
        if (req.getDescription() != null) a.setDescription(req.getDescription());
        if (req.getPrice() != null) a.setPrice(req.getPrice());
        if (req.getImageUrl() != null) a.setImageUrl(req.getImageUrl());
        if (req.getProductTypeId() != null) {
            ProductType productType = productTypeR.findById(req.getProductTypeId())
                    .orElseThrow(() -> new GomitoloException("ptype-ntfnd"));
            a.setProductType(productType);
        }
        */
        productS.update(a, req);

        if (req.getMaterial() != null) a.setMaterial(req.getMaterial());
        if (req.getAccessoryType() != null) a.setAccessoryType(AccessoryType.valueOf(req.getAccessoryType().toUpperCase()));
        if (req.getSize() != null) a.setSize(AccessorySize.valueOf(req.getSize().toUpperCase()));
        if (req.getColor() != null) a.setColor(req.getColor());

        accessoryR.save(a);
    }

    @Override
    public void delete(Integer id) throws Exception {
        log.debug("delete {}", id);
        Accessory a = accessoryR.findById(id)
                .orElseThrow(() -> new GomitoloException("accessory-ntfnd"));

        accessoryR.delete(a);
    }

    @Override
    public List<AccessoryDTO> list() throws Exception {
        List<Accessory> lA = accessoryR.findAll();
        return AccessoryMap.buildAccessoryDTO(lA);
    }

    // for the "Materiale"/"Colore" filter dropdowns, see jpa-named-queries.properties
    @Override
    public List<String> distinctMaterials() throws Exception {
        return accessoryR.distinctMaterials();
    }

    @Override
    public List<String> distinctColors() throws Exception {
        return accessoryR.distinctColors();
    }

}