package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.dto.output.ProductTypeDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.ProductTypeMap;
import com.gomitolo.be.models.ProductType;
import com.gomitolo.be.repositories.IProductRepository;
import com.gomitolo.be.repositories.IProductTypeRepository;
import com.gomitolo.be.services.interfaces.IProductTypeServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class ProductTypeImpl implements IProductTypeServices {

    private final IProductTypeRepository productTypeR;
    private final IProductRepository productR;

    @Transactional
    @Override
    public void create(ProductTypeReq req) throws GomitoloException {
        log.debug("Create ProductType: {}", req);

        // Check duplicate description case-insensitively
        if (req.getDescription() != null
                && productTypeR.findByDescriptionIgnoreCase(req.getDescription().trim()).isPresent()) {
            throw new GomitoloException("prod-type-exists");
        }

        ProductType pt = new ProductType();
        pt.setDescription(req.getDescription().trim());

        productTypeR.save(pt);
    }

    @Transactional
    @Override
    public void update(Integer id, ProductTypeReq req) throws GomitoloException {
        log.debug("Update ProductType id: {} - req: {}", id, req);

        ProductType pt = productTypeR.findById(id)
                .orElseThrow(() -> new GomitoloException("prod-type-ntfnd"));

        if (req.getDescription() != null && !req.getDescription().isBlank()) {
            String newDesc = req.getDescription().trim();
            var existing = productTypeR.findByDescriptionIgnoreCase(newDesc);
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                throw new GomitoloException("prod-type-exists");
            }
            pt.setDescription(newDesc);
        }

        productTypeR.save(pt);
    }

    @Transactional
    @Override
    public void delete(Integer id) throws GomitoloException {
        log.debug("Delete ProductType id: {}", id);

        ProductType pt = productTypeR.findById(id)
                .orElseThrow(() -> new GomitoloException("prod-type-ntfnd"));

        // Prevent deleting a category referenced by existing products
        if (!productR.findByProductTypeId(id).isEmpty()) {
            throw new GomitoloException("prod-type-in-use");
        }

        productTypeR.delete(pt);
    }

    @Override
    public ProductTypeDTO getById(Integer id) throws GomitoloException {
        log.debug("Get ProductType by id: {}", id);

        ProductType pt = productTypeR.findById(id)
                .orElseThrow(() -> new GomitoloException("prod-type-ntfnd"));
        return ProductTypeMap.buildProductTypeDTO(pt);
    }

    @Override
    public List<ProductTypeDTO> list() throws GomitoloException {
        log.debug("List ProductTypes");

        List<ProductType> lPt = productTypeR.findAll();
        return ProductTypeMap.buildProductTypeDTO(lPt);
    }

}