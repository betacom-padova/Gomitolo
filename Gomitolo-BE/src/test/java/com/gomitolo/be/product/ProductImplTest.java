package com.gomitolo.be.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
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

import com.gomitolo.be.dto.input.ProductReq;
import com.gomitolo.be.dto.output.ProductDTO;
import com.gomitolo.be.enums.AccessorySize;
import com.gomitolo.be.enums.AccessoryType;
import com.gomitolo.be.enums.AgeCategory;
import com.gomitolo.be.enums.FoodType;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.models.Accessory;
import com.gomitolo.be.models.Food;
import com.gomitolo.be.models.Product;
import com.gomitolo.be.models.ProductType;
import com.gomitolo.be.repositories.IProductRepository;
import com.gomitolo.be.repositories.IProductTypeRepository;
import com.gomitolo.be.services.implementations.ProductImpl;
import com.gomitolo.be.utils.TestDataFactory;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductImplTest {

	@Autowired
	private ProductImpl productImpl;

	@Autowired
	private IProductRepository productR;

	@Autowired
	private IProductTypeRepository productTypeR;

	@Autowired
	private TestDataFactory testDataFactory;

	private ProductType foodType;
	private ProductType accessoryType;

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
	}

	private Product buildProduct(String code, String name, ProductType type) {

	    Product p;

	    if (type.getDescription().equalsIgnoreCase("FOOD")) {

	        Food food = new Food();

	        food.setFoodType(FoodType.DRY);
	        food.setExpirationDate(LocalDate.of(2027, 6, 30));
	        food.setWeight(new BigDecimal("1.5"));
	        food.setAgeCategory(AgeCategory.ADULT);

	        p = food;

	    } else if (type.getDescription().equalsIgnoreCase("ACCESSORY")) {

	        Accessory accessory = new Accessory();

	        accessory.setMaterial("acciaio");
	        accessory.setAccessoryType(AccessoryType.TOY);
	        accessory.setSize(AccessorySize.LARGE);
	        accessory.setColor("blue");

	        p = accessory;

	    } else {
	        throw new IllegalArgumentException("Tipo prodotto non valido");
	    }

	    p.setCode(code);
	    p.setName(name);
	    p.setDescription("Descrizione test");
	    p.setPrice(BigDecimal.TEN);
	    p.setImageUrl("https://example.com/img.png");
	    p.setProductType(type);

	    return p;
	}

	// ---------- CREATE
	@Test
	@Order(1)
	void createProductSuccess() throws GomitoloException {

	    ProductReq req = new ProductReq();
	    req.setCode("  p001  ");
	    req.setName("Crocchette Pollo");
	    req.setDescription("Alimento completo");
	    req.setPrice(BigDecimal.valueOf(15.50));
	    req.setImageUrl("https://example.com/p001.png");

	    Food food = new Food();
	    food.setFoodType(FoodType.DRY);
	    food.setExpirationDate(LocalDate.of(2027, 6, 30));
	    food.setWeight(new BigDecimal("1.5"));
	    food.setAgeCategory(AgeCategory.ADULT);

	    productImpl.create(food, req, "food");

	    Product product = productR.save(food);

	    assertEquals("p001", product.getCode());
	    assertEquals("Crocchette Pollo", product.getName());
	    assertEquals("Alimento completo", product.getDescription());
	    assertEquals(BigDecimal.valueOf(15.50), product.getPrice());
	    assertEquals("https://example.com/p001.png", product.getImageUrl());
	    assertEquals(foodType.getId(), product.getProductType().getId());
	}

	@Test
	@Order(2)
	void createProductNullCodeThrowsException() {
	    ProductReq req = new ProductReq();
	    req.setCode(null);

	    Product product = new Food();

	    GomitoloException ex = assertThrows(
	        GomitoloException.class,
	        () -> productImpl.create(product, req, "FOOD")
	    );

	    assertEquals("prod-no-code", ex.getMessage());
	}

	@Test
	@Order(3)
	void createProductBlankCodeThrowsException() {
	    ProductReq req = new ProductReq();
	    req.setCode("   ");

	    Product product = new Food();

	    GomitoloException ex = assertThrows(
	        GomitoloException.class,
	        () -> productImpl.create(product, req, "FOOD")
	    );

	    assertEquals("prod-no-code", ex.getMessage());
	}

	@Test
	@Order(4)
	void createProductDuplicateCodeThrowsException() throws Exception {

	    productR.save(buildProduct("DUP01", "Esistente", foodType));

	    ProductReq req = new ProductReq();
	    req.setCode("dup01");

	    Product next = new Food();

	    GomitoloException ex = assertThrows(
	        GomitoloException.class,
	        () -> productImpl.create(next, req, "FOOD")
	    );

	    assertEquals("prod-code-exists", ex.getMessage());
	}

	@Test
	@Order(5)
	void createProductTypeNotFoundThrowsException() {
	    ProductReq req = new ProductReq();
	    req.setCode("P002");

	    Product product = new Food();

	    GomitoloException ex = assertThrows(
	        GomitoloException.class,
	        () -> productImpl.create(product, req, "NON_ESISTE")
	    );

	    assertEquals("prod-type-ntfnd", ex.getMessage());
	}

	// ---------- UPDATE
	@Test
	@Order(6)
	void updateProductSuccess() throws GomitoloException {
		Product p = productR.save(buildProduct("OLD01", "Vecchio Nome", foodType));

		ProductReq req = new ProductReq();
		req.setCode("  NEW01  ");
		req.setName("Nuovo Nome");
		req.setDescription("Nuova desc");
		req.setPrice(BigDecimal.valueOf(22.00));
		req.setImageUrl("new.png");
		req.setProductTypeId(accessoryType.getId());

		productImpl.update(p, req);
		p = productR.save(p);

		assertEquals("NEW01", p.getCode());
		assertEquals("Nuovo Nome", p.getName());
		assertEquals("Nuova desc", p.getDescription());
		assertEquals(BigDecimal.valueOf(22.00), p.getPrice());
		assertEquals("new.png", p.getImageUrl());
		assertEquals(accessoryType.getId(), p.getProductType().getId());
	}

	@Test
	@Order(7)
	void updateProductSameCodeAndPartialFields() throws GomitoloException {
		Product p = productR.save(buildProduct("SAME01", "Nome Iniziale", foodType));

		ProductReq req = new ProductReq();
		req.setCode("same01"); // stesso codice (case-insensitive) -> sovrascrive con "same01"
		req.setName("Nome Aggiornato"); // altri campi null -> restano invariati

		productImpl.update(p, req);
		assertEquals("same01", p.getCode());
		assertEquals("Nome Aggiornato", p.getName());
		assertEquals("Descrizione test", p.getDescription());
	}

	@Test
	@Order(8)
	void updateProductDuplicateCodeThrowsException() {
		productR.save(buildProduct("C1", "Prodotto 1", foodType));
		Product p2 = productR.save(buildProduct("C2", "Prodotto 2", foodType));

		ProductReq req = new ProductReq();
		req.setCode("c1"); // codice già usato da altro prodotto

		GomitoloException ex = assertThrows(GomitoloException.class, () -> productImpl.update(p2, req));
		assertEquals("prod-code-exists", ex.getMessage());
	}

	@Test
	@Order(9)
	void updateProductTypeNotFoundThrowsException() {
		Product p = productR.save(buildProduct("C1", "Prodotto 1", foodType));

		ProductReq req = new ProductReq();
		req.setProductTypeId(99999); // productTypeId inesistente

		GomitoloException ex = assertThrows(GomitoloException.class, () -> productImpl.update(p, req));
		assertEquals("prod-type-ntfnd", ex.getMessage());
	}

	// ---------- GET BY ID / LIST / LIST BY
	@Test
	@Order(10)
	void getByIdSuccess() throws Exception {

	    Accessory accessory = testDataFactory.createAccessory();

	    ProductDTO dto = productImpl.getById(accessory.getId());

	    assertNotNull(dto);
	    assertEquals("Tiragraffi JUMBO", dto.getName());
	}

	@Test
	@Order(11)
	void getByIdNotFoundThrowsException() {
		GomitoloException ex = assertThrows(GomitoloException.class, () -> productImpl.getById(99999)); // id non
																										// presente ->
																										// eccezione
		assertEquals("prod-ntfnd", ex.getMessage());
	}

	@Test
	@Order(12)
	void listAndListByFilters() throws GomitoloException {
		Product p1 = productR.save(buildProduct("A1", "Crocchette Salmone", foodType));
		productR.save(buildProduct("A2", "Cuccia Morbida", accessoryType));

		assertEquals(2, productImpl.list().size()); // tutti i prodotti
		assertEquals(1, productImpl.listBy(p1.getId(), null, null).size());
		assertEquals(1, productImpl.listBy(null, "salmone", null).size());
		assertEquals(1, productImpl.listBy(null, null, accessoryType.getId()).size());
		assertEquals(2, productImpl.listBy(null, "", null).size());
		assertEquals(1, productImpl.listBy(null, "morbida", accessoryType.getId()).size());

		List<ProductDTO> empty = productImpl.listBy(null, "non-esistente", null);
		assertEquals(0, empty.size());
	}
	
	@Test
	@Order(13)
	void filterSuccessful() throws GomitoloException {
		productR.save(buildProduct("F-002", "Umido gusto tonno", foodType));
		List<ProductDTO> result = productImpl.filter("Umido gusto tonno",
				"F-002",
				foodType.getDescription(),
			    null,
			    null,
			    null,
			    null,
			    null,
			    null,
			    null);
		
		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals("Umido gusto tonno", result.get(0).getName());
	}

}