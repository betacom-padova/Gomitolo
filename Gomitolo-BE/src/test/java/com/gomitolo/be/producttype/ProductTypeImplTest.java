package com.gomitolo.be.producttype;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.dto.output.ProductTypeDTO;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.models.Product;
import com.gomitolo.be.models.ProductType;
import com.gomitolo.be.repositories.IProductRepository;
import com.gomitolo.be.repositories.IProductTypeRepository;
import com.gomitolo.be.services.implementations.ProductTypeImpl;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductTypeImplTest {

    @Autowired
    private ProductTypeImpl productTypeImpl;

    @Autowired
    private IProductTypeRepository productTypeR;

    @Autowired
    private IProductRepository productR;

    @BeforeEach
    void setUp() {
        productR.deleteAll();
        productTypeR.deleteAll();
    }

    private ProductTypeReq req(String description) {
        ProductTypeReq r = new ProductTypeReq();
        r.setDescription(description);
        return r;
    }

    // ---------- CREATE
    @Test
    @Order(1)
    void createSuccess() throws GomitoloException {
        productTypeImpl.create(req("  FOOD  "));           // trim + salvataggio

        List<ProductTypeDTO> all = productTypeImpl.list();
        assertEquals(1, all.size());
        assertEquals("FOOD", all.get(0).getDescription());
    }

    @Test
    @Order(2)
    void createDuplicateThrowsException() throws GomitoloException {
        productTypeImpl.create(req("FOOD"));

        GomitoloException ex = assertThrows(GomitoloException.class,
                () -> productTypeImpl.create(req("food"))); // maiuscole ignorate
        assertEquals("prod-type-exists", ex.getMessage());
    }

    // ---------- UPDATE
    @Test
    @Order(3)
    void updateSuccess() throws GomitoloException {
        ProductType pt1 = new ProductType();
        pt1.setDescription("FOOD");
        pt1 = productTypeR.save(pt1);

        productTypeImpl.update(pt1.getId(), req("  FOOD_UPDATED  "));
        assertEquals("FOOD_UPDATED", productTypeImpl.getById(pt1.getId()).getDescription());
    }

    @Test
    @Order(4)
    void updateBlankDescriptionKeepsOldValue() throws GomitoloException {
        ProductType pt = new ProductType();
        pt.setDescription("FOOD");
        pt = productTypeR.save(pt);

        productTypeImpl.update(pt.getId(), req("   "));    // descrizione vuota -> non sovrascrive
        assertEquals("FOOD", productTypeImpl.getById(pt.getId()).getDescription());
    }

    @Test
    @Order(5)
    void updateNotFoundThrowsException() {
        GomitoloException notFoundEx = assertThrows(GomitoloException.class,
                () -> productTypeImpl.update(99999, req("ANY"))); // id inesistente
        assertEquals("prod-type-ntfnd", notFoundEx.getMessage());
    }

    @Test
    @Order(6)
    void updateDuplicateThrowsException() throws GomitoloException {
        ProductType pt1 = new ProductType();
        pt1.setDescription("FOOD");
        pt1 = productTypeR.save(pt1);

        ProductType pt2 = new ProductType();
        pt2.setDescription("ACCESSORY");
        pt2 = productTypeR.save(pt2);

        Integer pt2Id = pt2.getId();
        GomitoloException duplicateEx = assertThrows(GomitoloException.class,
                () -> productTypeImpl.update(pt2Id, req("food"))); // duplicato su altro record
        assertEquals("prod-type-exists", duplicateEx.getMessage());
    }

    // ---------- DELETE
    @Test
    @Order(7)
    void deleteInUseThrowsException() throws GomitoloException {
        ProductType pt = new ProductType();
        pt.setDescription("TOY");
        pt = productTypeR.save(pt);

        Product p = new Product();
        p.setCode("T001");
        p.setName("Pallina");
        p.setDescription("Gioco per cani");             
        p.setPrice(BigDecimal.TEN);                       // campo obbligatorio su DB
        p.setProductType(pt);
        productR.save(p);

        Integer ptId = pt.getId();
        GomitoloException inUseEx = assertThrows(GomitoloException.class,
                () -> productTypeImpl.delete(ptId));      // tipo collegato a un prodotto
        assertEquals("prod-type-in-use", inUseEx.getMessage());
    }

    @Test
    @Order(8)
    void deleteSuccessAndThenNotFound() throws GomitoloException {
        ProductType pt = new ProductType();
        pt.setDescription("TOY");
        pt = productTypeR.save(pt);

        Integer ptId = pt.getId();
        productTypeImpl.delete(ptId);
        assertEquals(0, productTypeImpl.list().size());

        GomitoloException notFoundEx = assertThrows(GomitoloException.class,
                () -> productTypeImpl.delete(ptId));      // già eliminato
        assertEquals("prod-type-ntfnd", notFoundEx.getMessage());
    }

    // ---------- GET BY ID
    @Test
    @Order(9)
    void getByIdNotFoundThrowsException() {
        GomitoloException ex = assertThrows(GomitoloException.class,
                () -> productTypeImpl.getById(99999));
        assertEquals("prod-type-ntfnd", ex.getMessage());
    }
}