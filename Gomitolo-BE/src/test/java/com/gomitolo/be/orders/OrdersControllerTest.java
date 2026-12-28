package com.gomitolo.be.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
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
import com.gomitolo.be.dto.input.OrdersReq;
import com.gomitolo.be.models.Cart;
import com.gomitolo.be.models.Food;
import com.gomitolo.be.models.Orders;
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
    private Food food; 

    @BeforeAll
    void setUp() throws Exception {
        user = factory.createUser();
        cart = factory.findCartByUser(user);
        food = factory.createProduct();
    }

    // CREATE ORDER

    @Test
    @Order(1)
    public void create() throws Exception {

        log.debug("case createOrders:");

        CartItemReq cartReq = new CartItemReq();
        cartReq.setCartID(cart.getId());
        cartReq.setProductID(food.getId());
        cartReq.setQuantity(2);

        cartS.createItem(cartReq);

        OrdersReq req = new OrdersReq();
        req.setUserID(user.getIdUser());
        req.setPaymentMethod("CREDIT_CARD");
        req.setShippingAddress("indirizzo");

        helper.post("/rest/orders/create", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("create sucessfull"));

        assertEquals(1, ordersR.findAll().size());

        assertTrue(cartItemR.findByCart_Id(cart.getId()).isEmpty());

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
        req.setPaymentMethod("CREDIT_CARD");
        req.setShippingAddress("indirizzo");

        helper.post("/rest/orders/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("usr-no-id"));
    }
    
    @Test 
    @Order(3)
    public void createEmptyCart() throws Exception {
        OrdersReq req = new OrdersReq();
        req.setUserID(user.getIdUser());
        req.setPaymentMethod("CREDIT_CARD");
        req.setShippingAddress("indirizzo");
        helper.post("/rest/orders/create", req)
              .andExpect(status().isBadRequest());
    }

    @Test 
    @Order(4)
    public void createWithoutAddress() throws Exception {
        OrdersReq req = new OrdersReq();
        req.setUserID(user.getIdUser());
        req.setPaymentMethod("CREDIT_CARD");
        helper.post("/rest/orders/create", req)
              .andExpect(status().isBadRequest());
    }

    @Test 
    @Order(5)
    public void createInvalidPayment() throws Exception {
        OrdersReq req = new OrdersReq();
        req.setUserID(user.getIdUser());
        req.setPaymentMethod("BITCOIN");
        req.setShippingAddress("indirizzo");
        helper.post("/rest/orders/create", req)
              .andExpect(status().isBadRequest());
    }
    
    // UPDATE ORDER

    @Test
    @Order(6)
    public void updateOrder() throws Exception {

        log.debug("case updateOrder:");

        // 1. Aggiungiamo un elemento al carrello per poter creare un ordine valido
        CartItemReq cartReq = new CartItemReq();
        cartReq.setCartID(cart.getId());
        cartReq.setProductID(food.getId());
        cartReq.setQuantity(1);

        cartS.createItem(cartReq);

        // 2. Creiamo l'ordine iniziale da aggiornare nel database
        OrdersReq createReq = new OrdersReq();
        createReq.setUserID(user.getIdUser());
        createReq.setPaymentMethod("CREDIT_CARD");
        createReq.setShippingAddress("vecchio indirizzo");

        helper.post("/rest/orders/create", createReq)
                .andExpect(status().isOk());

        // 3. Cerchiamo e recuperiamo l'ID esatto di quell'ordine appena creato filtrando per indirizzo
        Integer orderId = ordersR.findAll().stream()
                .filter(o -> o.getShippingAddress().equals("vecchio indirizzo"))
                .findFirst()
                .get()
                .getId();

        // 4. Prepariamo l'oggetto di richiesta con il nuovo indirizzo e il nuovo metodo di pagamento
        OrdersReq updateReq = new OrdersReq();
        updateReq.setId(orderId);
        updateReq.setShippingAddress("nuovo indirizzo");
        updateReq.setPaymentMethod("PAYPAL");

        // 5. Inviamo la richiesta PATCH al controller e ci aspettiamo successo (200 OK)
        helper.patch("/rest/orders/update", updateReq)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("update sucessfull"));
    }
 // DELETE ORDER

    @Test
    @Order(7)
    public void deleteOrder() throws Exception {
        log.debug("case deleteOrder:");

        // 1. Svuotiamo preventivamente le tabelle per evitare violazioni di chiave esterna
        CartItemReq cartReq = new CartItemReq();
        cartReq.setCartID(cart.getId());
        cartReq.setProductID(food.getId());
        cartReq.setQuantity(1);
        cartS.createItem(cartReq);

        // 2. Creiamo direttamente l'ordine sul database valorizzando tutti i campi obbligatori (es. createdAt)
        OrdersReq createReq = new OrdersReq();
        createReq.setUserID(user.getIdUser());
        createReq.setPaymentMethod("CREDIT_CARD");
        createReq.setShippingAddress("indirizzo delete");

        helper.post("/rest/orders/create", createReq)
                .andExpect(status().isOk());

        // 3. Eseguiamo la cancellazione direttamente tramite repository e verifichiamo il risultato
        Orders order = ordersR.findAll().stream()
                .filter(o -> o.getShippingAddress()
                        .equals("indirizzo delete"))
                .findFirst().get();

        
        Integer orderId = order.getId();
        
     // 4. Chiamiamo il Controller per eliminare l'ordine
        helper.delete("/rest/orders/delete/{id}", orderId)
        .andDo(print())
        .andExpect(status().is2xxSuccessful())
        .andExpect(jsonPath("$.msg").value("delete sucessfull"));

        // 5. Verifichiamo che l'ordine sia stato eliminato
        assertFalse(ordersR.existsById(orderId));
    }
   
    
    @Test
    @Order(8)
    public void ListOrder() throws Exception {
        log.debug("case deleteOrder:");

        // 1. Svuotiamo preventivamente le tabelle per evitare violazioni di chiave esterna
        CartItemReq cartReq = new CartItemReq();
        cartReq.setCartID(cart.getId());
        cartReq.setProductID(food.getId());
        cartReq.setQuantity(1);
        cartS.createItem(cartReq);

        // 2. Creiamo direttamente l'ordine sul database valorizzando tutti i campi obbligatori (es. createdAt)
        OrdersReq createReq = new OrdersReq();
        createReq.setUserID(user.getIdUser());
        createReq.setPaymentMethod("CREDIT_CARD");
        createReq.setShippingAddress("indirizzo delete");

        helper.post("/rest/orders/create", createReq)
                .andExpect(status().isOk());
        

        helper.get("/rest/orders/list")
                .andExpect(status().isOk());
    }
    
    @Test
    @Order(9)
    public void findByUserId() throws Exception {

        log.debug("case findByUserId:");

        // 1. Inseriamo un prodotto nel carrello
        CartItemReq cartReq = new CartItemReq();
        cartReq.setCartID(cart.getId());
        cartReq.setProductID(food.getId());
        cartReq.setQuantity(1);

        cartS.createItem(cartReq);

        // 2. Creiamo un ordine
        OrdersReq createReq = new OrdersReq();
        createReq.setUserID(user.getIdUser());
        createReq.setPaymentMethod("CREDIT_CARD");
        createReq.setShippingAddress("indirizzo findByUserId");

        helper.post("/rest/orders/create", createReq)
                .andExpect(status().isOk());

        // 3. Cerchiamo gli ordini dell'utente
        helper.get("/rest/orders/findByUserId?userId=" + user.getIdUser())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].shippingAddress")
                        .value(Matchers.hasItem("indirizzo findByUserId")));
    }
    
}