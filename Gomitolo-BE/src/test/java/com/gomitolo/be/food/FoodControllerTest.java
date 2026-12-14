package com.gomitolo.be.food;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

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

import com.gomitolo.be.controllers.FoodController;
import com.gomitolo.be.dto.input.FoodReq;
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
// restano nel database H2 e sfalsano gli id attesi qui (es. id=1 non è più il primo Food creato).
@DirtiesContext(classMode = ClassMode.AFTER_CLASS)
public class FoodControllerTest {

	@Autowired
	private MockMvc mock;
	@Autowired
	private FoodController foodC;
	@Autowired
	private TestHelper helper;

	//PRODUCT TYPE NECESSARIO PRIMA DI CREARE UN FOOD
	@Test
	@Order(1)
	public void createProductTypeFood() throws Exception{
		ProductTypeReq req = new ProductTypeReq();
		req.setDescription("FOOD");

		log.debug("case createProductTypeFood: {}", req);

		helper.post("/rest/productType/create", req).andExpect(status().is2xxSuccessful());
	}

	//TEST FOOD_CREATE
	@Test
	@Order(2)
	public void createFoodMissingFoodType() throws Exception{
		FoodReq req = new FoodReq();
		req.setCode("F001");
		req.setName("Crocchette pollo");
		req.setDescription("Crocchette per gatti adulti");
		req.setPrice(new BigDecimal("9.99"));
		req.setExpirationDate(LocalDate.now().plusMonths(6));
		req.setWeight(new BigDecimal("1.5"));
		req.setAgeCategory("ADULT");
		// manca foodType: obbligatorio in creazione

		log.debug("case createFoodMissingFoodType: {}", req);

		helper.post("/rest/food/create", req).andExpect(status().is4xxClientError());
	}

	@Test
	@Order(3)
	public void createFood() throws Exception{
		FoodReq req = new FoodReq();
		req.setCode("F001");
		req.setName("Crocchette pollo");
		req.setDescription("Crocchette per gatti adulti");
		req.setPrice(new BigDecimal("9.99"));
		req.setFoodType("DRY");
		req.setExpirationDate(LocalDate.now().plusMonths(6));
		req.setWeight(new BigDecimal("1.5"));
		req.setAgeCategory("ADULT");

		log.debug("case createFood: {}", req);

		helper.post("/rest/food/create", req).andExpect(status().is2xxSuccessful());
	}

	@Test
	@Order(4)
	public void createFoodCodeExists() throws Exception{
		FoodReq req = new FoodReq();
		req.setCode("F001");
		req.setName("Crocchette manzo");
		req.setDescription("Crocchette per gatti adulti");
		req.setPrice(new BigDecimal("8.50"));
		req.setFoodType("WET");
		req.setExpirationDate(LocalDate.now().plusMonths(3));
		req.setWeight(new BigDecimal("0.8"));
		req.setAgeCategory("KITTEN");

		log.debug("case createFoodCodeExists: {}", req);

		helper.post("/rest/food/create", req).andExpect(status().is4xxClientError());
	}

	//TEST FOOD_UPDATE
	@Test
	@Order(5)
	public void updateFoodNotExists() throws Exception{
		FoodReq req = new FoodReq();
		req.setId(99);
		req.setName("Non esiste");

		log.debug("case updateFoodNotExists: {}", req);

		helper.patch("/rest/food/update", req).andExpect(status().is4xxClientError());
	}

	@Test
	@Order(6)
	public void updateFood() throws Exception{
		FoodReq req = new FoodReq();
		req.setId(1);
		req.setName("Crocchette pollo e riso");

		log.debug("case updateFood: {}", req);

		helper.patch("/rest/food/update", req).andExpect(status().is2xxSuccessful());
	}

	//FOOD_LIST
	@Test
	@Order(7)
	public void list() throws Exception{

		log.debug("case list():");

		helper.get("/rest/food/list").andExpect(status().is2xxSuccessful());
	}

	//DELETE
	@Test
	@Order(8)
	public void deleteIdNotExists() throws Exception{

		log.debug("case deleteIdNotExists():");

		helper.delete("/rest/food/delete/{id}", 99).andExpect(status().is4xxClientError());
	}

	@Test
	@Order(9)
	public void delete() throws Exception{

		log.debug("case delete():");

		helper.delete("/rest/food/delete/{id}", 1).andExpect(status().is2xxSuccessful());
	}

}
