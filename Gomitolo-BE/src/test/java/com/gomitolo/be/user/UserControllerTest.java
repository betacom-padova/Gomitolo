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
import com.gomitolo.be.dto.input.LoginReq;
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
	
	//TEST USER_CREATE
	@Test
	@Order(1)
	public void createUser() throws Exception{
		UserReq req = new UserReq();
		req.setUsername("user1");
		req.setPassword("user1");
		req.setEmail("user1@gmail.com");
		req.setPhoneNumber("1111111111");
		helper.post("/rest/user/create", req).andExpect(status().is2xxSuccessful());
		
	}
	
	@Test
	@Order(2)
	public void usernameExists() throws Exception{
		UserReq req = new UserReq();
		req.setUsername("user1");
		req.setPassword("user2");
		req.setEmail("user2@gmail.com");
		req.setPhoneNumber("22222222222");
		
		log.debug("case usernameExists: {}", req);
				
		helper.post("/rest/user/create", req).andExpect(status().is4xxClientError());
	}
	
	@Test
	@Order(3)
	public void userEmailExists() throws Exception{
		UserReq req = new UserReq();
		req.setUsername("user2");
		req.setPassword("user2");
		req.setEmail("user1@gmail.com");
		req.setPhoneNumber("22222222222");
		
		log.debug("case emailExists: {}", req);
				
		helper.post("/rest/user/create", req).andExpect(status().is4xxClientError());
	}
	
	@Test
	@Order(4)
	public void userPhoneExists() throws Exception{
		UserReq req = new UserReq();
		req.setUsername("user2");
		req.setPassword("user2");
		req.setEmail("user2@gmail.com");
		req.setPhoneNumber("1111111111");
		
		log.debug("case emailExists: {}", req);
				
		helper.post("/rest/user/create", req).andExpect(status().is4xxClientError());
	}
	
	@Test
	@Order(5)
	public void updateUserNotExists() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(2);
		req.setUsername("user2");
		req.setPassword("user2");
		req.setEmail("user2@gmail.com");
		req.setPhoneNumber("1111111111");
		
		log.debug("case emailExists: {}", req);
				
		helper.patch("/rest/user/update", req).andExpect(status().is4xxClientError());
	}
	
	@Test
	@Order(6)
	public void updateUsernameExists() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		req.setUsername("user1");
		
		log.debug("case emailExists: {}", req);
				
		helper.patch("/rest/user/update", req).andExpect(status().is4xxClientError());
	}
	
	
	
	
	
	
	//TEST USER_UPDATE
	@Test
	@Order(7)
	public void updateUsername() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		req.setUsername("user2");
		
		log.debug("case emailExists: {}", req);
				
		helper.patch("/rest/user/update", req).andExpect(status().is2xxSuccessful());
	}
	
	@Test
	@Order(8)
	public void updateEmailExists() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		req.setEmail("user1@gmail.com");
		
		log.debug("case emailExists: {}", req);
				
		helper.patch("/rest/user/update", req).andExpect(status().is4xxClientError());
	}
	
	@Test
	@Order(9)
	public void updateEmail() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		req.setEmail("user2@gmail.com");
		
		log.debug("case emailExists: {}", req);
				
		helper.patch("/rest/user/update", req).andExpect(status().is2xxSuccessful());
	}
	
	@Test
	@Order(10)
	public void updatePhoneExists() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		req.setPhoneNumber("1111111111");
		
		log.debug("case emailExists: {}", req);
				
		helper.patch("/rest/user/update", req).andExpect(status().is4xxClientError());
	}
	
	@Test
	@Order(11)
	public void updatePhone() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		req.setPhoneNumber("22222222222");
		
		log.debug("case emailExists: {}", req);
				
		helper.patch("/rest/user/update", req).andExpect(status().is2xxSuccessful());
	}
	
	@Test
	@Order(10)
	public void updateRoleInvalid() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		req.setRole("SINGER");
		
		log.debug("case invalid Role: {}", req);
				
		helper.patch("/rest/user/update", req).andExpect(status().is4xxClientError());
	}
	
	@Test
	@Order(11)
	public void updateRole() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		req.setRole("ADmin");
		
		log.debug("case emailExists: {}", req);
				
		helper.patch("/rest/user/update", req).andExpect(status().is2xxSuccessful());
	}
	
	
	
	
	
	//USER_LIST
	@Test
	@Order(12)
	public void list() throws Exception{
		
		log.debug("case list():");
				
		helper.get("/rest/user/list").andExpect(status().is2xxSuccessful());
	}
	
	
	
	
	
	//USER_GETBYID --> NON C'è IL CONTROLLER
//	@Test
//	@Order(13)
//	public void getByIdNotExist() throws Exception{
//		
//		log.debug("case list():");
//				
//		helper.get("/rest/user/getById", 2).andExpect(status().is4xxClientError());
//	}
//	
//	@Test
//	@Order(14)
//	public void getByIdExist() throws Exception{
//		
//		log.debug("case list():");
//				
//		helper.get("/rest/user/getById/",1).andExpect(status().is2xxSuccessful());
//	}
	
	//LOGIN
	@Test
	@Order(13)
	public void loginUserInvalid() throws Exception{
		LoginReq req = new LoginReq();
		req.setUsername("user1");
		req.setPassword("user2");
		log.debug("case delete():");
		helper.post("/rest/user/login", req).andExpect(status().is4xxClientError());
	}
	
	@Test
	@Order(14)
	public void loginPasswordInvalid() throws Exception{
		LoginReq req = new LoginReq();
		req.setUsername("user2");
		req.setPassword("user2");
		log.debug("case delete():");
		helper.post("/rest/user/login", req).andExpect(status().is4xxClientError());
	}
	
	
	@Test
	@Order(15)
	public void login() throws Exception{
		LoginReq req = new LoginReq();
		req.setUsername("user2");
		req.setPassword("user1");
		log.debug("case delete():");
		helper.post("/rest/user/login", req).andExpect(status().is2xxSuccessful());
	}
	
	//DELETE
	@Test
	@Order(15)
	public void deleteIdNotExists() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		log.debug("case delete():");
		helper.delete("/rest/user/delete/{id}", 2).andExpect(status().is4xxClientError());
	}
	
	@Test
	@Order(16)
	public void delete() throws Exception{
		UserReq req = new UserReq();
		req.setIdUser(1);
		log.debug("case delete():");
		helper.delete("/rest/user/delete/{id}", 1).andExpect(status().is2xxSuccessful());
	}
	
	
}
