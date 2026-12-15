package com.gomitolo.be.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.gomitolo.be.dto.input.LoginReq;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.dto.output.LoginDTO;
import com.gomitolo.be.dto.output.UserDTO;
import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.services.implementations.UserImpl;
import com.gomitolo.be.services.interfaces.ICartServices;

@ExtendWith(MockitoExtension.class)
class UserImplTest {

	// Mock the dependencies required by UserImpl
	@Mock
	private IUserRepository usrR;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private ICartServices cartS;

	// Create the real service and inject the mocked dependencies
	@InjectMocks
	private UserImpl usrS;

	private User user;
	private UserReq req;
	private LoginReq loginReq;

	// ==============================
	// TEST SETUP
	// ==============================

	@BeforeEach
	void setUp() {

		// Create an existing user for the tests
		user = new User();
		user.setIdUser(1);
		user.setUsername("testUser");
		user.setPassword("encodedPassword");
		user.setEmail("testuser@example.com");
		user.setPhoneNumber("3331234567");
		user.setRole(UserRole.CUSTOMER);

		// Create a valid user request
		req = new UserReq();
		req.setUsername("newUser");
		req.setPassword("testPassword");
		req.setEmail("newuser@example.com");
		req.setPhoneNumber("3339876543");

		// Create a valid login request
		loginReq = new LoginReq();
		loginReq.setUsername("testUser");
		loginReq.setPassword("testPassword");
	}

	// ==============================
	// CREATE USER
	// ==============================

	@Test
	void createUserSuccessfully() throws Exception {

		// Simulate the absence of duplicate user information
		when(usrR.existsByUsername(req.getUsername())).thenReturn(false);

		when(usrR.existsByEmail(req.getEmail())).thenReturn(false);

		when(usrR.existsByPhoneNumber(req.getPhoneNumber())).thenReturn(false);

		// Simulate password encoding
		when(passwordEncoder.encode(req.getPassword())).thenReturn("encodedPassword");

		// Simulate the ID generated when saving the user
		when(usrR.save(any(User.class))).thenAnswer(invocation -> {

			User savedUser = invocation.getArgument(0);
			savedUser.setIdUser(1);

			return savedUser;
		});

		// Execute the service method
		usrS.create(req);

		// Capture the user passed to the repository
		ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

		verify(usrR).save(captor.capture());

		User savedUser = captor.getValue();

		// Verify that the user information is correct
		assertEquals("newUser", savedUser.getUsername());
		assertEquals("newuser@example.com", savedUser.getEmail());
		assertEquals("3339876543", savedUser.getPhoneNumber());
		assertEquals("encodedPassword", savedUser.getPassword());
		assertEquals(UserRole.CUSTOMER, savedUser.getRole());

		// Verify that the password encoder was called
		verify(passwordEncoder).encode("testPassword");

		// Verify that a cart was created for the new user
		verify(cartS).create(1);
	}

	@Test
	void createUserWithDuplicateUsername() throws Exception {

	    // Simulate an existing username
	    when(usrR.existsByUsername(req.getUsername()))
	            .thenReturn(true);

	    // Verify that the service throws the correct exception
	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.create(req)
	    );

	    assertEquals("usrn-exists", exception.getMessage());

	    // Verify that no user was saved
	    verify(usrR, never()).save(any(User.class));

