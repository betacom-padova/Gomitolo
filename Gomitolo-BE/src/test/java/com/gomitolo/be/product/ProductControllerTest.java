package com.gomitolo.be.product;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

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

import com.gomitolo.be.models.Product;
import com.gomitolo.be.models.ProductType;
import com.gomitolo.be.repositories.IProductRepository;
import com.gomitolo.be.repositories.IProductTypeRepository;
import com.gomitolo.be.utils.TestHelper;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductControllerTest {

    @Autowired
    private TestHelper helper;

    @Autowired
    private IProductRepository productR;

    @Autowired
    private IProductTypeRepository productTypeR;

    private ProductType foodType;
    private ProductType accessoryType;
    private Product p1;
    private Product p2;

    @BeforeEach
    void setUp() {
        productR.deleteAll();
        productTypeR.deleteAll();

        foodType = new ProductType();
        foodType.setDescription("FOOD");
        foodType = productTypeR.save(foodType);

        accessoryType = new ProductType();
        accessoryType.setDescription("ACCESSORY");
        accessoryType = productTypeR.save(accessoryType);

        p1 = new Product();
        p1.setCode("P001");
        p1.setName("Crocchette Salmone");
        p1.setDescription("Cibo secco");                  
        p1.setPrice(BigDecimal.valueOf(19.99));           
        p1.setProductType(foodType);
        p1 = productR.save(p1);

        p2 = new Product();
        p2.setCode("P002");
        p2.setName("Collare Cuoio");
        p2.setDescription("Accessorio");                  
        p2.setPrice(BigDecimal.valueOf(14.50));         
        p2.setProductType(accessoryType);
        p2 = productR.save(p2);
    }

    // ---------- LIST
    @Test
    @Order(1)
    public void listAllProducts() throws Exception {
        log.debug("case listAllProducts");
        helper.get("/rest/product/list")
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // ---------- LIST BY
    @Test
    @Order(2)
    public void listById() throws Exception {
        log.debug("case listById - id: {}", p1.getId());
        helper.get("/rest/product/listBy?id={id}", p1.getId())
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Crocchette Salmone"));
    }

    @Test
    @Order(3)
    public void listByIdNotFound() throws Exception {
        log.debug("case listByIdNotFound");
        helper.get("/rest/product/listBy?id=99999")          // id inesistente -> lista vuota
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @Order(4)
    public void listByNameCaseInsensitivePartial() throws Exception {
        log.debug("case listByNameCaseInsensitivePartial");
        helper.get("/rest/product/listBy?name=salmone")     // maiuscole ignorate e match parziale
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].code").value("P001"));
    }

    @Test
    @Order(5)
    public void listByBlankNameReturnsAll() throws Exception {
        log.debug("case listByBlankNameReturnsAll");
        helper.get("/rest/product/listBy?name=   ")        // nome vuoto/spazi -> filtro ignorato
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @Order(6)
    public void listByProductTypeId() throws Exception {
        log.debug("case listByProductTypeId - typeId: {}", accessoryType.getId());
        helper.get("/rest/product/listBy?productTypeId={typeId}", accessoryType.getId())
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Collare Cuoio"));
    }

    @Test
    @Order(7)
    public void listByCombinedFilters() throws Exception {
        log.debug("case listByCombinedFilters");
        helper.get("/rest/product/listBy?name=cuoio&productTypeId=" + accessoryType.getId())
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @Order(8)
    public void listByNoMatchReturnsEmptyList() throws Exception {
        log.debug("case listByNoMatchReturnsEmptyList");
        helper.get("/rest/product/listBy?name=inesistente") // nessun match -> lista vuota
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @Order(9)
    public void listByNoParamsReturnsAll() throws Exception {
        log.debug("case listByNoParamsReturnsAll");
        helper.get("/rest/product/listBy")                  // nessun parametro -> tutti i prodotti
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.length()").value(2));
    }
}