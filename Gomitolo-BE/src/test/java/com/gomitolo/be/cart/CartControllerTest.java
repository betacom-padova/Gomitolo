package com.gomitolo.be.cart;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.gomitolo.be.controllers.CartController;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.utils.TestHelper;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CartControllerTest {

	@Autowired
	private MockMvc mock;
	@Autowired
	private CartController uC;
	@Autowired
	private TestHelper helper;
	
	// TEST UPDATE ITEM
	@Test
	@Order(1)
	public void updateItem() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		req.setUsername("user2");
		
		log.debug("case emailExists: {}", req);
				
		helper.patch("/rest/user/update", req).andExpect(status().is2xxSuccessful());
	}
}
