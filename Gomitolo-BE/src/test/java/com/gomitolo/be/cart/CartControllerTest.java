package com.gomitolo.be.cart;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.json.JSONArray;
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
import org.springframework.test.web.servlet.MvcResult;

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
@TestInstance(Lifecycle.PER_CLASS) // i campi in @BeforeAll restano disponibili
@DirtiesContext(classMode = ClassMode.AFTER_CLASS)
public class CartControllerTest {

	@Autowired
	private TestHelper helper;
	@Autowired
	private TestDataFactory factory;

	private User user;
	private Cart cart;
	private Food food;
	private Integer cartItemId;

	@BeforeAll
	void setUp() throws Exception {
		user = factory.createUser();
		cart = factory.findCartByUser(user);
		food = factory.createProduct();
	}

	private CartItemReq req(Integer itemID, Integer cartID, Integer productID, Integer quantity) {
		CartItemReq req = new CartItemReq();
		req.setId(itemID);
		req.setCartID(cartID);
		req.setProductID(productID);
		req.setQuantity(quantity);
		return req;
	}
	
	private CartItemReq updateReq(Integer itemID, Integer cartID, Integer quantity) {
	    CartItemReq req = new CartItemReq();
	    req.setId(itemID);
	    req.setCartID(cartID);
	    req.setQuantity(quantity);
	    return req;
	}

	// SHOW CART

	@Test
	@Order(1)
	public void showCartEmpty() throws Exception {

		log.debug("case showCartEmpty:");

		helper.get("/rest/cart/showCart?cartID=" + cart.getId()).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	@Order(2)
	public void showCartNotExists() throws Exception {

		log.debug("case showCartNotExists:");

		helper.get("/rest/cart/showCart?cartID=999999").andExpect(status().is4xxClientError())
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

	    helper.postAuth(
	            "/rest/cart/createItem",
	            req(null, cart.getId(), food.getId(), 2),
	            user)
	        .andExpect(status().is2xxSuccessful());

	    MvcResult result = helper.getAuth(
	            "/rest/cart/showCart?cartID=" + cart.getId(),
	            user)
	        .andExpect(status().isOk())
	        .andExpect(jsonPath("$.length()").value(1))
	        .andExpect(jsonPath("$[0].cartID").value(cart.getId()))
	        .andExpect(jsonPath("$[0].product.id").value(food.getId()))
	        .andExpect(jsonPath("$[0].quantity").value(2))
	        .andExpect(jsonPath("$[0].id").exists())
	        .andReturn();

	    String response = result.getResponse().getContentAsString();

	    JSONArray items = new JSONArray(response);
	    cartItemId = items.getJSONObject(0).getInt("id");
	}

	@Test
	@Order(5)
	public void updateItemExistingProductReplacesQuantity() throws Exception {

	    log.debug("case updateItemExistingProductReplacesQuantity:");

	    helper.patchAuth(
	            "/rest/cart/updateItem",
	            updateReq(cartItemId, cart.getId(), 5),
	            user)
	        .andExpect(status().is2xxSuccessful());

	    // The quantity is replaced (not added), and no second item is created.
	    helper.getAuth("/rest/cart/showCart?cartID=" + cart.getId(), user)
	        .andExpect(status().isOk())
	        .andExpect(jsonPath("$.length()").value(1))
	        .andExpect(jsonPath("$[0].quantity").value(5));
	}
	
	@Test
	@Order(6)
	public void updateItemQuantityZero() throws Exception {

		log.debug("case updateItemQuantityZero:");

		helper.patchAuth("/rest/cart/updateItem", 
				req(cartItemId, cart.getId(), food.getId(), 0), user)
			.andExpect(status().is4xxClientError())
				.andExpect(jsonPath("$.msg").value("item-invalid-quantity"));

		// la quantità resta quella del test precedente
		helper.getAuth("/rest/cart/showCart?cartID=" + cart.getId(), user)
			.andExpect(jsonPath("$[0].quantity").value(5));
	}

	@Test
	@Order(7)
	public void updateItemQuantityNegative() throws Exception {

		log.debug("case updateItemQuantityNegative:");

		helper.patchAuth("/rest/cart/updateItem",
				req(cartItemId, cart.getId(), food.getId(), -3), user)
				.andExpect(status().is4xxClientError()).andExpect(jsonPath("$.msg").value("item-invalid-quantity"));
	}

	@Test
	@Order(8)
	public void updateItemCartNotExists() throws Exception {

	    log.debug("case updateItemCartNotExists:");

	    helper.patchAuth(
	            "/rest/cart/updateItem",
	            updateReq(cartItemId, 999999, 1),
	            user)
	        .andExpect(status().is4xxClientError());
	}

	@Test
	@Order(9)
	public void updateItemNotExists() throws Exception {

	    log.debug("case updateItemNotExists:");

	    helper.patchAuth(
	            "/rest/cart/updateItem",
	            updateReq(999999, cart.getId(), 1),
	            user)
	        .andExpect(status().is4xxClientError());
	}

	@Test
	@Order(10)
	public void updateItemMissingIds() throws Exception {

	    log.debug("case updateItemMissingIds:");

	    // Only quantity, without cartItemID and cartID
	    helper.patch(
	            "/rest/cart/updateItem",
	            updateReq(null, null, 2))
	        .andExpect(status().is4xxClientError());
	}

	@Test
	@Order(30)
	public void updateItemMissingQuantity() throws Exception {

	    log.debug("case updateItemMissingQuantity:");

	    helper.patch(
	            "/rest/cart/updateItem",
	            updateReq(cartItemId, cart.getId(), null))
	        .andExpect(status().is4xxClientError());
	}

	@Test
	@Order(31)
	public void updateItemCartNotExistsReturnsDomainMessage() throws Exception {

	    log.debug("case updateItemCartNotExistsReturnsDomainMessage:");

	    helper.patch(
	            "/rest/cart/updateItem",
	            updateReq(cartItemId, 999999, 1))
	        .andExpect(status().is4xxClientError())
	        .andExpect(jsonPath("$.msg").value("cart-no-id"));
	}
}