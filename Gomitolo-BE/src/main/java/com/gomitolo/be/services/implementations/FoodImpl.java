package com.gomitolo.be.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.FoodReq;
import com.gomitolo.be.dto.output.FoodDTO;
import com.gomitolo.be.enums.AgeCategory;
import com.gomitolo.be.enums.FoodType;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.mapper.FoodMap;
import com.gomitolo.be.models.Food;
// import com.gomitolo.be.models.ProductType; // ProductType lookup delegated to productS
import com.gomitolo.be.repositories.IFoodRepository;
// import com.gomitolo.be.repositories.IProductTypeRepository; // Replaced by IProductServices delegation
import com.gomitolo.be.services.interfaces.IFoodServices;
import com.gomitolo.be.services.interfaces.IProductServices; // Added base product service dependency

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class FoodImpl implements IFoodServices {

    private final IFoodRepository foodR;
    // private final IProductTypeRepository productTypeR; // Delegated to productS
    private final IProductServices productS; // Injected to delegate base Product fields

    @Transactional
    @Override
    public void create(FoodReq req) throws Exception {
        log.debug("create {}", req);

        Food f = new Food();
        // Delegated base Product fields and FOOD productType resolution to productS.create
        /*
        f.setName(req.getName());
        f.setDescription(req.getDescription());
        f.setPrice(req.getPrice());
        f.setImageUrl(req.getImageUrl());

        ProductType productType = productTypeR.findById(req.getProductTypeId())
                .orElseThrow(() -> new GomitoloException("ptype-ntfnd"));
        f.setProductType(productType);
        */
        productS.create(f, req, "FOOD");

        f.setFoodType(FoodType.valueOf(req.getFoodType().toUpperCase()));
        f.setExpirationDate(req.getExpirationDate());
        f.setWeight(req.getWeight());
        f.setBrand(req.getBrand());
        f.setAgeCategory(AgeCategory.valueOf(req.getAgeCategory().toUpperCase()));

        foodR.save(f);
    }

    @Transactional
    @Override
    public void update(FoodReq req) throws Exception {
        log.debug("update {}", req);

        Food f = foodR.findById(req.getId())
                .orElseThrow(() -> new GomitoloException("food-ntfnd"));

        // Delegated base Product field updates to productS.update
        /*
        if (req.getName() != null) f.setName(req.getName());
        if (req.getDescription() != null) f.setDescription(req.getDescription());
        if (req.getPrice() != null) f.setPrice(req.getPrice());
        if (req.getImageUrl() != null) f.setImageUrl(req.getImageUrl());
        if (req.getProductTypeId() != null) {
            ProductType productType = productTypeR.findById(req.getProductTypeId())
                    .orElseThrow(() -> new GomitoloException("ptype-ntfnd"));
            f.setProductType(productType);
        }
        */
        productS.update(f, req);

        if (req.getFoodType() != null) f.setFoodType(FoodType.valueOf(req.getFoodType().toUpperCase()));
        if (req.getExpirationDate() != null) f.setExpirationDate(req.getExpirationDate());
        if (req.getWeight() != null) f.setWeight(req.getWeight());
        if (req.getBrand() != null) f.setBrand(req.getBrand());
        if (req.getAgeCategory() != null) f.setAgeCategory(AgeCategory.valueOf(req.getAgeCategory().toUpperCase()));

        foodR.save(f);
    }

    @Override
    public void delete(Integer id) throws Exception {
        log.debug("delete {}", id);
        Food f = foodR.findById(id)
                .orElseThrow(() -> new GomitoloException("food-ntfnd"));

        foodR.delete(f);
    }

    @Override
    public List<FoodDTO> list() throws Exception {
        List<Food> lF = foodR.findAll();
        return FoodMap.buildFoodDTO(lF);
    }

    @Override
    public List<String> distinctBrands() throws Exception {
        return foodR.distinctBrands();
    }

}