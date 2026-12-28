package com.gomitolo.be.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.ResultActions;

import com.gomitolo.be.security.jwt.JwtService;

import com.gomitolo.be.dto.input.LoginReq;
import com.gomitolo.be.dto.input.UpdateProfileReq;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.ICartRepository;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.utils.TestHelper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import lombok.extern.slf4j.Slf4j;

@ActiveProfiles("test")
@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserControllerTest {

	@Autowired
	private TestHelper helper;

	@Autowired
	private IUserRepository usrR;

	@Autowired
	private ICartRepository cartR;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private ObjectMapper objectMapper;

	// Store the generated IDs for subsequent tests
	private static Integer userId;
	private static Integer cartId;

	// Base URL for user endpoints
	private static final String BASE_URL = "/rest/user";

	// =========================================================
	// HELPER METHODS
	// =========================================================

	// Create a valid request for a new user
	private UserReq createValidRequest() {

		UserReq req = new UserReq();

		req.setUsername("newUser");
		req.setPassword("newPassword");
		req.setEmail("newuser@gmail.com");
		req.setPhoneNumber("3333333333");

		return req;
	}

	// Create an update request using the existing user ID
	private UserReq createUpdateRequest() {

		UserReq req = new UserReq();
		req.setIdUser(userId);

		return req;
	}

	// Create a login request with the provided credentials
	private LoginReq createLoginRequest(String username, String password) {

		LoginReq req = new LoginReq();

		req.setUsername(username);
		req.setPassword(password);

		return req;
	}

	// Generate a valid JWT for an existing user
	private String generateToken(Integer idUser) {

		User user = usrR.findById(idUser).orElseThrow();

		return jwtService.generateAccessToken(user);
	}

	// Build the Authorization header
	private String bearerToken(Integer idUser) {

		return "Bearer " + generateToken(idUser);
	}

	// Create a persisted user with the specified role
	private User createTestUser(String username, String email, String password, UserRole role) {

		User user = new User();

		user.setUsername(username);
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(password));
		user.setRole(role);

		return usrR.saveAndFlush(user);
	}
	
	// Send an authenticated profile update request
	private ResultActions updateProfile(
	        Integer idUser,
	        UpdateProfileReq req) throws Exception {

	    return mockMvc.perform(
	            patch(BASE_URL + "/me/update")
	                    .header(
	                            HttpHeaders.AUTHORIZATION,
	                            bearerToken(idUser)
	                    )
	                    .contentType(MediaType.APPLICATION_JSON)
	                    .content(objectMapper.writeValueAsString(req))
	    );
	}

	// =========================================================
	// CREATE USER TESTS
	// =========================================================

	// 1. Verify that a valid user can be registered
	@Test
	@Order(1)
	void createUser() throws Exception {

		log.info("TEST 1 - Create user");

		UserReq req = new UserReq();

		req.setUsername("user1");
		req.setPassword("user1");
		req.setEmail("user1@gmail.com");
		req.setPhoneNumber("1111111111");

		helper.post(BASE_URL + "/create", req).andExpect(status().isCreated())
				.andExpect(jsonPath("$.msg").value("create successful"));

		// Retrieve the persisted user and store its generated ID
		User user = usrR.findByUsername("user1").orElseThrow();

		userId = user.getIdUser();

		assertNotNull(userId);
		assertEquals("user1", user.getUsername());
		assertEquals("user1@gmail.com", user.getEmail());
		assertEquals("1111111111", user.getPhoneNumber());
		assertEquals(UserRole.CUSTOMER, user.getRole());
	}

	// 2. Verify that the password is encrypted before persistence
	@Test
	@Order(2)
	void passwordIsEncrypted() {

		User user = usrR.findById(userId).orElseThrow();

		assertNotEquals("user1", user.getPassword());

		assertTrue(passwordEncoder.matches("user1", user.getPassword()));
	}

	// 3. Verify that a cart is automatically created
	@Test
	@Order(3)
	void cartIsCreated() {

		var cart = cartR.findByUser_IdUser(userId).orElseThrow();

		cartId = cart.getId();

		assertNotNull(cartId);
		assertEquals(userId, cart.getUser().getIdUser());
	}

	// 4. Verify that the default user role is CUSTOMER
	@Test
	@Order(4)
	void defaultRoleIsCustomer() {

		User user = usrR.findById(userId).orElseThrow();

		assertEquals(UserRole.CUSTOMER, user.getRole());
	}

	// 5. Reject a duplicate username
	@Test
	@Order(5)
	void usernameExists() throws Exception {

		UserReq req = createValidRequest();

		req.setUsername("user1");

		helper.post(BASE_URL + "/create", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("usrn-exists"));
	}

	// 6. Reject a duplicate email
	@Test
	@Order(6)
	void userEmailExists() throws Exception {

		UserReq req = createValidRequest();

		req.setEmail("user1@gmail.com");

		helper.post(BASE_URL + "/create", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("email-exists"));
	}

	// 7. Reject a duplicate phone number
	@Test
	@Order(7)
	void userPhoneExists() throws Exception {

		UserReq req = createValidRequest();

		req.setPhoneNumber("1111111111");

		helper.post(BASE_URL + "/create", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("phone-exists"));
	}

	// 8. Reject a missing username
	@Test
	@Order(8)
	void createUserWithoutUsername() throws Exception {

		UserReq req = createValidRequest();

		req.setUsername(null);

		helper.post(BASE_URL + "/create", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("usrn-ntfnd"));
	}

	// 9. Reject a blank username
	@Test
	@Order(9)
	void createUserWithBlankUsername() throws Exception {

		UserReq req = createValidRequest();

		req.setUsername("   ");

		helper.post(BASE_URL + "/create", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("usrn-ntfnd"));
	}

	// 10. Reject a missing password
	@Test
	@Order(10)
	void createUserWithoutPassword() throws Exception {

		UserReq req = createValidRequest();

		req.setPassword(null);

		helper.post(BASE_URL + "/create", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("pwd-ntfnd"));
	}

	// 11. Reject a blank password
	@Test
	@Order(11)
	void createUserWithBlankPassword() throws Exception {

		UserReq req = createValidRequest();

		req.setPassword("   ");

		helper.post(BASE_URL + "/create", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("pwd-ntfnd"));
	}

	// 12. Reject a missing email
	@Test
	@Order(12)
	void createUserWithoutEmail() throws Exception {

		UserReq req = createValidRequest();

		req.setEmail(null);

		helper.post(BASE_URL + "/create", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("email-ntfnd"));
	}

	// 13. Reject an invalid email format
	@Test
	@Order(13)
	void createUserWithInvalidEmail() throws Exception {

		UserReq req = createValidRequest();

		req.setEmail("invalidEmail");

		helper.post(BASE_URL + "/create", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("email-invalid"));
	}

	// 14. Verify that the phone number is optional
	@Test
	@Order(14)
	void createUserWithoutPhoneNumber() throws Exception {

		UserReq req = createValidRequest();

		req.setPhoneNumber(null);

		helper.post(BASE_URL + "/create", req).andExpect(status().isCreated())
				.andExpect(jsonPath("$.msg").value("create successful"));

		User user = usrR.findByUsername("newUser").orElseThrow();

		assertNull(user.getPhoneNumber());

		// Remove the temporary user to avoid affecting later tests
		usrR.deleteById(user.getIdUser());
	}

	// 15. Prevent registration with administrator privileges
	@Test
	@Order(15)
	void createUserWithAdminRole() throws Exception {

		UserReq req = createValidRequest();

		req.setRole("ADMIN");

		helper.post(BASE_URL + "/create", req).andExpect(status().isCreated())
				.andExpect(jsonPath("$.msg").value("create successful"));

		User user = usrR.findByUsername("newUser").orElseThrow();

		// Registration must always assign the CUSTOMER role
		assertEquals(UserRole.CUSTOMER, user.getRole());

		// Remove the temporary user
		usrR.deleteById(user.getIdUser());
	}

	// =========================================================
	// UPDATE PROFILE TESTS
	// =========================================================

	// 16. Reject an update request without a user ID
	@Test
	@Order(16)
	void updateUsername() throws Exception {

	    User customer = createTestUser(
	            "profileUsernameCustomer",
	            "profileusername@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    Integer idUser = customer.getIdUser();

	    try {

	        UpdateProfileReq req = new UpdateProfileReq();
	        req.setUsername("updatedProfileUsername");

	        updateProfile(idUser, req)
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.msg")
	                        .value("profile update successful"));

	        User updatedUser = usrR.findById(idUser)
	                .orElseThrow();

	        assertEquals(
	                "updatedProfileUsername",
	                updatedUser.getUsername());

	        assertEquals(customer.getEmail(),
	                updatedUser.getEmail());

	        assertEquals(customer.getPassword(),
	                updatedUser.getPassword());

	        assertEquals(customer.getPhoneNumber(),
	                updatedUser.getPhoneNumber());

	        assertEquals(UserRole.CUSTOMER,
	                updatedUser.getRole());

	    } finally {

	        usrR.deleteById(idUser);
	    }
	}

	@Test
	@Order(17)
	void updateEmail() throws Exception {

	    User customer = createTestUser(
	            "profileEmailCustomer",
	            "profileemail@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    Integer idUser = customer.getIdUser();

	    try {

	        UpdateProfileReq req = new UpdateProfileReq();
	        req.setEmail("updatedemail@example.com");

	        updateProfile(idUser, req)
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.msg")
	                        .value("profile update successful"));

	        User updatedUser = usrR.findById(idUser)
	                .orElseThrow();

	        assertEquals("updatedemail@example.com",
	                updatedUser.getEmail());

	        assertEquals(customer.getUsername(),
	                updatedUser.getUsername());

	        assertEquals(customer.getPassword(),
	                updatedUser.getPassword());

	        assertEquals(UserRole.CUSTOMER,
	                updatedUser.getRole());

	    } finally {

	        usrR.deleteById(idUser);
	    }
	}
	
	@Test
	@Order(18)
	void updatePhoneNumber() throws Exception {

	    User customer = createTestUser(
	            "profilePhoneCustomer",
	            "profilephone@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    Integer idUser = customer.getIdUser();

	    try {

	        UpdateProfileReq req = new UpdateProfileReq();
	        req.setPhoneNumber("3337777777");

	        updateProfile(idUser, req)
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.msg")
	                        .value("profile update successful"));

	        User updatedUser = usrR.findById(idUser)
	                .orElseThrow();

	        assertEquals("3337777777",
	                updatedUser.getPhoneNumber());

	        assertEquals(customer.getUsername(),
	                updatedUser.getUsername());

	        assertEquals(customer.getEmail(),
	                updatedUser.getEmail());

	        assertEquals(customer.getPassword(),
	                updatedUser.getPassword());

	        assertEquals(UserRole.CUSTOMER,
	                updatedUser.getRole());

	    } finally {

	        usrR.deleteById(idUser);
	    }
	}
	
	@Test
	@Order(19)
	void updateAllProfileFields() throws Exception {

	    User customer = createTestUser(
	            "completeProfileCustomer",
	            "completeprofile@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    Integer idUser = customer.getIdUser();

	    try {

	        UpdateProfileReq req = new UpdateProfileReq();

	        req.setUsername("updatedCompleteProfile");
	        req.setEmail("updatedprofile@example.com");
	        req.setPhoneNumber("3338888888");

	        updateProfile(idUser, req)
	                .andExpect(status().isOk());

	        User updatedUser = usrR.findById(idUser)
	                .orElseThrow();

	        assertEquals("updatedCompleteProfile",
	                updatedUser.getUsername());

	        assertEquals("updatedprofile@example.com",
	                updatedUser.getEmail());

	        assertEquals("3338888888",
	                updatedUser.getPhoneNumber());

	        assertEquals(customer.getPassword(),
	                updatedUser.getPassword());

	        assertEquals(UserRole.CUSTOMER,
	                updatedUser.getRole());

	    } finally {

	        usrR.deleteById(idUser);
	    }
	}
	
	@Test
	@Order(20)
	void updateProfileAsAdmin() throws Exception {

	    User admin = createTestUser(
	            "profileTestAdmin",
	            "profileadmin@example.com",
	            "adminTestPassword",
	            UserRole.ADMIN
	    );

	    Integer idUser = admin.getIdUser();

	    try {

	        UpdateProfileReq req = new UpdateProfileReq();
	        req.setUsername("updatedProfileAdmin");

	        updateProfile(idUser, req)
	                .andExpect(status().isOk());

	        User updatedUser = usrR.findById(idUser)
	                .orElseThrow();

	        assertEquals("updatedProfileAdmin",
	                updatedUser.getUsername());

	        assertEquals(UserRole.ADMIN,
	                updatedUser.getRole());

	        assertEquals(admin.getPassword(),
	                updatedUser.getPassword());

	    } finally {

	        usrR.deleteById(idUser);
	    }
	}
	
	@Test
	@Order(21)
	void updateWithDuplicateUsername() throws Exception {

	    User customer = createTestUser(
	            "duplicateUsernameCustomer",
	            "duplicateusername@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    try {

	        User otherUser = createTestUser(
	                "existingProfileUsername",
	                "existingusername@example.com",
	                "testPassword",
	                UserRole.CUSTOMER
	        );

	        try {

	            UpdateProfileReq req = new UpdateProfileReq();
	            req.setUsername(otherUser.getUsername());

	            updateProfile(customer.getIdUser(), req)
	                    .andExpect(status().isBadRequest())
	                    .andExpect(jsonPath("$.msg")
	                            .value("usrn-exists"));

	            User unchangedUser = usrR
	                    .findById(customer.getIdUser())
	                    .orElseThrow();

	            assertEquals(customer.getUsername(),
	                    unchangedUser.getUsername());

	        } finally {

	            usrR.deleteById(otherUser.getIdUser());
	        }

	    } finally {

	        usrR.deleteById(customer.getIdUser());
	    }
	}
	
	@Test
	@Order(22)
	void updateWithDuplicateEmail() throws Exception {

	    User customer = createTestUser(
	            "duplicateEmailCustomer",
	            "duplicateemail@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    try {

	        User otherUser = createTestUser(
	                "existingEmailCustomer",
	                "existingemail@example.com",
	                "testPassword",
	                UserRole.CUSTOMER
	        );

	        try {

	            UpdateProfileReq req = new UpdateProfileReq();
	            req.setEmail(otherUser.getEmail());

	            updateProfile(customer.getIdUser(), req)
	                    .andExpect(status().isBadRequest())
	                    .andExpect(jsonPath("$.msg")
	                            .value("email-exists"));

	            User unchangedUser = usrR
	                    .findById(customer.getIdUser())
	                    .orElseThrow();

	            assertEquals(customer.getEmail(),
	                    unchangedUser.getEmail());

	        } finally {

	            usrR.deleteById(otherUser.getIdUser());
	        }

	    } finally {

	        usrR.deleteById(customer.getIdUser());
	    }
	}
	
	@Test
	@Order(23)
	void updateWithDuplicatePhoneNumber() throws Exception {

	    User customer = createTestUser(
	            "duplicatePhoneCustomer",
	            "duplicatephone@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    try {

	        User otherUser = createTestUser(
	                "existingPhoneCustomer",
	                "existingphone@example.com",
	                "testPassword",
	                UserRole.CUSTOMER
	        );

	        try {

	            otherUser.setPhoneNumber("3336666666");
	            usrR.saveAndFlush(otherUser);

	            UpdateProfileReq req = new UpdateProfileReq();
	            req.setPhoneNumber("3336666666");

	            updateProfile(customer.getIdUser(), req)
	                    .andExpect(status().isBadRequest())
	                    .andExpect(jsonPath("$.msg")
	                            .value("phone-exists"));

	            User unchangedUser = usrR
	                    .findById(customer.getIdUser())
	                    .orElseThrow();

	            assertEquals(customer.getPhoneNumber(),
	                    unchangedUser.getPhoneNumber());

	        } finally {

	            usrR.deleteById(otherUser.getIdUser());
	        }

	    } finally {

	        usrR.deleteById(customer.getIdUser());
	    }
	}
	
	@Test
	@Order(24)
	void updateWithBlankUsername() throws Exception {

	    User customer = createTestUser(
	            "blankUsernameCustomer",
	            "blankusername@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    try {

	        UpdateProfileReq req = new UpdateProfileReq();
	        req.setUsername("   ");

	        updateProfile(customer.getIdUser(), req)
	                .andExpect(status().isBadRequest())
	                .andExpect(jsonPath("$.msg")
	                        .value("usrn-ntfnd"));

	        User unchangedUser = usrR
	                .findById(customer.getIdUser())
	                .orElseThrow();

	        assertEquals(customer.getUsername(),
	                unchangedUser.getUsername());

	    } finally {

	        usrR.deleteById(customer.getIdUser());
	    }
	}
	
	@Test
	@Order(25)
	void updateWithInvalidEmail() throws Exception {

	    User customer = createTestUser(
	            "invalidEmailCustomer",
	            "invalidemail@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    try {

	        UpdateProfileReq req = new UpdateProfileReq();
	        req.setEmail("invalidEmail");

	        updateProfile(customer.getIdUser(), req)
	                .andExpect(status().isBadRequest())
	                .andExpect(jsonPath("$.msg")
	                        .value("email-invalid"));

	        User unchangedUser = usrR
	                .findById(customer.getIdUser())
	                .orElseThrow();

	        assertEquals(customer.getEmail(),
	                unchangedUser.getEmail());

	    } finally {

	        usrR.deleteById(customer.getIdUser());
	    }
	}
	
	@Test
	@Order(26)
	void updateWithBlankPhoneNumber() throws Exception {

	    User customer = createTestUser(
	            "blankPhoneCustomer",
	            "blankphone@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    try {

	        UpdateProfileReq req = new UpdateProfileReq();
	        req.setPhoneNumber("   ");

	        updateProfile(customer.getIdUser(), req)
	                .andExpect(status().isBadRequest())
	                .andExpect(jsonPath("$.msg")
	                        .isNotEmpty());

	        User unchangedUser = usrR
	                .findById(customer.getIdUser())
	                .orElseThrow();

	        assertEquals(customer.getPhoneNumber(),
	                unchangedUser.getPhoneNumber());

	    } finally {

	        usrR.deleteById(customer.getIdUser());
	    }
	}
	
	@Test
	@Order(27)
	void updateWithEmptyRequest() throws Exception {

	    User customer = createTestUser(
	            "emptyProfileCustomer",
	            "emptyprofile@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    try {

	        UpdateProfileReq req = new UpdateProfileReq();

	        updateProfile(customer.getIdUser(), req)
	                .andExpect(status().isOk());

	        User unchangedUser = usrR
	                .findById(customer.getIdUser())
	                .orElseThrow();

	        assertEquals(customer.getUsername(),
	                unchangedUser.getUsername());

	        assertEquals(customer.getEmail(),
	                unchangedUser.getEmail());

	        assertEquals(customer.getPhoneNumber(),
	                unchangedUser.getPhoneNumber());

	        assertEquals(customer.getPassword(),
	                unchangedUser.getPassword());

	        assertEquals(customer.getRole(),
	                unchangedUser.getRole());

	    } finally {

	        usrR.deleteById(customer.getIdUser());
	    }
	}
	
	@Test
	@Order(28)
	void updateWithSameProfileValues() throws Exception {

	    User customer = createTestUser(
	            "sameProfileCustomer",
	            "sameprofile@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    try {

	        customer.setPhoneNumber("3335555555");
	        usrR.saveAndFlush(customer);

	        UpdateProfileReq req = new UpdateProfileReq();

	        req.setUsername(customer.getUsername());
	        req.setEmail(customer.getEmail());
	        req.setPhoneNumber(customer.getPhoneNumber());

	        updateProfile(customer.getIdUser(), req)
	                .andExpect(status().isOk());

	        User unchangedUser = usrR
	                .findById(customer.getIdUser())
	                .orElseThrow();

	        assertEquals(customer.getUsername(),
	                unchangedUser.getUsername());

	        assertEquals(customer.getEmail(),
	                unchangedUser.getEmail());

	        assertEquals(customer.getPhoneNumber(),
	                unchangedUser.getPhoneNumber());

	        assertEquals(customer.getPassword(),
	                unchangedUser.getPassword());

	        assertEquals(customer.getRole(),
	                unchangedUser.getRole());

	    } finally {

	        usrR.deleteById(customer.getIdUser());
	    }
	}
	
	@Test
	@Order(29)
	void updateProfileWithoutToken() throws Exception {

	    UpdateProfileReq req = new UpdateProfileReq();
	    req.setUsername("unauthorizedUsername");

	    mockMvc.perform(
	            patch(BASE_URL + "/me/update")
	                    .contentType(MediaType.APPLICATION_JSON)
	                    .content(
	                            objectMapper.writeValueAsString(req)
	                    )
	    )
	            .andExpect(status().isUnauthorized())
	            .andExpect(header().string(
	                    HttpHeaders.WWW_AUTHENTICATE,
	                    "Bearer"
	            ))
	            .andExpect(jsonPath("$.msg")
	                    .value(
	                        "Autenticazione richiesta o token non valido."
	                    ));
	}
	
	@Test
	@Order(30)
	void updateProfileWithInvalidToken() throws Exception {

	    UpdateProfileReq req = new UpdateProfileReq();
	    req.setUsername("unauthorizedUsername");

	    mockMvc.perform(
	            patch(BASE_URL + "/me/update")
	                    .header(
	                            HttpHeaders.AUTHORIZATION,
	                            "Bearer invalid.jwt.token"
	                    )
	                    .contentType(MediaType.APPLICATION_JSON)
	                    .content(
	                            objectMapper.writeValueAsString(req)
	                    )
	    )
	            .andExpect(status().isUnauthorized())
	            .andExpect(jsonPath("$.msg")
	                    .value(
	                        "Autenticazione richiesta o token non valido."
	                    ));
	}
	
	

	// =========================================================
	// LIST AND SEARCH USER TESTS
	// =========================================================

	// 31. Verify that the user list is returned without passwords
	@Test
	@Order(31)
	void listUsers() throws Exception {

		helper.get(BASE_URL + "/list").andExpect(status().isOk()).andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[?(@.username == 'user2')]").isNotEmpty())
				.andExpect(jsonPath("$[*].password").doesNotExist());
	}

	// 32. Retrieve a user by its exact username
	@Test
	@Order(32)
	void getByUsername() throws Exception {

		helper.get(BASE_URL + "/getByUsername/{username}", "user2").andExpect(status().isOk())
				.andExpect(jsonPath("$.idUser").value(userId)).andExpect(jsonPath("$.username").value("user2"))
				.andExpect(jsonPath("$.email").value("user2@gmail.com"))
				.andExpect(jsonPath("$.phoneNumber").value("22222222222")).andExpect(jsonPath("$.role").value("ADMIN"))
				.andExpect(jsonPath("$.password").doesNotExist());
	}

	// 33. Reject a search for a nonexistent exact username
	@Test
	@Order(33)
	void getByUsernameNotExists() throws Exception {

		helper.get(BASE_URL + "/getByUsername/{username}", "nonExistingUser").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("usrn-ntfnd"));
	}

	// 34. Verify that a partial username search returns matching users
	@Test
	@Order(34)
	void searchByPartialUsername() throws Exception {

		helper.get(BASE_URL + "/searchByUsername/{username}", "ser2").andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray()).andExpect(jsonPath("$[?(@.username == 'user2')]").isNotEmpty())
				.andExpect(jsonPath("$[*].password").doesNotExist());
	}

	// 35. Verify that username searches are case-insensitive
	@Test
	@Order(35)
	void searchByUsernameIgnoringCase() throws Exception {

		helper.get(BASE_URL + "/searchByUsername/{username}", "USER2").andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray()).andExpect(jsonPath("$[?(@.username == 'user2')]").isNotEmpty());
	}

	// 36. Verify that a search without matches returns an empty list
	@Test
	@Order(36)
	void searchByUsernameWithoutResults() throws Exception {

		helper.get(BASE_URL + "/searchByUsername/{username}", "xyz987").andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray()).andExpect(jsonPath("$").isEmpty());
	}

	// =========================================================
	// LOGIN TESTS
	// =========================================================

	// 37. Reject a login request without a username
	@Test
	@Order(37)
	void loginWithoutUsername() throws Exception {

		LoginReq req = createLoginRequest(null, "testPassword");

		helper.post(BASE_URL + "/login", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("user-ntfnd"));
	}

	// 38. Reject a login request with a blank username
	@Test
	@Order(38)
	void loginWithBlankUsername() throws Exception {

		LoginReq req = createLoginRequest("   ", "testPassword");

		helper.post(BASE_URL + "/login", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("user-ntfnd"));
	}

	// 39. Reject a login request without a password
	@Test
	@Order(39)
	void loginWithoutPassword() throws Exception {

		LoginReq req = createLoginRequest("user1", null);

		helper.post(BASE_URL + "/login", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("user-ntfnd"));
	}

	// 40. Reject a login request with a blank password
	@Test
	@Order(40)
	void loginWithBlankPassword() throws Exception {

		LoginReq req = createLoginRequest("user1", "   ");

		helper.post(BASE_URL + "/login", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("user-ntfnd"));
	}

	// 41. Reject login with a nonexistent username
	@Test
	@Order(41)
	void loginUserInvalid() throws Exception {

		LoginReq req = createLoginRequest("invalidUser", "testPassword");

		helper.post(BASE_URL + "/login", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("user-ntfnd")).andExpect(jsonPath("$.accessToken").doesNotExist());
	}

	// 42. Reject login with an incorrect password
	@Test
	@Order(42)
	void loginPasswordInvalid() throws Exception {

		User customer = createTestUser("invalidPasswordCustomer", "invalidpassword@example.com", "correctPassword",
				UserRole.CUSTOMER);

		try {

			LoginReq req = createLoginRequest(customer.getUsername(), "wrongPassword");

			helper.post(BASE_URL + "/login", req).andExpect(status().isBadRequest())
					.andExpect(jsonPath("$.msg").value("user-ntfnd"))
					.andExpect(jsonPath("$.accessToken").doesNotExist());

		} finally {

			usrR.deleteById(customer.getIdUser());
		}
	}

	@Test
	@Order(43)
	void loginReturnsUsableAccessToken() throws Exception {

		User customer = createTestUser("jwtLoginCustomer", "jwtlogin@example.com", "jwtTestPassword",
				UserRole.CUSTOMER);

		try {

			LoginReq req = createLoginRequest(customer.getUsername(), "jwtTestPassword");

			// Authenticate and retrieve the generated JWT
			var result = helper.post(BASE_URL + "/login", req).andExpect(status().isOk())
					.andExpect(jsonPath("$.accessToken").isNotEmpty()).andReturn();

			String responseBody = result.getResponse().getContentAsString();

			String accessToken = objectMapper.readTree(responseBody).get("accessToken").asText();

			assertNotNull(accessToken);
			assertFalse(accessToken.isBlank());

			// Access a protected endpoint using the returned JWT
			mockMvc.perform(get(BASE_URL + "/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
					.andExpect(status().isOk()).andExpect(jsonPath("$.idUser").value(customer.getIdUser()))
					.andExpect(jsonPath("$.username").value("jwtLoginCustomer"))
					.andExpect(jsonPath("$.role").value("CUSTOMER")).andExpect(jsonPath("$.password").doesNotExist());

		} finally {

			usrR.deleteById(customer.getIdUser());
		}
	}

	// 44. Verify successful login with the ADMIN role
	@Test
	@Order(44)
	void loginAsAdmin() throws Exception {

		User admin = createTestUser("loginTestAdmin", "loginadmin@example.com", "adminTestPassword", UserRole.ADMIN);

		try {

			LoginReq req = createLoginRequest(admin.getUsername(), "adminTestPassword");

			helper.post(BASE_URL + "/login", req).andExpect(status().isOk())
					.andExpect(jsonPath("$.idUser").value(admin.getIdUser()))
					.andExpect(jsonPath("$.username").value("loginTestAdmin"))
					.andExpect(jsonPath("$.role").value("ADMIN")).andExpect(jsonPath("$.msg").value("login successful"))
					.andExpect(jsonPath("$.accessToken").isString()).andExpect(jsonPath("$.accessToken").isNotEmpty())
					.andExpect(jsonPath("$.tokenType").value("Bearer")).andExpect(jsonPath("$.expiresIn").value(900))
					.andExpect(jsonPath("$.password").doesNotExist());

		} finally {

			usrR.deleteById(admin.getIdUser());
		}
	}

	// 45. Change the role to CUSTOMER and verify successful login
	@Test
	@Order(45)
	void loginAsCustomer() throws Exception {

		User customer = createTestUser("loginTestCustomer", "logincustomer@example.com", "customerTestPassword",
				UserRole.CUSTOMER);

		try {

			LoginReq req = createLoginRequest(customer.getUsername(), "customerTestPassword");

			helper.post(BASE_URL + "/login", req).andExpect(status().isOk())
					.andExpect(jsonPath("$.idUser").value(customer.getIdUser()))
					.andExpect(jsonPath("$.username").value("loginTestCustomer"))
					.andExpect(jsonPath("$.role").value("CUSTOMER"))
					.andExpect(jsonPath("$.msg").value("login successful"))
					.andExpect(jsonPath("$.accessToken").isString()).andExpect(jsonPath("$.accessToken").isNotEmpty())
					.andExpect(jsonPath("$.tokenType").value("Bearer")).andExpect(jsonPath("$.expiresIn").value(900))
					.andExpect(jsonPath("$.password").doesNotExist());

		} finally {

			usrR.deleteById(customer.getIdUser());
		}
	}

	// =========================================================
	// DELETE USER TESTS
	// =========================================================

	// 46. Reject deletion of a nonexistent user
	@Test
	@Order(46)
	void deleteIdNotExists() throws Exception {

		helper.delete(BASE_URL + "/delete/{idUser}", -1).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("usrn-ntfnd"));
	}

	// 47. Verify that an existing user can be deleted
	@Test
	@Order(47)
	void deleteUser() throws Exception {

		helper.delete(BASE_URL + "/delete/{idUser}", userId).andExpect(status().isOk())
				.andExpect(jsonPath("$.msg").value("delete successful"));

		assertFalse(usrR.existsById(userId));
	}

	// 48. Verify that deleting a user also deletes its cart
	@Test
	@Order(48)
	void cartIsDeleted() {

		assertNotNull(cartId);

		assertFalse(cartR.existsById(cartId));

		assertTrue(cartR.findByUser_IdUser(userId).isEmpty());
	}

	// 49. Verify that a deleted user can no longer be retrieved
	@Test
	@Order(49)
	void getDeletedUser() throws Exception {

		helper.get(BASE_URL + "/getByUsername/{username}", "user2").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("usrn-ntfnd"));
	}

	// 50. Verify that a deleted user can no longer log in
	@Test
	@Order(50)
	void loginAfterUserDeletion() throws Exception {

		LoginReq req = createLoginRequest("user2", "updatedPassword");

		helper.post(BASE_URL + "/login", req).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.msg").value("user-ntfnd"));
	}
	
	// =========================================================
	// CURRENT USER TESTS
	// =========================================================
	
	@Test
	@Order(51)
	void getCurrentUserAsCustomer() throws Exception {

	    User customer = createTestUser(
	            "meTestCustomer",
	            "mecustomer@example.com",
	            "customerTestPassword",
	            UserRole.CUSTOMER
	    );

	    try {

	        mockMvc.perform(
	                get(BASE_URL + "/me")
	                        .header(
	                                HttpHeaders.AUTHORIZATION,
	                                bearerToken(customer.getIdUser())
	                        )
	        )
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.idUser")
	                        .value(customer.getIdUser()))
	                .andExpect(jsonPath("$.username")
	                        .value(customer.getUsername()))
	                .andExpect(jsonPath("$.email")
	                        .value(customer.getEmail()))
	                .andExpect(jsonPath("$.role")
	                        .value("CUSTOMER"))
	                .andExpect(jsonPath("$.password")
	                        .doesNotHaveJsonPath());

	    } finally {

	        usrR.deleteById(customer.getIdUser());
	    }
	}
	
	@Test
	@Order(52)
	void getCurrentUserAsAdmin() throws Exception {

	    User admin = createTestUser(
	            "meTestAdmin",
	            "meadmin@example.com",
	            "adminTestPassword",
	            UserRole.ADMIN
	    );

	    try {

	        mockMvc.perform(
	                get(BASE_URL + "/me")
	                        .header(
	                                HttpHeaders.AUTHORIZATION,
	                                bearerToken(admin.getIdUser())
	                        )
	        )
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.idUser")
	                        .value(admin.getIdUser()))
	                .andExpect(jsonPath("$.username")
	                        .value(admin.getUsername()))
	                .andExpect(jsonPath("$.email")
	                        .value(admin.getEmail()))
	                .andExpect(jsonPath("$.role")
	                        .value("ADMIN"))
	                .andExpect(jsonPath("$.password")
	                        .doesNotHaveJsonPath());

	    } finally {

	        usrR.deleteById(admin.getIdUser());
	    }
	}
	
	@Test
	@Order(53)
	void getCurrentUserWithoutToken() throws Exception {

	    mockMvc.perform(
	            get(BASE_URL + "/me")
	    )
	            .andExpect(status().isUnauthorized())
	            .andExpect(header().string(
	                    HttpHeaders.WWW_AUTHENTICATE,
	                    "Bearer"
	            ))
	            .andExpect(jsonPath("$.msg")
	                    .value(
	                        "Autenticazione richiesta o token non valido."
	                    ))
	            .andExpect(jsonPath("$.idUser")
	                    .doesNotHaveJsonPath());
	}
	
	@Test
	@Order(54)
	void getCurrentUserWithInvalidToken() throws Exception {

	    mockMvc.perform(
	            get(BASE_URL + "/me")
	                    .header(
	                            HttpHeaders.AUTHORIZATION,
	                            "Bearer invalid.jwt.token"
	                    )
	    )
	            .andExpect(status().isUnauthorized())
	            .andExpect(header().string(
	                    HttpHeaders.WWW_AUTHENTICATE,
	                    "Bearer"
	            ))
	            .andExpect(jsonPath("$.msg")
	                    .value(
	                        "Autenticazione richiesta o token non valido."
	                    ))
	            .andExpect(jsonPath("$.idUser")
	                    .doesNotHaveJsonPath());
	}
	
	@Test
	@Order(55)
	void getCurrentUserWithDeletedUserToken() throws Exception {

	    User customer = createTestUser(
	            "deletedTokenCustomer",
	            "deletedtoken@example.com",
	            "customerTestPassword",
	            UserRole.CUSTOMER
	    );

	    Integer idUser = customer.getIdUser();

	    try {

	        // Generate a valid JWT before deleting the user
	        String authorization = bearerToken(idUser);

	        // Verify that the token works before deletion
	        mockMvc.perform(
	                get(BASE_URL + "/me")
	                        .header(
	                                HttpHeaders.AUTHORIZATION,
	                                authorization
	                        )
	        )
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.idUser")
	                        .value(idUser));

	        // Delete the user from the database
	        usrR.deleteById(idUser);

	        assertFalse(usrR.existsById(idUser));

	        // The previously valid JWT must now be rejected
	        mockMvc.perform(
	                get(BASE_URL + "/me")
	                        .header(
	                                HttpHeaders.AUTHORIZATION,
	                                authorization
	                        )
	        )
	                .andExpect(status().isUnauthorized())
	                .andExpect(jsonPath("$.msg")
	                        .value(
	                            "Autenticazione richiesta o token non valido."
	                        ))
	                .andExpect(jsonPath("$.idUser")
	                        .doesNotHaveJsonPath());

	    } finally {

	        if (usrR.existsById(idUser)) {
	            usrR.deleteById(idUser);
	        }
	    }
	}
	
	@Test
	@Order(56)
	void getCurrentUserAfterUsernameChange() throws Exception {

	    User customer = createTestUser(
	            "originalTokenUsername",
	            "tokenusername@example.com",
	            "customerTestPassword",
	            UserRole.CUSTOMER
	    );

	    Integer idUser = customer.getIdUser();

	    try {

	        // Generate a JWT using the original user data
	        String authorization = bearerToken(idUser);

	        mockMvc.perform(
	                get(BASE_URL + "/me")
	                        .header(
	                                HttpHeaders.AUTHORIZATION,
	                                authorization
	                        )
	        )
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.username")
	                        .value("originalTokenUsername"));

	        // Change the username in the database
	        User persistedUser = usrR.findById(idUser)
	                .orElseThrow();

	        persistedUser.setUsername("updatedTokenUsername");

	        usrR.saveAndFlush(persistedUser);

	        // The same JWT must remain valid
	        mockMvc.perform(
	                get(BASE_URL + "/me")
	                        .header(
	                                HttpHeaders.AUTHORIZATION,
	                                authorization
	                        )
	        )
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.idUser")
	                        .value(idUser))
	                .andExpect(jsonPath("$.username")
	                        .value("updatedTokenUsername"))
	                .andExpect(jsonPath("$.email")
	                        .value("tokenusername@example.com"))
	                .andExpect(jsonPath("$.role")
	                        .value("CUSTOMER"));

	    } finally {

	        usrR.deleteById(idUser);
	    }
	}
	
	@Test
	@Order(57)
	void updateProfileWithUnauthorizedFields() throws Exception {

	    User customer = createTestUser(
	            "profileSecurityCustomer",
	            "profilesecurity@example.com",
	            "testPassword",
	            UserRole.CUSTOMER
	    );

	    try {

	        User otherUser = createTestUser(
	                "profileSecurityTarget",
	                "profiletarget@example.com",
	                "targetPassword",
	                UserRole.CUSTOMER
	        );

	        try {

	            String requestBody = """
	                    {
	                        "idUser": %d,
	                        "username": "modifiedSecurityUsername",
	                        "role": "ADMIN",
	                        "password": "injectedPassword"
	                    }
	                    """.formatted(otherUser.getIdUser());

	            var result = mockMvc.perform(
	                    patch(BASE_URL + "/me/update")
	                            .header(
	                                    HttpHeaders.AUTHORIZATION,
	                                    bearerToken(customer.getIdUser())
	                            )
	                            .contentType(MediaType.APPLICATION_JSON)
	                            .content(requestBody)
	            ).andReturn();

	            int responseStatus = result.getResponse()
	                    .getStatus();

	            // Unknown fields may be ignored or rejected
	            assertTrue(
	                    responseStatus == 200
	                    || responseStatus == 400
	            );

	            User authenticatedUser = usrR
	                    .findById(customer.getIdUser())
	                    .orElseThrow();

	            User targetUser = usrR
	                    .findById(otherUser.getIdUser())
	                    .orElseThrow();

	            // Verify that protected fields cannot be modified
	            assertEquals(UserRole.CUSTOMER,
	                    authenticatedUser.getRole());

	            assertEquals(customer.getPassword(),
	                    authenticatedUser.getPassword());

	            assertEquals(customer.getEmail(),
	                    authenticatedUser.getEmail());

	            assertEquals(customer.getPhoneNumber(),
	                    authenticatedUser.getPhoneNumber());

	            // Verify that the other user remains unchanged
	            assertEquals(otherUser.getUsername(),
	                    targetUser.getUsername());

	            assertEquals(otherUser.getEmail(),
	                    targetUser.getEmail());

	            assertEquals(otherUser.getPassword(),
	                    targetUser.getPassword());

	            assertEquals(otherUser.getPhoneNumber(),
	                    targetUser.getPhoneNumber());

	            assertEquals(otherUser.getRole(),
	                    targetUser.getRole());

	            // Only the authenticated user's username may change
	            if (responseStatus == 200) {

	                assertEquals("modifiedSecurityUsername",
	                        authenticatedUser.getUsername());

	            } else {

	                assertEquals(customer.getUsername(),
	                        authenticatedUser.getUsername());
	            }

	        } finally {

	            usrR.deleteById(otherUser.getIdUser());
	        }

	    } finally {

	        usrR.deleteById(customer.getIdUser());
	    }
	}
	
}