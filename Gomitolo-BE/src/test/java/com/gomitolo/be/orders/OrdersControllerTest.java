
package com.gomitolo.be.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.context.ActiveProfiles;

import com.gomitolo.be.dto.input.CartItemReq;
import com.gomitolo.be.dto.input.OrdersReq;
import com.gomitolo.be.enums.PaymentMethod;
import com.gomitolo.be.models.Cart;
import com.gomitolo.be.models.Food;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.ICartItemRepository;
import com.gomitolo.be.repositories.IOrdersRepository;
import com.gomitolo.be.services.interfaces.ICartServices;
import com.gomitolo.be.utils.TestDataFactory;
import com.gomitolo.be.utils.TestHelper;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(Lifecycle.PER_CLASS)
@DirtiesContext(classMode = ClassMode.AFTER_CLASS)

public class OrdersControllerTest {

    @Autowired
    private TestHelper helper;

    @Autowired
    private TestDataFactory factory;

    @Autowired
    private ICartServices cartS;

    @Autowired
    private IOrdersRepository ordersR;

    @Autowired
    private ICartItemRepository cartItemR;

    private Cart cart;
    private User user;

    @BeforeAll
    void setUp() throws Exception {

        user = factory.createUser();
        cart = factory.findCartByUser(user);
    }

    // CREATE ORDER

    @Test
    @Order(1)
    public void create() throws Exception {

        log.debug("case createOrders:");

        // Creo un prodotto
        Food food = factory.createProduct();

        // Aggiungo il prodotto al carrello
        CartItemReq cartReq = new CartItemReq();
        cartReq.setCartID(cart.getId());
        cartReq.setProductID(food.getId());
        cartReq.setQuantity(2);

        cartS.updateItem(cartReq);

        // Creo la richiesta ordine
        OrdersReq req = new OrdersReq();
        req.setUserID(user.getIdUser());
        req.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        req.setShippingAddress("indirizzo");

        // Chiamata al controller
        helper.post("/rest/orders/create", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("create sucessfull"));

        // Verifico il salvataggio dell'ordine
        assertEquals(1, ordersR.findAll().size());

        // Verifico che il carrello sia stato svuotato
        assertTrue(cartItemR.findByCart_Id(cart.getId()).isEmpty());

        // Verifico il totale
        assertEquals(
            0,
            ordersR.findAll().get(0).getTotal()
                .compareTo(new java.math.BigDecimal("20.00"))
        );
    }

    // CREATE ORDER - USER NOT FOUND

    @Test
    @Order(2)
    public void createUserNotFound() throws Exception {

        log.debug("case createUserNotFound:");

        OrdersReq req = new OrdersReq();

        req.setUserID(999999);
        req.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        req.setShippingAddress("indirizzo");

        helper.post("/rest/orders/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("usr-no-id"));
    }
}
