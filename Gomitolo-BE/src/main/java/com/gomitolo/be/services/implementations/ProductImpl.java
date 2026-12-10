package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.ProductReq;
import com.gomitolo.be.dto.output.ProductDTO;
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
    public void create(ProductReq req) throws Exception {
        log.debug("Create Product: {}", req);

        ProductType pt = productTypeR.findById(req.getIdProductType())
                .orElseThrow(() -> new Exception("product-type-ntfnd"));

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
    public void update(Integer id, ProductReq req) throws Exception {
        log.debug("Update Product id: {} - req: {}", id, req);

        Product p = productR.findById(id)
                .orElseThrow(() -> new Exception("product-ntfnd"));

        if (req.getName() != null)
            p.setName(req.getName());
        if (req.getDescription() != null)
            p.setDescription(req.getDescription());
        if (req.getPrice() != null)
            p.setPrice(req.getPrice());
        if (req.getImageUrl() != null)
            p.setImageUrl(req.getImageUrl());
        if (req.getIdProductType() != null) {
            ProductType pt = productTypeR.findById(req.getIdProductType())
                    .orElseThrow(() -> new Exception("product-type-ntfnd"));
            p.setProductType(pt);
        }

        productR.save(p);
    }

    @Override
    public ProductDTO getById(Integer id) throws Exception {
        log.debug("Get Product by id: {}", id);

        Product p = productR.findById(id)
                .orElseThrow(() -> new Exception("product-ntfnd"));
        return ProductMap.buildProductDTO(p);
    }

    @Override
    public List<ProductDTO> list() throws Exception {
        log.debug("List Products");

        List<Product> lP = productR.findAll();
        return ProductMap.buildProductDTO(lP);
    }
}