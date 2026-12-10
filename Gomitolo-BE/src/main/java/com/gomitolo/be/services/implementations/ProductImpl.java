package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.ProductReq;
import com.gomitolo.be.dto.output.ProductDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.ProductMap;
import com.gomitolo.be.models.Product;
import com.gomitolo.be.models.ProductType;
import com.gomitolo.be.repositories.IProductRepository;
import com.gomitolo.be.repositories.IProductTypeRepository;
import com.gomitolo.be.services.interfaces.IProductServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class ProductImpl implements IProductServices {

    private final IProductTypeRepository productTypeR;
    private final IProductRepository productR;

    @Transactional
    @Override
    public void create(ProductReq req) throws GomitoloException {
        log.debug("Create Product: {}", req);

        ProductType pt = productTypeR.findById(req.getProductTypeId())
                .orElseThrow(() -> new GomitoloException("prod-type-ntfnd"));

        Product p = new Product();
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setPrice(req.getPrice());
        p.setImageUrl(req.getImageUrl());
        p.setProductType(pt);

        productR.save(p);
    }

    @Transactional
    @Override
    public void update(Integer id, ProductReq req) throws GomitoloException {
        log.debug("Update Product id: {} - req: {}", id, req);

        Product p = productR.findById(id)
                .orElseThrow(() -> new GomitoloException("prod-ntfnd"));

        if (req.getName() != null)
            p.setName(req.getName());
        if (req.getDescription() != null)
            p.setDescription(req.getDescription());
        if (req.getPrice() != null)
            p.setPrice(req.getPrice());
        if (req.getImageUrl() != null)
            p.setImageUrl(req.getImageUrl());
        if (req.getProductTypeId() != null) {
            ProductType pt = productTypeR.findById(req.getProductTypeId())
                    .orElseThrow(() -> new GomitoloException("prod-type-ntfnd"));
            p.setProductType(pt);
        }

        productR.save(p);
    }

    @Override
    public ProductDTO getById(Integer id) throws GomitoloException {
        log.debug("Get Product by id: {}", id);

        Product p = productR.findById(id)
                .orElseThrow(() -> new GomitoloException("prod-ntfnd"));
        return ProductMap.buildProductDTO(p);
    }

    @Override
    public List<ProductDTO> list() throws GomitoloException {
        log.debug("List Products");

        List<Product> lP = productR.findAll();
        return ProductMap.buildProductDTO(lP);
    }

    @Override
    public List<ProductDTO> listBy(
            Integer id,
            String name,
            Integer productTypeId) throws GomitoloException {
        log.debug("List Products by filters - id: {}, name: {}, productTypeId: {}", id, name, productTypeId);

        List<Product> lP;

        if (id != null) {
            Product p = productR.findById(id)
                    .orElseThrow(() -> new GomitoloException("prod-ntfnd"));
            lP = List.of(p);
        } else if (productTypeId != null) {
            lP = productR.findByProductTypeId(productTypeId);
        } else if (name != null && !name.isBlank()) {
            lP = productR.findByNameContainingIgnoreCase(name);
        } else {
            lP = productR.findAll();
        }

        return ProductMap.buildProductDTO(lP);
    }
}