	    // Verify that no password was encoded or cart created
	    verifyNoInteractions(passwordEncoder, cartS);
	}
	
	@Test
	void createUserWithDuplicateEmail() throws Exception {

	    // Simulate an available username but an existing email
	    when(usrR.existsByUsername(req.getUsername()))
	            .thenReturn(false);

	    when(usrR.existsByEmail(req.getEmail()))
	            .thenReturn(true);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.create(req)
	    );

	    assertEquals("email-exists", exception.getMessage());

	    // Verify that the creation process was interrupted
	    verify(usrR, never()).save(any(User.class));
	    verifyNoInteractions(passwordEncoder, cartS);
	}
	
	@Test
	void createUserWithDuplicatePhoneNumber() throws Exception {

	    // Simulate available username and email
	    when(usrR.existsByUsername(req.getUsername()))
	            .thenReturn(false);

	    when(usrR.existsByEmail(req.getEmail()))
	            .thenReturn(false);

	    // Simulate an existing phone number
	    when(usrR.existsByPhoneNumber(req.getPhoneNumber()))
	            .thenReturn(true);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.create(req)
	    );

	    assertEquals("phone-exists", exception.getMessage());

	    verify(usrR, never()).save(any(User.class));
	    verifyNoInteractions(passwordEncoder, cartS);
	}
	
	@Test
	void createUserWithoutPhoneNumber() throws Exception {

	    // Remove the optional phone number
	    req.setPhoneNumber(null);

	    when(usrR.existsByUsername(req.getUsername()))
	            .thenReturn(false);

	    when(usrR.existsByEmail(req.getEmail()))
	            .thenReturn(false);

	    when(passwordEncoder.encode(req.getPassword()))
	            .thenReturn("encodedPassword");

	    when(usrR.save(any(User.class)))
	            .thenAnswer(invocation -> {

	                User savedUser = invocation.getArgument(0);
	                savedUser.setIdUser(1);

	                return savedUser;
	            });

	    usrS.create(req);

	    ArgumentCaptor<User> captor =
	            ArgumentCaptor.forClass(User.class);

	    verify(usrR).save(captor.capture());

	    // Verify that the optional field remains null
	    assertNull(captor.getValue().getPhoneNumber());

	    // Verify that the phone number lookup was skipped
	    verify(usrR, never()).existsByPhoneNumber(any());

	    // Verify that the cart was created
	    verify(cartS).create(1);
	}
	
	@Test
	void createUserAlwaysAssignsCustomerRole() throws Exception {

	    // Simulate a request attempting to create an administrator
	    req.setRole("ADMIN");

	    when(usrR.existsByUsername(req.getUsername()))
	            .thenReturn(false);

	    when(usrR.existsByEmail(req.getEmail()))
	            .thenReturn(false);

	    when(usrR.existsByPhoneNumber(req.getPhoneNumber()))
	            .thenReturn(false);

	    when(passwordEncoder.encode(req.getPassword()))
	            .thenReturn("encodedPassword");

	    when(usrR.save(any(User.class)))
	            .thenAnswer(invocation -> {

	                User savedUser = invocation.getArgument(0);
	                savedUser.setIdUser(1);

	                return savedUser;
	            });

	    usrS.create(req);

	    ArgumentCaptor<User> captor =
	            ArgumentCaptor.forClass(User.class);

	    verify(usrR).save(captor.capture());

	    // Verify that the requested ADMIN role was ignored
	    assertEquals(
	            UserRole.CUSTOMER,
	            captor.getValue().getRole()
	    );

	    verify(cartS).create(1);
	}
	
	// ==============================
	// LIST USERS
	// ==============================

	@Test
	void listUsersSuccessfully() {

	    // Create a second user
	    User secondUser = new User();
	    secondUser.setIdUser(2);
	    secondUser.setUsername("adminUser");
	    secondUser.setEmail("admin@example.com");
	    secondUser.setRole(UserRole.ADMIN);

	    // Simulate the repository returning two users
	    when(usrR.findAll())
	            .thenReturn(List.of(user, secondUser));

	    List<UserDTO> result = usrS.list();

	    // Verify the number of returned DTOs
	    assertEquals(2, result.size());

	    // Verify the first user
	    assertEquals("testUser", result.get(0).getUsername());
	    assertEquals("CUSTOMER", result.get(0).getRole());

	    // Verify the second user
	    assertEquals("adminUser", result.get(1).getUsername());
	    assertEquals("ADMIN", result.get(1).getRole());

	    verify(usrR).findAll();
	}
	
	@Test
	void listUsersWithoutResults() {

	    // Simulate an empty database
	    when(usrR.findAll()).thenReturn(List.of());

	    List<UserDTO> result = usrS.list();

	    // Verify that an empty list is returned instead of null
	    assertNotNull(result);
	    assertTrue(result.isEmpty());

	    verify(usrR).findAll();
	}
	
	// ==============================
	// GET USER BY ID
	// ==============================

	@Test
	void getUserByExistingId() throws Exception {

	    // Simulate an existing user
	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    UserDTO result = usrS.getById(1);

	    // Verify the DTO information
	    assertNotNull(result);
	    assertEquals(1, result.getIdUser());
	    assertEquals("testUser", result.getUsername());
	    assertEquals("testuser@example.com", result.getEmail());
	    assertEquals("3331234567", result.getPhoneNumber());
	    assertEquals("CUSTOMER", result.getRole());

	    verify(usrR).findById(1);
	}
	
	@Test
	void getUserByNonExistingId() {

	    // Simulate a user that does not exist
	    when(usrR.findById(99))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.getById(99)
	    );

	    assertEquals("usrn-ntfnd", exception.getMessage());

	    verify(usrR).findById(99);
	}
	
	// ==============================
	// GET USER BY USERNAME
	// ==============================

	@Test
	void getUserByExistingUsername() throws Exception {

	    when(usrR.findByUsername("testUser"))
	            .thenReturn(Optional.of(user));

	    UserDTO result = usrS.getByUsername("testUser");

	    // Verify the returned user information
	    assertNotNull(result);
	    assertEquals(1, result.getIdUser());
	    assertEquals("testUser", result.getUsername());
	    assertEquals("testuser@example.com", result.getEmail());
	    assertEquals("3331234567", result.getPhoneNumber());
	    assertEquals("CUSTOMER", result.getRole());

	    verify(usrR).findByUsername("testUser");
	}
	
	@Test
	void getUserByNonExistingUsername() {

	    when(usrR.findByUsername("unknownUser"))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.getByUsername("unknownUser")
	    );

	    assertEquals("usrn-ntfnd", exception.getMessage());

	    verify(usrR).findByUsername("unknownUser");
	}
	
	// ==============================
	// PARTIAL USERNAME SEARCH
	// ==============================

	@Test
	void searchByPartialUsername() throws Exception {

	    // Simulate a matching user
	    when(usrR.findByUsernameContainingIgnoreCase("test"))
	            .thenReturn(List.of(user));

	    List<UserDTO> result = usrS.searchByUsername("test");

	    // Verify the returned DTO
	    assertEquals(1, result.size());
	    assertEquals("testUser", result.get(0).getUsername());

	    verify(usrR).findByUsernameContainingIgnoreCase("test");
	}
	
	@Test
	void searchByUsernameWithMultipleResults() throws Exception {

	    // Create another matching user
	    User secondUser = new User();
	    secondUser.setIdUser(2);
	    secondUser.setUsername("testUserTwo");
	    secondUser.setEmail("second@example.com");
	    secondUser.setRole(UserRole.CUSTOMER);

	    when(usrR.findByUsernameContainingIgnoreCase("test"))
	            .thenReturn(List.of(user, secondUser));

	    List<UserDTO> result = usrS.searchByUsername("test");

	    // Verify that all matching users were mapped to DTOs
	    assertEquals(2, result.size());
	    assertEquals("testUser", result.get(0).getUsername());
	    assertEquals("testUserTwo", result.get(1).getUsername());

	    verify(usrR).findByUsernameContainingIgnoreCase("test");
	}
	
	@Test
	void searchByUsernameWithoutResults() throws Exception {

	    when(usrR.findByUsernameContainingIgnoreCase("xyz"))
	            .thenReturn(List.of());

	    List<UserDTO> result = usrS.searchByUsername("xyz");

	    // Verify that the service returns an empty list
	    assertNotNull(result);
	    assertTrue(result.isEmpty());

	    verify(usrR).findByUsernameContainingIgnoreCase("xyz");
	}
	
	// ==============================
	// DELETE USER
	// ==============================

	@Test
	void deleteUserSuccessfully() throws Exception {

	    req.setIdUser(1);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Execute the deletion
	    usrS.delete(req);

	    // Verify that the correct user was deleted
	    verify(usrR).findById(1);
	    verify(usrR).delete(user);
	}
	
	@Test
	void deleteNonExistingUser() {

	    req.setIdUser(99);

	    when(usrR.findById(99))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.delete(req)
	    );

	    assertEquals("usrn-ntfnd", exception.getMessage());

	    // Verify that no deletion was performed
	    verify(usrR, never()).delete(any(User.class));
	}
	
	// ==============================
	// LOGIN
	// ==============================

	@Test
	void loginSuccessfullyAsCustomer() throws Exception {

	    // Simulate an existing user
	    when(usrR.findByUsername(loginReq.getUsername()))
	            .thenReturn(Optional.of(user));

	    // Simulate a valid password
	    when(passwordEncoder.matches(
	            loginReq.getPassword(),
	            user.getPassword()
	    )).thenReturn(true);

	    LoginDTO result = usrS.login(loginReq);

	    // Verify the login response
	    assertNotNull(result);
	    assertEquals(1, result.getIdUser());
	    assertEquals("testUser", result.getUsername());
	    assertEquals("CUSTOMER", result.getRole());
	    assertEquals("login successful", result.getMsg());

	    verify(usrR).findByUsername("testUser");

	    verify(passwordEncoder).matches(
	            "testPassword",
	            "encodedPassword"
	    );
	}
	
	@Test
	void loginSuccessfullyAsAdmin() throws Exception {

	    // Assign the administrator role
	    user.setRole(UserRole.ADMIN);

	    when(usrR.findByUsername(loginReq.getUsername()))
	            .thenReturn(Optional.of(user));

	    when(passwordEncoder.matches(
	            loginReq.getPassword(),
	            user.getPassword()
	    )).thenReturn(true);

	    LoginDTO result = usrS.login(loginReq);

	    // Verify the administrator login response
	    assertEquals(1, result.getIdUser());
	    assertEquals("testUser", result.getUsername());
	    assertEquals("ADMIN", result.getRole());
	    assertEquals("login successful", result.getMsg());
	}
	
	@Test
	void loginWithNonExistingUsername() {

	    // Simulate a user that does not exist
	    when(usrR.findByUsername(loginReq.getUsername()))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.login(loginReq)
	    );

	    assertEquals("user-ntfnd", exception.getMessage());

	    // Password verification must not occur
	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void loginWithInvalidPassword() {

	    when(usrR.findByUsername(loginReq.getUsername()))
	            .thenReturn(Optional.of(user));

	    // Simulate an invalid password
	    when(passwordEncoder.matches(
	            loginReq.getPassword(),
	            user.getPassword()
	    )).thenReturn(false);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.login(loginReq)
	    );

	    assertEquals("user-ntfnd", exception.getMessage());

	    verify(passwordEncoder).matches(
	            "testPassword",
	            "encodedPassword"
	    );
	}
	
	// ==============================
	// UPDATE USER
	// ==============================

	@Test
	void updateNonExistingUser() {

	    req.setIdUser(99);

	    // Simulate a user that does not exist
	    when(usrR.findById(99))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.update(req)
	    );

	    // Verify the correct error code
	    assertEquals("usrn-ntfnd", exception.getMessage());

	    // Verify that no update was performed
	    verify(usrR, never()).save(any(User.class));
	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void updateUsernameSuccessfully() throws Exception {

	    // Create a request containing only the field to update
	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setUsername("updatedUser");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate an available username
	    when(usrR.existsByUsername("updatedUser"))
	            .thenReturn(false);

	    usrS.update(updateReq);

	    // Verify the updated username
	    assertEquals("updatedUser", user.getUsername());

	    // Verify that the other fields remain unchanged
	    assertEquals("testuser@example.com", user.getEmail());
	    assertEquals("encodedPassword", user.getPassword());
	    assertEquals("3331234567", user.getPhoneNumber());
	    assertEquals(UserRole.CUSTOMER, user.getRole());

	    verify(usrR).save(user);
	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void updateUsernameWithDuplicateValue() {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setUsername("existingUser");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate a username belonging to another user
	    when(usrR.existsByUsername("existingUser"))
	            .thenReturn(true);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.update(updateReq)
	    );

	    assertEquals("usrn-exists", exception.getMessage());

	    // Verify that the original username was preserved
	    assertEquals("testUser", user.getUsername());

	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void updateEmailSuccessfully() throws Exception {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setEmail("updated@example.com");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate an available email address
	    when(usrR.existsByEmail("updated@example.com"))
	            .thenReturn(false);

	    usrS.update(updateReq);

	    // Verify that only the email was updated
	    assertEquals("updated@example.com", user.getEmail());
	    assertEquals("testUser", user.getUsername());
	    assertEquals("encodedPassword", user.getPassword());

	    verify(usrR).save(user);
	}
	
	@Test
	void updateEmailWithDuplicateValue() {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setEmail("existing@example.com");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate an email belonging to another user
	    when(usrR.existsByEmail("existing@example.com"))
	            .thenReturn(true);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.update(updateReq)
	    );

	    assertEquals("email-exists", exception.getMessage());

	    // Verify that the original email was preserved
	    assertEquals("testuser@example.com", user.getEmail());

	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void updatePhoneNumberSuccessfully() throws Exception {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setPhoneNumber("3339999999");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate an available phone number
	    when(usrR.existsByPhoneNumber("3339999999"))
	            .thenReturn(false);

	    usrS.update(updateReq);

	    // Verify the updated phone number
	    assertEquals("3339999999", user.getPhoneNumber());

	    verify(usrR).save(user);
	}
	
	@Test
	void updatePhoneNumberWithDuplicateValue() {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setPhoneNumber("3339999999");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate a phone number belonging to another user
	    when(usrR.existsByPhoneNumber("3339999999"))
	            .thenReturn(true);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.update(updateReq)
	    );

	    assertEquals("phone-exists", exception.getMessage());

	    // Verify that the original phone number was preserved
	    assertEquals("3331234567", user.getPhoneNumber());

	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void updatePasswordSuccessfully() throws Exception {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setPassword("newPassword");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate the encoding of the new password
	    when(passwordEncoder.encode("newPassword"))
	            .thenReturn("newEncodedPassword");

	    usrS.update(updateReq);

	    // Verify that the encoded password was assigned
	    assertEquals("newEncodedPassword", user.getPassword());

	    // Verify that the password encoder was called
	    verify(passwordEncoder).encode("newPassword");

	    verify(usrR).save(user);
	}
	
	@Test
	void updateWithEmptyPassword() throws Exception {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setPassword("");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.update(updateReq);

	    // An empty password must not replace the current password
	    assertEquals("encodedPassword", user.getPassword());

	    // Verify that no password encoding occurred
	    verifyNoInteractions(passwordEncoder);

	    verify(usrR).save(user);
	}
	
	@Test
	void updateWithBlankPassword() throws Exception {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setPassword("   ");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.update(updateReq);

	    // A blank password must be ignored
	    assertEquals("encodedPassword", user.getPassword());

	    verifyNoInteractions(passwordEncoder);

	    verify(usrR).save(user);
	}
	
	@Test
	void updateRoleToAdmin() throws Exception {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole("ADMIN");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.update(updateReq);

	    // Verify the new administrator role
	    assertEquals(UserRole.ADMIN, user.getRole());

	    verify(usrR).save(user);
	}
	
	@Test
	void updateRoleToCustomer() throws Exception {

	    // Set the initial role to ADMIN
	    user.setRole(UserRole.ADMIN);

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole("CUSTOMER");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.update(updateReq);

	    // Verify that the role was changed to CUSTOMER
	    assertEquals(UserRole.CUSTOMER, user.getRole());

	    verify(usrR).save(user);
	}
	
	@Test
	void updateRoleIgnoringCaseAndSpaces() throws Exception {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole("  AdMiN  ");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.update(updateReq);

	    // Verify that spaces and letter case are handled correctly
	    assertEquals(UserRole.ADMIN, user.getRole());

	    verify(usrR).save(user);
	}
	
	@Test
	void updateWithInvalidRole() {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole("INVALID_ROLE");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Verify that an invalid role is rejected
	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.update(updateReq)
	    );

	    assertEquals("role-ntfnd", exception.getMessage());

	    // Verify that the original role was preserved
	    assertEquals(UserRole.CUSTOMER, user.getRole());

	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void updateWithoutChangingAnyField() throws Exception {

	    // Create a request containing only the user ID
	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.update(updateReq);

	    // Verify that all original values were preserved
	    assertEquals("testUser", user.getUsername());
	    assertEquals("testuser@example.com", user.getEmail());
	    assertEquals("encodedPassword", user.getPassword());
	    assertEquals("3331234567", user.getPhoneNumber());
	    assertEquals(UserRole.CUSTOMER, user.getRole());

	    // Verify that unnecessary duplicate checks were skipped
	    verify(usrR, never()).existsByUsername(any());
	    verify(usrR, never()).existsByEmail(any());
	    verify(usrR, never()).existsByPhoneNumber(any());

	    verifyNoInteractions(passwordEncoder);

	    verify(usrR).save(user);
	}
	
	@Test
	void updateAllUserFieldsSuccessfully() throws Exception {

	    // Prepare a complete update request
	    UserReq updateReq = new UserReq();

	    updateReq.setIdUser(1);
	    updateReq.setUsername("updatedUser");
	    updateReq.setEmail("updated@example.com");
	    updateReq.setPassword("newPassword");
	    updateReq.setPhoneNumber("3339999999");
	    updateReq.setRole("ADMIN");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate available user information
	    when(usrR.existsByUsername("updatedUser"))
	            .thenReturn(false);

	    when(usrR.existsByEmail("updated@example.com"))
	            .thenReturn(false);

	    when(usrR.existsByPhoneNumber("3339999999"))
	            .thenReturn(false);

	    // Simulate password encoding
	    when(passwordEncoder.encode("newPassword"))
	            .thenReturn("newEncodedPassword");

	    usrS.update(updateReq);

	    // Verify that all requested fields were updated
	    assertEquals("updatedUser", user.getUsername());
	    assertEquals("updated@example.com", user.getEmail());
	    assertEquals("newEncodedPassword", user.getPassword());
	    assertEquals("3339999999", user.getPhoneNumber());
	    assertEquals(UserRole.ADMIN, user.getRole());

	    // Verify that the primary key was not modified
	    assertEquals(1, user.getIdUser());

	    verify(usrR).save(user);
	    verify(passwordEncoder).encode("newPassword");
	}
	
	@Test
	void updateWithSameUsernameThrowsException() {

	    UserReq updateReq = new UserReq();
	    updateReq.setIdUser(1);
	    updateReq.setUsername("testUser");

	    // Simulate an existing user
	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate the username already existing in the database
	    when(usrR.existsByUsername("testUser"))
	            .thenReturn(true);

	    // Verify that the current service rejects the existing username
	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.update(updateReq)
	    );

	    // Verify the correct error code
	    assertEquals("usrn-exists", exception.getMessage());

	    // Verify that the original username was preserved
	    assertEquals("testUser", user.getUsername());

	    // Verify that the duplicate check was performed
	    verify(usrR).existsByUsername("testUser");

	    // Verify that no update was saved
	    verify(usrR, never()).save(any(User.class));
	}
	
	
}