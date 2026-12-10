package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.dto.output.ProductTypeDTO;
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
    public void create(ProductTypeReq req) throws Exception {
        log.debug("Create ProductType: {}", req);

        ProductType pt = new ProductType();
        pt.setDescription(req.getDescription());

        productTypeR.save(pt);
    }

    @Transactional
    @Override
    public void update(Integer id, ProductTypeReq req) throws Exception {
        log.debug("Update ProductType id: {} - req: {}", id, req);

        ProductType pt = productTypeR.findById(id)
                .orElseThrow(() -> new Exception("product-type-ntfnd"));

        if (req.getDescription() != null)
            pt.setDescription(req.getDescription());

        productTypeR.save(pt);
    }

    @Transactional
    @Override
    public void delete(Integer id) throws Exception {
        log.debug("Delete ProductType id: {}", id);

        ProductType pt = productTypeR.findById(id)
                .orElseThrow(() -> new Exception("product-type-ntfnd"));

        if (productR.existsByProductType_Id(id)) {
            throw new Exception("product-type-in-use");
        }

        productTypeR.delete(pt);
    }

    @Override
    public ProductTypeDTO getById(Integer id) throws Exception {
        log.debug("Get ProductType by id: {}", id);

        ProductType pt = productTypeR.findById(id)
                .orElseThrow(() -> new Exception("product-type-ntfnd"));
        return ProductTypeMap.buildProductTypeDTO(pt);
    }

    @Override
    public List<ProductTypeDTO> list() throws Exception {
        log.debug("List ProductTypes");

        List<ProductType> lPt = productTypeR.findAll();
        return ProductTypeMap.buildProductTypeDTO(lPt);
    }
}