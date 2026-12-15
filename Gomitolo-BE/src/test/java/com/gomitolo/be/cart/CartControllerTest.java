package com.gomitolo.be.cart;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.context.ActiveProfiles;

import com.gomitolo.be.dto.input.CartItemReq;
import com.gomitolo.be.models.Cart;
import com.gomitolo.be.models.Food;
import com.gomitolo.be.models.User;
import com.gomitolo.be.utils.TestDataFactory;
import com.gomitolo.be.utils.TestHelper;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(Lifecycle.PER_CLASS)  // i campi in @BeforeAll restano disponibili
@DirtiesContext(classMode = ClassMode.AFTER_CLASS)
public class CartControllerTest {

	@Autowired
	private TestHelper helper;
	@Autowired
	private TestDataFactory factory;

	private Cart cart;
	private Food food;

	@BeforeAll
	void setUp() throws Exception {
		User user = factory.createUser();
		cart = factory.findCartByUser(user);
		food = factory.createProduct();
	}

	private CartItemReq req(Integer cartID, Integer productID, Integer quantity) {
		CartItemReq req = new CartItemReq();
		req.setCartID(cartID);
		req.setProductID(productID);
		req.setQuantity(quantity);
		return req;
	}

	// SHOW CART

	@Test
	@Order(1)
	public void showCartEmpty() throws Exception {

		log.debug("case showCartEmpty:");

		helper.get("/rest/cart/showCart?cartID=" + cart.getId())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	@Order(2)
	public void showCartNotExists() throws Exception {

		log.debug("case showCartNotExists:");

		helper.get("/rest/cart/showCart?cartID=999999")
				.andExpect(status().is4xxClientError())
				.andExpect(jsonPath("$.msg").value("cart-no-id"));
	}

	@Test
	@Order(3)
	public void showCartWithoutId() throws Exception {

		log.debug("case showCartWithoutId:");

		helper.get("/rest/cart/showCart").andExpect(status().is4xxClientError());
	}

	// UPDATE ITEM

	@Test
	@Order(4)
	public void updateItemAddsNewProduct() throws Exception {

		log.debug("case updateItemAddsNewProduct:");

		helper.patch("/rest/cart/updateItem", req(cart.getId(), food.getId(), 2))
				.andExpect(status().is2xxSuccessful());

		helper.get("/rest/cart/showCart?cartID=" + cart.getId())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].cartID").value(cart.getId()))
				.andExpect(jsonPath("$[0].productID").value(food.getId()))
				.andExpect(jsonPath("$[0].quantity").value(2));
	}

	@Test
	@Order(5)
	public void updateItemExistingProductReplacesQuantity() throws Exception {

		log.debug("case updateItemExistingProductReplacesQuantity:");

		helper.patch("/rest/cart/updateItem", req(cart.getId(), food.getId(), 5))
				.andExpect(status().is2xxSuccessful());

		// la quantità viene sostituita (non sommata) e non nasce una seconda riga
		helper.get("/rest/cart/showCart?cartID=" + cart.getId())
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].quantity").value(5));
	}

	@Test
	@Order(6)
	public void updateItemQuantityZero() throws Exception {

		log.debug("case updateItemQuantityZero:");

		helper.patch("/rest/cart/updateItem", req(cart.getId(), food.getId(), 0))
				.andExpect(status().is4xxClientError())
				.andExpect(jsonPath("$.msg").value("item-invalid-quantity"));

		// la quantità resta quella del test precedente
		helper.get("/rest/cart/showCart?cartID=" + cart.getId())
				.andExpect(jsonPath("$[0].quantity").value(5));
	}

	@Test
	@Order(7)
	public void updateItemQuantityNegative() throws Exception {

		log.debug("case updateItemQuantityNegative:");

		helper.patch("/rest/cart/updateItem", req(cart.getId(), food.getId(), -3))
				.andExpect(status().is4xxClientError())
				.andExpect(jsonPath("$.msg").value("item-invalid-quantity"));
	}

	@Test
	@Order(8)
	public void updateItemCartNotExists() throws Exception {

		log.debug("case updateItemCartNotExists:");

		helper.patch("/rest/cart/updateItem", req(999999, food.getId(), 1))
				.andExpect(status().is4xxClientError());
	}

	@Test
	@Order(9)
	public void updateItemProductNotExists() throws Exception {

		log.debug("case updateItemProductNotExists:");

		helper.patch("/rest/cart/updateItem", req(cart.getId(), 999999, 1))
				.andExpect(status().is4xxClientError());
	}

	@Test
	@Order(10)
	public void updateItemMissingIds() throws Exception {

		log.debug("case updateItemMissingIds:");

		// solo la quantità, senza cartID e productID
		helper.patch("/rest/cart/updateItem", req(null, null, 2))
				.andExpect(status().is4xxClientError());
	}

	@Test
	@Order(30)
	public void updateItemMissingQuantity() throws Exception {

		log.debug("case updateItemMissingQuantity:");

		helper.patch("/rest/cart/updateItem", req(cart.getId(), food.getId(), null))
				.andExpect(status().is4xxClientError());
	}

	@Test
	@Order(31)
	public void updateItemCartNotExistsReturnsDomainMessage() throws Exception {

		log.debug("case updateItemCartNotExistsReturnsDomainMessage:");

		helper.patch("/rest/cart/updateItem", req(999999, food.getId(), 1))
				.andExpect(status().is4xxClientError())
				.andExpect(jsonPath("$.msg").value("cart-no-id"));
	}
}