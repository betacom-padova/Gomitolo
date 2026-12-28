package com.gomitolo.be.producttype;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.dto.output.ProductTypeDTO;
import com.gomitolo.be.services.interfaces.IProductTypeServices;
import com.gomitolo.be.utils.TestHelper;

import lombok.extern.slf4j.Slf4j;
import static org.hamcrest.Matchers.hasItem;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@Transactional   // rollback dopo ogni test: indipendenti e senza @Order
public class ProductTypeControllerTest {

    @Autowired
    private TestHelper helper;

    @Autowired
    private IProductTypeServices typeS;

    // ---------- supporto
    private ProductTypeReq req(String description) {
        ProductTypeReq r = new ProductTypeReq();
        r.setDescription(description);
        return r;
    }

    // crea un tipo via service e ne restituisce l'id
    private Integer creaTipo(String description) throws Exception {
        typeS.create(req(description));
        return typeS.list().stream()
                .filter(t -> t.getDescription().equalsIgnoreCase(description))
                .map(ProductTypeDTO::getId)
                .findFirst()
                .orElseThrow();
    }

    // ---------- CREATE
    @Test
    public void create() throws Exception {
        helper.post("/rest/productType/create", req("FOOD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("create successful"));
    }

    @Test
    public void createDuplicate() throws Exception {
        creaTipo("FOOD");
        helper.post("/rest/productType/create", req("food"))   // maiuscole ignorate
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("prod-type-exists"));
    }

   

    // ---------- LIST
    @Test
    public void listEmpty() throws Exception {
        helper.get("/rest/productType/list")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    public void list() throws Exception {

        creaTipo("FOOD");
        creaTipo("ACCESSORY");

        helper.get("/rest/productType/list")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].description")
                        .value(hasItem("FOOD")))
                .andExpect(jsonPath("$[*].description")
                        .value(hasItem("ACCESSORY")));
    }

    // ---------- UPDATE (PATCH /update/{id})
    @Test
    public void update() throws Exception {
        Integer id = creaTipo("FOOD");
        ProductTypeReq r = req("CIBO");
        r.setId(id);

        helper.patch("/rest/productType/update/" + id, r)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("update successful"));

        helper.get("/rest/productType/list")
                .andExpect(jsonPath("$[0].description").value("CIBO"));
    }

    @Test
    public void updateNotFound() throws Exception {
        ProductTypeReq r = req("ACCESSORY");
        r.setId(999);
        helper.patch("/rest/productType/update/999", r)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("prod-type-ntfnd"));
    }

    @Test
    public void updateDuplicate() throws Exception {
        creaTipo("FOOD");
        Integer id = creaTipo("ACCESSORY");
        ProductTypeReq r = req("food");
        r.setId(id);

        helper.patch("/rest/productType/update/" + id, r)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("prod-type-exists"));
    }

    @Test
    public void updateWithoutId() throws Exception {
        Integer id = creaTipo("FOOD");
        helper.patch("/rest/productType/update/" + id, req("CIBO"))   // manca l'id nel body
                .andExpect(status().isBadRequest());
    }

    // ---------- DELETE
    @Test
    public void delete() throws Exception {
        Integer id = creaTipo("FOOD");

        helper.delete("/rest/productType/delete/{id}", id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("delete successful"));

        helper.get("/rest/productType/list")
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    public void deleteNotFound() throws Exception {
        helper.delete("/rest/productType/delete/{id}", 999)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("prod-type-ntfnd"));
    }
}