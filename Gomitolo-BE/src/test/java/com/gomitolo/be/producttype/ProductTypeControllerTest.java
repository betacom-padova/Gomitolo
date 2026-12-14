package com.gomitolo.be.producttype;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;

import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.utils.TestHelper;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductTypeControllerTest {

    @Autowired
    private TestHelper helper;

    private ProductTypeReq req(String description) {
        ProductTypeReq r = new ProductTypeReq();
        r.setDescription(description);
        return r;
    }

    // ---------- CREATE
    @Test
    @Order(1)
    public void createProductType() throws Exception {
        helper.post("/rest/productType/create", req("FOOD"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.msg").value("create successful"));
    }

    @Test
    @Order(2)
    public void createDuplicate() throws Exception {
        helper.post("/rest/productType/create", req("food"))   // maiuscole ignorate
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.msg").exists());
    }

    @Test
    @Order(3)
    public void createWithoutDescription() throws Exception {
        helper.post("/rest/productType/create", req(null))     // blocca la validazione
                .andExpect(status().is4xxClientError());
    }

    // ---------- LIST
    @Test
    @Order(4)
    public void list() throws Exception {
        helper.get("/rest/productType/list")
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.length()").value(1));
    }

    // ---------- UPDATE (PATCH /update/{id})
    @Test
    @Order(5)
    public void updateNotFound() throws Exception {
        ProductTypeReq r = req("ACCESSORY");
        r.setId(999);
        helper.patch("/rest/productType/update/999", r)
                .andExpect(status().is4xxClientError());
    }

    @Test
    @Order(6)
    public void update() throws Exception {
        ProductTypeReq r = req("FOOD2");
        r.setId(1);
        helper.patch("/rest/productType/update/1", r)
                .andExpect(status().is2xxSuccessful());
    }

    // ---------- DELETE
    @Test
    @Order(7)
    public void deleteNotFound() throws Exception {
        helper.delete("/rest/productType/delete/{id}", 999)
                .andExpect(status().is4xxClientError());
    }

    @Test
    @Order(8)
    public void delete() throws Exception {
        helper.delete("/rest/productType/delete/{id}", 1)
                .andExpect(status().is2xxSuccessful());
    }
}