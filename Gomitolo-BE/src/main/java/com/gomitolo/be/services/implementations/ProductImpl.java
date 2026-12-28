package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.ProductReq;
import com.gomitolo.be.dto.output.ProductDTO;
import com.gomitolo.be.enums.AccessorySize;
import com.gomitolo.be.enums.AccessoryType;
import com.gomitolo.be.enums.AgeCategory;
import com.gomitolo.be.enums.FoodType;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.ProductMap;
import com.gomitolo.be.models.Product;
import com.gomitolo.be.models.ProductType;
import com.gomitolo.be.repositories.IProductRepository;
import com.gomitolo.be.repositories.IProductTypeRepository;
import com.gomitolo.be.services.interfaces.IProductServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// Handles shared Product creation/update delegation and in-memory filtering
@Slf4j
@RequiredArgsConstructor
@Service
public class ProductImpl implements IProductServices {

    private final IProductTypeRepository productTypeR;
    private final IProductRepository productR;

    @Transactional
    @Override
    public void create(Product p, ProductReq req, String productTypeDesc) throws GomitoloException {
        log.debug("Create base Product fields - req: {}, productTypeDesc: {}", req, productTypeDesc);

        // Validate mandatory unique product code
        if (req.getCode() == null || req.getCode().isBlank()) {
            throw new GomitoloException("prod-no-code");
        }
        if (productR.existsByCodeIgnoreCase(req.getCode().trim())) {
            throw new GomitoloException("prod-code-exists");
        }

        // Resolve ProductType by description (e.g. "FOOD" or "ACCESSORY")
        ProductType pt = productTypeR.findByDescriptionIgnoreCase(productTypeDesc)
                .orElseThrow(() -> new GomitoloException("prod-type-ntfnd"));

        p.setCode(req.getCode().trim());
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setPrice(req.getPrice());
        p.setImageUrl(req.getImageUrl());
        p.setProductType(pt);
    }

    @Transactional
    @Override
    public void update(Product p, ProductReq req) throws GomitoloException {
        log.debug("Update base Product fields - req: {}", req);

        if (req.getCode() != null && !req.getCode().isBlank()) {
            String trimmedCode = req.getCode().trim();
            if (!trimmedCode.equalsIgnoreCase(p.getCode()) && productR.existsByCodeIgnoreCase(trimmedCode)) {
                throw new GomitoloException("prod-code-exists");
            }
            p.setCode(trimmedCode);
        }
        if (req.getName() != null) {
            p.setName(req.getName());
        }
        if (req.getDescription() != null) {
            p.setDescription(req.getDescription());
        }
        if (req.getPrice() != null) {
            p.setPrice(req.getPrice());
        }
        if (req.getImageUrl() != null) {
            p.setImageUrl(req.getImageUrl());
        }
        if (req.getProductTypeId() != null) {
            ProductType pt = productTypeR.findById(req.getProductTypeId())
                    .orElseThrow(() -> new GomitoloException("prod-type-ntfnd"));
            p.setProductType(pt);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public ProductDTO getById(Integer id) throws GomitoloException {
        log.debug("Get product by id: {}", id);

        Product p = productR.findById(id)
                .orElseThrow(() -> new GomitoloException("prod-ntfnd"));
        return ProductMap.buildProductDTO(p);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ProductDTO> list() throws GomitoloException {
        log.debug("List all products");

        List<Product> lP = productR.findAll();
        return ProductMap.buildProductDTO(lP);
    }

    
    @Transactional(readOnly = true)
    @Override
    public List<ProductDTO> listBy(Integer id, String name, Integer productTypeId) throws GomitoloException {
        log.debug("List products by filters - id: {}, name: {}, productTypeId: {}", id, name, productTypeId);

        List<Product> filtered = productR.findAll().stream()
                .filter(p -> id == null || id.equals(p.getId()))
                .filter(p -> name == null || name.isBlank()
                        || (p.getName() != null && p.getName().toLowerCase().contains(name.trim().toLowerCase())))
                .filter(p -> productTypeId == null
                        || (p.getProductType() != null && productTypeId.equals(p.getProductType().getId())))
                .toList();

        return ProductMap.buildProductDTO(filtered);
    }

	// Converts the String query params to their enum type before delegating to the named query
	@Override
	public List<ProductDTO> filter(
		    String name,
		    String code,
		    String productType,
		    String accessoryType,
		    String foodType,
		    String brand,
		    String ageCategory,
		    String size,
		    String material,
		    String color
		) {
		    return ProductMap.buildProductDTO(
		        productR.filter(
		            name, code, productType,
		            accessoryType == null ? null : AccessoryType.valueOf(accessoryType.toUpperCase()),
		            foodType == null ? null : FoodType.valueOf(foodType.toUpperCase()),
		            brand,
		            ageCategory == null ? null : AgeCategory.valueOf(ageCategory.toUpperCase()),
		            size == null ? null : AccessorySize.valueOf(size.toUpperCase()),
		            material, color
		        )
		    );
		}

}