package com.gomitolo.be.accessory;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.gomitolo.be.controllers.AccessoryController;
import com.gomitolo.be.dto.input.AccessoryReq;
import com.gomitolo.be.dto.input.ProductTypeReq;
import com.gomitolo.be.utils.TestHelper;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
// Food e Accessory condividono la tabella Product (ereditarietà JOINED):
// senza ripulire il contesto, gli id dei Product create da un'altra classe di test
// restano nel database H2 e sfalsano gli id attesi qui (es. id=1 non è più il primo Accessory creato).
@DirtiesContext(classMode = ClassMode.AFTER_CLASS)
public class AccessoryControllerTest {

	@Autowired
	private MockMvc mock;
	@Autowired
	private AccessoryController accessoryC;
	@Autowired
	private TestHelper helper;

	// PRODUCT TYPE NECESSARIO PRIMA DI CREARE UN ACCESSORY
	@Test
	@Order(1)
	public void createProductTypeAccessory() throws Exception {
		ProductTypeReq req = new ProductTypeReq();
		req.setDescription("ACCESSORY");

		log.debug("case createProductTypeAccessory: {}", req);

		helper.post("/rest/productType/create", req).andExpect(status().is2xxSuccessful());
	}

	// TEST ACCESSORY_CREATE
	@Test
	@Order(2)
	public void createAccessoryMissingMaterial() throws Exception {
		AccessoryReq req = new AccessoryReq();
		req.setCode("A001");
		req.setName("Tiragraffi");
		req.setDescription("Tiragraffi a torre");
		req.setPrice(new BigDecimal("24.99"));
		req.setAccessoryType("SCRATCHING_POST");
		req.setSize("MEDIUM");
		req.setColor("blue");

		log.debug("case createAccessoryMissingMaterial: {}", req);

		helper.post("/rest/accessory/create", req).andExpect(status().is4xxClientError());
	}

	@Test
	@Order(3)
	public void createAccessory() throws Exception {
		AccessoryReq req = new AccessoryReq();
		req.setCode("A002");
		req.setName("Tiragraffi");
		req.setDescription("Tiragraffi a torre");
		req.setPrice(new BigDecimal("24.99"));
		req.setMaterial("sisal");
		req.setAccessoryType("SCRATCHING_POST");
		req.setSize("MEDIUM");
		req.setColor("blue");

		log.debug("case createAccessory: {}", req);

		helper.post("/rest/accessory/create", req).andExpect(status().is2xxSuccessful());
	}

	@Test
	@Order(4)
	public void createAccessoryCodeExists() throws Exception {
		AccessoryReq req = new AccessoryReq();
		req.setCode("A002");
		req.setName("Collare");
		req.setDescription("Collare regolabile");
		req.setPrice(new BigDecimal("6.50"));
		req.setMaterial("nylon");
		req.setAccessoryType("COLLAR");
		req.setSize("SMALL");

		log.debug("case createAccessoryCodeExists: {}", req);

		helper.post("/rest/accessory/create", req).andExpect(status().is4xxClientError());
	}

	// TEST ACCESSORY_UPDATE
	@Test
	@Order(5)
	public void updateAccessoryNotExists() throws Exception {
		AccessoryReq req = new AccessoryReq();
		req.setId(99);
		req.setName("Non esiste");

		log.debug("case updateAccessoryNotExists: {}", req);

		helper.patch("/rest/accessory/update", req).andExpect(status().is4xxClientError());
	}

	@Test
	@Order(6)
	public void updateAccessory() throws Exception {
		AccessoryReq req = new AccessoryReq();
		req.setId(1);
		req.setName("Tiragraffi XL");

		log.debug("case updateAccessory: {}", req);

		helper.patch("/rest/accessory/update", req).andExpect(status().is2xxSuccessful());
	}

	// ACCESSORY_LIST
	@Test
	@Order(7)
	public void list() throws Exception {

		log.debug("case list():");

		helper.get("/rest/accessory/list").andExpect(status().is2xxSuccessful());
	}

	@Test
	@Order(8)
	public void materials() throws Exception {

		log.debug("case materials():");

		helper.get("/rest/accessory/materials").andExpect(status().isOk()).andExpect(jsonPath("$", hasItem("sisal")));
	}

	@Test
	@Order(9)
	public void colors() throws Exception {

		log.debug("case colors():");

		helper.get("/rest/accessory/colors").andExpect(status().isOk()).andExpect(jsonPath("$", hasItem("blue")));
	}

	// DELETE
	@Test
	@Order(10)
	public void deleteIdNotExists() throws Exception {
		helper.delete("/rest/accessory/delete/{id}", 99).andExpect(status().is4xxClientError());
	}

	@Test
	@Order(11)
	public void delete() throws Exception {
		helper.delete("/rest/accessory/delete/{id}", 1).andExpect(status().is2xxSuccessful());
	}

}
