package com.gomitolo.be.user;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.models.Cart;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.ICartRepository;
import com.gomitolo.be.repositories.IUserRepository;

import jakarta.persistence.EntityManager;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

	@Autowired
	private IUserRepository usrR;

	@Autowired
	private ICartRepository cartR;

	@Autowired
	private EntityManager entityManager;

	private User user;

	// ==============================
	// TEST SETUP
	// ==============================

	@BeforeEach
	void setUp() {

		// Create a test user before each test
		user = new User();

		user.setUsername("testUser");
		user.setEmail("testuser@example.com");
		user.setPassword("testPassword");
		user.setPhoneNumber("3331234567");
		user.setRole(UserRole.CUSTOMER);

		// Save the user in the H2 database
		user = usrR.saveAndFlush(user);
	}

	// Helper method used to create additional test users
	private User createUser(String username, String email, String phoneNumber) {

		User newUser = new User();

		newUser.setUsername(username);
		newUser.setEmail(email);
		newUser.setPassword("testPassword");
		newUser.setPhoneNumber(phoneNumber);

		return newUser;
	}

	// ==============================
	// CREATE USER
	// ==============================

	@Test
	void saveUserSuccessfully() {

		// Verify that Hibernate generated the primary key
		assertNotNull(user.getIdUser());

		// Reload the entity from the database
		entityManager.clear();

		User savedUser = usrR.findById(user.getIdUser()).orElseThrow();

		// Verify that all fields were saved correctly
		assertEquals("testUser", savedUser.getUsername());
		assertEquals("testuser@example.com", savedUser.getEmail());
		assertEquals("testPassword", savedUser.getPassword());
		assertEquals("3331234567", savedUser.getPhoneNumber());
		assertEquals(UserRole.CUSTOMER, savedUser.getRole());
	}

	@Test
	void defaultRoleIsCustomer() {

		// Create a user without explicitly assigning a role
		User newUser = createUser("defaultUser", "default@example.com", "3331234568");

		User savedUser = usrR.saveAndFlush(newUser);

		// Verify the default role defined in the User entity
		assertEquals(UserRole.CUSTOMER, savedUser.getRole());
	}

	// ==============================
	// FIND USER BY ID
	// ==============================

	@Test
	void findUserByExistingId() {

		Optional<User> result = usrR.findById(user.getIdUser());

		assertTrue(result.isPresent());
		assertEquals("testUser", result.get().getUsername());
	}

	@Test
	void findUserByNonExistingId() {

		// Search for an ID that does not exist
		Optional<User> result = usrR.findById(-1);

		assertTrue(result.isEmpty());
	}

	// ==============================
	// FIND USER BY USERNAME
	// ==============================

	@Test
	void findUserByExistingUsername() {

		Optional<User> result = usrR.findByUsername("testUser");

		assertTrue(result.isPresent());
		assertEquals(user.getIdUser(), result.get().getIdUser());
	}

	@Test
	void findUserByNonExistingUsername() {

		Optional<User> result = usrR.findByUsername("nonExistingUser");

		assertTrue(result.isEmpty());
	}

	// ==============================
	// EXISTS BY USERNAME
	// ==============================

	@Test
	void existingUsernameReturnsTrue() {

		assertTrue(usrR.existsByUsername("testUser"));
	}

	@Test
	void nonExistingUsernameReturnsFalse() {

		assertFalse(usrR.existsByUsername("unknownUser"));
	}

	// ==============================
	// EXISTS BY EMAIL
	// ==============================

	@Test
	void existingEmailReturnsTrue() {

		assertTrue(usrR.existsByEmail("testuser@example.com"));
	}

	@Test
	void nonExistingEmailReturnsFalse() {

		assertFalse(usrR.existsByEmail("unknown@example.com"));
	}

	// ==============================
	// EXISTS BY PHONE NUMBER
	// ==============================

	@Test
	void existingPhoneNumberReturnsTrue() {

		assertTrue(usrR.existsByPhoneNumber("3331234567"));
	}

	@Test
	void nonExistingPhoneNumberReturnsFalse() {

		assertFalse(usrR.existsByPhoneNumber("0000000000"));
	}

	// ==============================
	// PARTIAL USERNAME SEARCH
	// ==============================

	@Test
	void findUserByPartialUsername() {

		// Search using only part of the username
		List<User> result = usrR.findByUsernameContainingIgnoreCase("stUs");

		assertEquals(1, result.size());
		assertEquals("testUser", result.get(0).getUsername());
	}

	@Test
	void findUserByUsernameIgnoringCase() {

		// Verify that the search is case-insensitive
		List<User> result = usrR.findByUsernameContainingIgnoreCase("TESTUSER");

		assertEquals(1, result.size());
		assertEquals("testUser", result.get(0).getUsername());
	}

	@Test
	void findMultipleUsersByPartialUsername() {

		// Create another user matching the same search criteria
		User secondUser = createUser("testUserTwo", "second@example.com", "3331234569");

		usrR.saveAndFlush(secondUser);

		List<User> result = usrR.findByUsernameContainingIgnoreCase("testUser");

		// Verify that both matching users are returned
		assertEquals(2, result.size());

		assertTrue(result.stream().anyMatch(u -> u.getUsername().equals("testUser")));

		assertTrue(result.stream().anyMatch(u -> u.getUsername().equals("testUserTwo")));
	}

	@Test
	void partialUsernameSearchWithoutResults() {

		List<User> result = usrR.findByUsernameContainingIgnoreCase("xyz987");

		// A search without matches must return an empty list
		assertTrue(result.isEmpty());
	}

	// ==============================
	// UPDATE USER
	// ==============================

	@Test
	void updateUserSuccessfully() {

		Integer userId = user.getIdUser();

		// Modify the existing user's information
		user.setUsername("updatedUser");
		user.setEmail("updated@example.com");
		user.setPassword("updatedPassword");
		user.setPhoneNumber("3339876543");
		user.setRole(UserRole.ADMIN);

		usrR.saveAndFlush(user);

		// Clear the persistence context to reload from the database
		entityManager.clear();

		User updatedUser = usrR.findById(userId).orElseThrow();

		assertEquals("updatedUser", updatedUser.getUsername());
		assertEquals("updated@example.com", updatedUser.getEmail());
		assertEquals("updatedPassword", updatedUser.getPassword());
		assertEquals("3339876543", updatedUser.getPhoneNumber());
		assertEquals(UserRole.ADMIN, updatedUser.getRole());
	}

	// ==============================
	// DELETE USER
	// ==============================

	@Test
	void deleteUserSuccessfully() {

		Integer userId = user.getIdUser();

		// Delete the user and execute the SQL statement
		usrR.delete(user);
		usrR.flush();

		entityManager.clear();

		// Verify that the user no longer exists
		assertFalse(usrR.existsById(userId));
	}

	// ==============================
	// UNIQUE CONSTRAINTS
	// ==============================

	@Test
	void duplicateUsernameThrowsException() {

		User duplicateUser = createUser("testUser", "different@example.com", "3330000001");

		// The database must reject duplicate usernames
		assertThrows(DataIntegrityViolationException.class, () -> usrR.saveAndFlush(duplicateUser));
	}

	@Test
	void duplicateEmailThrowsException() {

		User duplicateUser = createUser("differentUser", "testuser@example.com", "3330000002");

		// The database must reject duplicate email addresses
		assertThrows(DataIntegrityViolationException.class, () -> usrR.saveAndFlush(duplicateUser));
	}

	@Test
	void duplicatePhoneNumberThrowsException() {

		User duplicateUser = createUser("differentUser", "different@example.com", "3331234567");

		// The database must reject duplicate phone numbers
		assertThrows(DataIntegrityViolationException.class, () -> usrR.saveAndFlush(duplicateUser));
	}

	// ==============================
	// USER AND CART RELATIONSHIP
	// ==============================

	@Test
	void saveUserWithCart() {

		// Create a new cart
		Cart cart = new Cart();

		// Set both sides of the bidirectional relationship
		cart.setUser(user);
		user.setCart(cart);

		// CascadeType.ALL must persist the cart
		usrR.saveAndFlush(user);

		entityManager.clear();

		// Retrieve the cart associated with the user
		Optional<Cart> result = cartR.findByUser_IdUser(user.getIdUser());

		assertTrue(result.isPresent());
		assertNotNull(result.get().getId());

		assertEquals(user.getIdUser(), result.get().getUser().getIdUser());
	}

	@Test
	void deletingUserAlsoDeletesCart() {

	    // Create a new cart
	    Cart cart = new Cart();

	    // Establish both sides of the bidirectional relationship
	    cart.setUser(user);
	    user.setCart(cart);

	    // Persist the user and cascade the operation to the cart
	    usrR.saveAndFlush(user);

	    Integer userId = user.getIdUser();

	    // Clear the persistence context to retrieve fresh entities
	    // directly from the database
	    entityManager.clear();

	    // Retrieve the persisted cart associated with the user
	    Cart savedCart = cartR.findByUser_IdUser(userId)
	            .orElseThrow();

	    // Retrieve the ID generated by the database
	    Integer cartId = savedCart.getId();

	    // Verify that the cart was successfully persisted
	    assertNotNull(cartId);
	    assertTrue(cartR.existsById(cartId));

	    // Retrieve the persisted user
	    User savedUser = usrR.findById(userId)
	            .orElseThrow();

	    // Delete the user and execute the SQL statements
	    usrR.delete(savedUser);
	    usrR.flush();

	    // Clear the persistence context before checking the database
	    entityManager.clear();

	    // Verify that the user was deleted
	    assertFalse(usrR.existsById(userId),
	            "The user should have been deleted");

	    // Verify that the associated cart was deleted by cascade
	    assertFalse(cartR.existsById(cartId),
	            "The associated cart should have been deleted");
	}
}