package com.gomitolo.be.user;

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

import com.gomitolo.be.controllers.UserController;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.utils.TestHelper;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserControllerTest {

	@Autowired
	private MockMvc mock;
	@Autowired
	private UserController uC;
	@Autowired
	private TestHelper helper;
	
	@Test
	@Order(1)
	public void createUser() throws Exception{
		UserReq req = new UserReq();
		req.setUsername("user2");
		req.setPassword("user2");
		req.setEmail("user2@gmail.com");
		req.setPhoneNumber("2222222222");
		helper.post("/rest/user/create", req).andExpect(status().is2xxSuccessful());
		
	}
}
