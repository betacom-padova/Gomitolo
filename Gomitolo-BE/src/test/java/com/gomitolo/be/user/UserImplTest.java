package com.gomitolo.be.user;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.gomitolo.be.dto.input.ChangePasswordReq;
import com.gomitolo.be.dto.input.DeleteAccountReq;
import com.gomitolo.be.dto.input.LoginReq;
import com.gomitolo.be.dto.input.UpdateProfileReq;
import com.gomitolo.be.dto.input.UpdateRoleReq;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.dto.output.LoginDTO;
import com.gomitolo.be.dto.output.UserDTO;
import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.exceptions.GomitoloException;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.security.authentication.AuthenticatedUserService;
import com.gomitolo.be.security.jwt.JwtService;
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
	
	@Mock
	private JwtService jwtService;

	@Mock
	private AuthenticatedUserService authenticatedUserService;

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
	// AUTHENTICATION HELPERS
	// ==============================

	// Simulate administrator privileges
	private void authenticateAsAdmin() {
	    when(authenticatedUserService.isAdmin())
	            .thenReturn(true);
	}

	// Simulate customer privileges
	private void authenticateAsCustomer() {
	    when(authenticatedUserService.isAdmin())
	            .thenReturn(false);
	}
	
	// Simulate the authenticated user ID
	private void authenticateAsUser(Integer idUser) {
	    when(authenticatedUserService.getCurrentUserId())
	            .thenReturn(idUser);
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

	    authenticateAsAdmin();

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

	    verify(authenticatedUserService).isAdmin();
	    verify(usrR).findAll();
	}
	
	@Test
	void listUsersWithoutResults() {

	    authenticateAsAdmin();

	    // Simulate an empty database
	    when(usrR.findAll()).thenReturn(List.of());

	    List<UserDTO> result = usrS.list();

	    // Verify that an empty list is returned instead of null
	    assertNotNull(result);
	    assertTrue(result.isEmpty());

	    verify(authenticatedUserService).isAdmin();
	    verify(usrR).findAll();
	}
	
	@Test
	void listUsersAsCustomer() {

	    authenticateAsCustomer();

	    // Verify that customers cannot retrieve the user list
	    AccessDeniedException exception = assertThrows(
	            AccessDeniedException.class,
	            () -> usrS.list()
	    );

	    assertEquals(
	            "Administrator privileges required",
	            exception.getMessage()
	    );

	    verify(authenticatedUserService).isAdmin();

	    // The repository must not be accessed
	    verifyNoInteractions(usrR);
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

	    authenticateAsAdmin();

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

	    verify(authenticatedUserService).isAdmin();
	    verify(usrR).findByUsername("testUser");
	}
	
	@Test
	void getUserByNonExistingUsername() {

	    authenticateAsAdmin();

	    when(usrR.findByUsername("unknownUser"))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.getByUsername("unknownUser")
	    );

	    assertEquals("usrn-ntfnd", exception.getMessage());

	    verify(authenticatedUserService).isAdmin();
	    verify(usrR).findByUsername("unknownUser");
	}
	
	@Test
	void getUserByUsernameAsCustomer() {

	    authenticateAsCustomer();

	    // Verify that customers cannot retrieve other users
	    AccessDeniedException exception = assertThrows(
	            AccessDeniedException.class,
	            () -> usrS.getByUsername("testUser")
	    );

	    assertEquals(
	            "Administrator privileges required",
	            exception.getMessage()
	    );

	    verify(authenticatedUserService).isAdmin();
	    verifyNoInteractions(usrR);
	}
	
	// ==============================
	// PARTIAL USERNAME SEARCH
	// ==============================

	@Test
	void searchByPartialUsername() throws Exception {

	    authenticateAsAdmin();

	    // Simulate a matching user
	    when(usrR.findByUsernameContainingIgnoreCase("test"))
	            .thenReturn(List.of(user));

	    List<UserDTO> result = usrS.searchByUsername("test");

	    // Verify the returned DTO
	    assertEquals(1, result.size());
	    assertEquals("testUser", result.get(0).getUsername());

	    verify(authenticatedUserService).isAdmin();
	    verify(usrR).findByUsernameContainingIgnoreCase("test");
	}
	
	@Test
	void searchByUsernameWithMultipleResults() throws Exception {

	    authenticateAsAdmin();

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

	    verify(authenticatedUserService).isAdmin();
	    verify(usrR).findByUsernameContainingIgnoreCase("test");
	}
	
	@Test
	void searchByUsernameWithoutResults() throws Exception {

	    authenticateAsAdmin();

	    when(usrR.findByUsernameContainingIgnoreCase("xyz"))
	            .thenReturn(List.of());

	    List<UserDTO> result = usrS.searchByUsername("xyz");

	    // Verify that the service returns an empty list
	    assertNotNull(result);
	    assertTrue(result.isEmpty());

	    verify(authenticatedUserService).isAdmin();
	    verify(usrR).findByUsernameContainingIgnoreCase("xyz");
	}
	
	@Test
	void searchByUsernameAsCustomer() {

	    authenticateAsCustomer();

	    // Verify that customers cannot search for other users
	    AccessDeniedException exception = assertThrows(
	            AccessDeniedException.class,
	            () -> usrS.searchByUsername("test")
	    );

	    assertEquals(
	            "Administrator privileges required",
	            exception.getMessage()
	    );

	    verify(authenticatedUserService).isAdmin();
	    verifyNoInteractions(usrR);
	}
	
	// ==============================
	// DELETE USER AS ADMIN
	// ==============================
	
	@Test
	void deleteUserSuccessfully() throws Exception {

	    authenticateAsAdmin();
	    authenticateAsUser(2);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.deleteUser(1);

	    // Verify administrator authorization
	    verify(authenticatedUserService).isAdmin();
	    verify(authenticatedUserService).getCurrentUserId();

	    // Verify user deletion
	    verify(usrR).findById(1);
	    verify(usrR).delete(user);

	    // Deleting a customer does not require counting administrators
	    verify(usrR, never()).countByRole(any());

	    verifyNoInteractions(passwordEncoder);
	    verifyNoInteractions(cartS);
	}
	
	@Test
	void deleteNonExistingUser() {

	    authenticateAsAdmin();
	    authenticateAsUser(2);

	    when(usrR.findById(99))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.deleteUser(99)
	    );

	    assertEquals("usrn-ntfnd", exception.getMessage());

	    verify(usrR).findById(99);
	    verify(usrR, never()).delete(any(User.class));
	    verify(usrR, never()).countByRole(any());
	}
	
	@Test
	void deleteUserAsCustomer() {

	    authenticateAsCustomer();

	    AccessDeniedException exception = assertThrows(
	            AccessDeniedException.class,
	            () -> usrS.deleteUser(1)
	    );

	    assertEquals(
	            "Administrator privileges required",
	            exception.getMessage()
	    );

	    verify(authenticatedUserService).isAdmin();

	    // Unauthorized requests must not access the repository
	    verifyNoInteractions(usrR);
	    verifyNoInteractions(passwordEncoder);
	    verifyNoInteractions(cartS);
	}
	
	@Test
	void deleteOwnUserAsAdmin() {

	    authenticateAsAdmin();
	    authenticateAsUser(1);

	    user.setRole(UserRole.ADMIN);

	    AccessDeniedException exception = assertThrows(
	            AccessDeniedException.class,
	            () -> usrS.deleteUser(1)
	    );

	    assertEquals(
	            "Administrators cannot delete their own account through this operation",
	            exception.getMessage()
	    );

	    verify(authenticatedUserService).isAdmin();
	    verify(authenticatedUserService).getCurrentUserId();

	    verifyNoInteractions(usrR);
	}
	
	@Test
	void deleteAnotherAdminSuccessfully() throws Exception {

	    authenticateAsAdmin();
	    authenticateAsUser(2);

	    user.setRole(UserRole.ADMIN);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate two existing administrators
	    when(usrR.countByRole(UserRole.ADMIN))
	            .thenReturn(2L);

	    usrS.deleteUser(1);

	    verify(usrR).findById(1);
	    verify(usrR).countByRole(UserRole.ADMIN);
	    verify(usrR).delete(user);

	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void deleteLastAdmin() {

	    authenticateAsAdmin();
	    authenticateAsUser(2);

	    user.setRole(UserRole.ADMIN);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(usrR.countByRole(UserRole.ADMIN))
	            .thenReturn(1L);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.deleteUser(1)
	    );

	    assertEquals("last-admin", exception.getMessage());

	    verify(usrR).countByRole(UserRole.ADMIN);
	    verify(usrR, never()).delete(any(User.class));
	}
	
	// ==============================
	// DELETE OWN ACCOUNT
	// ==============================
	
	@Test
	void deleteAccountSuccessfully() throws Exception {

	    authenticateAsUser(1);

	    DeleteAccountReq deleteReq = new DeleteAccountReq();
	    deleteReq.setPassword("testPassword");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate a valid current password
	    when(passwordEncoder.matches(
	            "testPassword",
	            "encodedPassword"
	    )).thenReturn(true);

	    usrS.deleteAccount(deleteReq);

	    verify(authenticatedUserService).getCurrentUserId();
	    verify(usrR).findById(1);

	    verify(passwordEncoder).matches(
	            "testPassword", "encodedPassword");

	    verify(usrR).delete(user);

	    // Customers are not subject to the administrator count check
	    verify(usrR, never()).countByRole(any());

	    verifyNoInteractions(cartS);
	}
	
	@Test
	void deleteAccountWithInvalidPassword() {

	    authenticateAsUser(1);

	    DeleteAccountReq deleteReq = new DeleteAccountReq();
	    deleteReq.setPassword("wrongPassword");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(passwordEncoder.matches(
	            "wrongPassword",
	            "encodedPassword"
	    )).thenReturn(false);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.deleteAccount(deleteReq)
	    );

	    assertEquals(
	            "current-pwd-invalid",
	            exception.getMessage()
	    );

	    verify(passwordEncoder).matches(
	            "wrongPassword", "encodedPassword");

	    // The account must not be deleted
	    verify(usrR, never()).delete(any(User.class));

	    // The administrator check must not be reached
	    verify(usrR, never()).countByRole(any());
	}
	
	@Test
	void deleteNonExistingAccount() {

	    authenticateAsUser(99);

	    DeleteAccountReq deleteReq = new DeleteAccountReq();
	    deleteReq.setPassword("testPassword");

	    when(usrR.findById(99))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.deleteAccount(deleteReq)
	    );

	    assertEquals("usrn-ntfnd", exception.getMessage());

	    verify(usrR).findById(99);
	    verify(usrR, never()).delete(any(User.class));

	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void deleteAccountAsAdmin() throws Exception {

	    authenticateAsUser(1);

	    user.setRole(UserRole.ADMIN);

	    DeleteAccountReq deleteReq = new DeleteAccountReq();
	    deleteReq.setPassword("testPassword");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(passwordEncoder.matches(
	            "testPassword",
	            "encodedPassword"
	    )).thenReturn(true);

	    // Another administrator will remain in the system
	    when(usrR.countByRole(UserRole.ADMIN))
	            .thenReturn(2L);

	    usrS.deleteAccount(deleteReq);

	    verify(usrR).findById(1);

	    verify(passwordEncoder).matches(
	            "testPassword", "encodedPassword");

	    verify(usrR).countByRole(UserRole.ADMIN);
	    verify(usrR).delete(user);
	}
	
	@Test
	void deleteAccountAsLastAdmin() {

	    authenticateAsUser(1);

	    user.setRole(UserRole.ADMIN);

	    DeleteAccountReq deleteReq = new DeleteAccountReq();
	    deleteReq.setPassword("testPassword");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(passwordEncoder.matches(
	            "testPassword",
	            "encodedPassword"
	    )).thenReturn(true);

	    // Simulate the last administrator in the system
	    when(usrR.countByRole(UserRole.ADMIN))
	            .thenReturn(1L);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.deleteAccount(deleteReq)
	    );

	    assertEquals("last-admin", exception.getMessage());

	    verify(passwordEncoder).matches(
	            "testPassword", "encodedPassword");

	    verify(usrR).countByRole(UserRole.ADMIN);

	    // The last administrator must not be deleted
	    verify(usrR, never()).delete(any(User.class));
	}
	
	@Test
	void deleteAccountWithoutAuthentication() {

	    DeleteAccountReq deleteReq = new DeleteAccountReq();
	    deleteReq.setPassword("testPassword");

	    when(authenticatedUserService.getCurrentUserId())
	            .thenThrow(
	                new AuthenticationCredentialsNotFoundException(
	                    "Authentication required"
	                )
	            );

	    assertThrows(
	            AuthenticationCredentialsNotFoundException.class,
	            () -> usrS.deleteAccount(deleteReq)
	    );

	    // No account data must be accessed
	    verifyNoInteractions(usrR);
	    verifyNoInteractions(passwordEncoder);
	    verifyNoInteractions(cartS);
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

	    // Simulate JWT generation
	    when(jwtService.generateAccessToken(user))
	            .thenReturn("mock-jwt-token");

	    when(jwtService.getAccessTokenExpirationInSeconds())
	            .thenReturn(900L);

	    // Execute the login
	    LoginDTO result = usrS.login(loginReq);

	    // Verify user information
	    assertNotNull(result);
	    assertEquals(1, result.getIdUser());
	    assertEquals("testUser", result.getUsername());
	    assertEquals("CUSTOMER", result.getRole());
	    assertEquals("login successful", result.getMsg());

	    // Verify JWT information
	    assertEquals("mock-jwt-token", result.getAccessToken());
	    assertEquals("Bearer", result.getTokenType());
	    assertEquals(900L, result.getExpiresIn());

	    // Verify dependency interactions
	    verify(usrR).findByUsername("testUser");

	    verify(passwordEncoder).matches(
	            "testPassword",
	            "encodedPassword"
	    );

	    verify(jwtService).generateAccessToken(user);
	    verify(jwtService).getAccessTokenExpirationInSeconds();

	    // Login does not require an existing authentication
	    verifyNoInteractions(authenticatedUserService);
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

	    // Simulate JWT generation
	    when(jwtService.generateAccessToken(user))
	            .thenReturn("mock-admin-jwt-token");

	    when(jwtService.getAccessTokenExpirationInSeconds())
	            .thenReturn(900L);

	    LoginDTO result = usrS.login(loginReq);

	    // Verify administrator information
	    assertNotNull(result);
	    assertEquals(1, result.getIdUser());
	    assertEquals("testUser", result.getUsername());
	    assertEquals("ADMIN", result.getRole());
	    assertEquals("login successful", result.getMsg());

	    // Verify JWT information
	    assertEquals("mock-admin-jwt-token", result.getAccessToken());
	    assertEquals("Bearer", result.getTokenType());
	    assertEquals(900L, result.getExpiresIn());

	    // Verify JWT generation
	    verify(jwtService).generateAccessToken(user);
	    verify(jwtService).getAccessTokenExpirationInSeconds();

	    verifyNoInteractions(authenticatedUserService);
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

	    // No JWT must be generated
	    verifyNoInteractions(jwtService);

	    verifyNoInteractions(authenticatedUserService);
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

	    // No JWT must be generated
	    verifyNoInteractions(jwtService);

	    verifyNoInteractions(authenticatedUserService);
	}
	
	// ==============================
	// UPDATE PROFILE
	// ==============================

	@Test
	void updateProfileForNonExistingUser() {

	    authenticateAsUser(99);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setUsername("updatedUser");

	    // Simulate a user that does not exist
	    when(usrR.findById(99))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.updateProfile(updateReq)
	    );

	    assertEquals("usrn-ntfnd", exception.getMessage());

	    verify(authenticatedUserService).getCurrentUserId();
	    verify(usrR).findById(99);
	    verify(usrR, never()).save(any(User.class));
	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void updateUsernameSuccessfully() throws Exception {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setUsername("updatedUser");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(usrR.existsByUsername("updatedUser"))
	            .thenReturn(false);

	    usrS.updateProfile(updateReq);

	    // Verify the updated username
	    assertEquals("updatedUser", user.getUsername());

	    // Verify that the other fields remain unchanged
	    assertEquals("testuser@example.com", user.getEmail());
	    assertEquals("encodedPassword", user.getPassword());
	    assertEquals("3331234567", user.getPhoneNumber());
	    assertEquals(UserRole.CUSTOMER, user.getRole());
	    assertEquals(1, user.getIdUser());

	    verify(authenticatedUserService).getCurrentUserId();
	    verify(usrR).findById(1);
	    verify(usrR).existsByUsername("updatedUser");
	    verify(usrR).save(user);

	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void updateUsernameWithDuplicateValue() {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setUsername("existingUser");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(usrR.existsByUsername("existingUser"))
	            .thenReturn(true);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.updateProfile(updateReq)
	    );

	    assertEquals("usrn-exists", exception.getMessage());

	    // Verify that the original username was preserved
	    assertEquals("testUser", user.getUsername());

	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void updateEmailSuccessfully() throws Exception {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setEmail("updated@example.com");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(usrR.existsByEmail("updated@example.com"))
	            .thenReturn(false);

	    usrS.updateProfile(updateReq);

	    // Verify that only the email was updated
	    assertEquals("updated@example.com", user.getEmail());
	    assertEquals("testUser", user.getUsername());
	    assertEquals("encodedPassword", user.getPassword());
	    assertEquals("3331234567", user.getPhoneNumber());
	    assertEquals(UserRole.CUSTOMER, user.getRole());

	    verify(usrR).save(user);
	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void updateEmailWithDuplicateValue() {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setEmail("existing@example.com");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(usrR.existsByEmail("existing@example.com"))
	            .thenReturn(true);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.updateProfile(updateReq)
	    );

	    assertEquals("email-exists", exception.getMessage());

	    // Verify that the original email was preserved
	    assertEquals("testuser@example.com", user.getEmail());

	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void updatePhoneNumberSuccessfully() throws Exception {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setPhoneNumber("3339999999");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(usrR.existsByPhoneNumber("3339999999"))
	            .thenReturn(false);

	    usrS.updateProfile(updateReq);

	    assertEquals("3339999999", user.getPhoneNumber());

	    // Verify that the other fields remain unchanged
	    assertEquals("testUser", user.getUsername());
	    assertEquals("testuser@example.com", user.getEmail());
	    assertEquals("encodedPassword", user.getPassword());
	    assertEquals(UserRole.CUSTOMER, user.getRole());

	    verify(usrR).save(user);
	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void updatePhoneNumberWithDuplicateValue() {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setPhoneNumber("3339999999");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(usrR.existsByPhoneNumber("3339999999"))
	            .thenReturn(true);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.updateProfile(updateReq)
	    );

	    assertEquals("phone-exists", exception.getMessage());

	    // Verify that the original phone number was preserved
	    assertEquals("3331234567", user.getPhoneNumber());

	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void updateWithoutChangingAnyField() throws Exception {

	    authenticateAsUser(1);

	    // Create an empty profile update request
	    UpdateProfileReq updateReq = new UpdateProfileReq();

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.updateProfile(updateReq);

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
	void updateAllProfileFieldsSuccessfully() throws Exception {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();

	    updateReq.setUsername("updatedUser");
	    updateReq.setEmail("updated@example.com");
	    updateReq.setPhoneNumber("3339999999");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(usrR.existsByUsername("updatedUser"))
	            .thenReturn(false);

	    when(usrR.existsByEmail("updated@example.com"))
	            .thenReturn(false);

	    when(usrR.existsByPhoneNumber("3339999999"))
	            .thenReturn(false);

	    usrS.updateProfile(updateReq);

	    // Verify that all profile fields were updated
	    assertEquals("updatedUser", user.getUsername());
	    assertEquals("updated@example.com", user.getEmail());
	    assertEquals("3339999999", user.getPhoneNumber());

	    // Verify that protected fields remain unchanged
	    assertEquals("encodedPassword", user.getPassword());
	    assertEquals(UserRole.CUSTOMER, user.getRole());
	    assertEquals(1, user.getIdUser());

	    verify(authenticatedUserService).getCurrentUserId();
	    verify(usrR).findById(1);
	    verify(usrR).save(user);

	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void updateWithSameUsername() throws Exception {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setUsername("testUser");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    assertDoesNotThrow(
	            () -> usrS.updateProfile(updateReq)
	    );

	    assertEquals("testUser", user.getUsername());

	    // The username already belongs to the authenticated user
	    verify(usrR, never()).existsByUsername(any());

	    verify(usrR).save(user);
	}
	
	@Test
	void updateWithSameEmail() throws Exception {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setEmail("testuser@example.com");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    assertDoesNotThrow(
	            () -> usrS.updateProfile(updateReq)
	    );

	    assertEquals("testuser@example.com", user.getEmail());

	    verify(usrR, never()).existsByEmail(any());
	    verify(usrR).save(user);
	}
	
	@Test
	void updateWithSamePhoneNumber() throws Exception {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setPhoneNumber("3331234567");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    assertDoesNotThrow(
	            () -> usrS.updateProfile(updateReq)
	    );

	    assertEquals("3331234567", user.getPhoneNumber());

	    verify(usrR, never()).existsByPhoneNumber(any());
	    verify(usrR).save(user);
	}
	
	@Test
	void updateProfileTrimsInputValues() throws Exception {

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();

	    updateReq.setUsername("  updatedUser  ");
	    updateReq.setEmail("  updated@example.com  ");
	    updateReq.setPhoneNumber("  3339999999  ");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(usrR.existsByUsername("updatedUser"))
	            .thenReturn(false);

	    when(usrR.existsByEmail("updated@example.com"))
	            .thenReturn(false);

	    when(usrR.existsByPhoneNumber("3339999999"))
	            .thenReturn(false);

	    usrS.updateProfile(updateReq);

	    // Verify that whitespace was removed
	    assertEquals("updatedUser", user.getUsername());
	    assertEquals("updated@example.com", user.getEmail());
	    assertEquals("3339999999", user.getPhoneNumber());

	    // Duplicate checks must use normalized values
	    verify(usrR).existsByUsername("updatedUser");
	    verify(usrR).existsByEmail("updated@example.com");
	    verify(usrR).existsByPhoneNumber("3339999999");

	    verify(usrR).save(user);
	}
	
	@Test
	void updateProfileAsAdmin() throws Exception {

	    user.setRole(UserRole.ADMIN);

	    authenticateAsUser(1);

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setUsername("updatedAdmin");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(usrR.existsByUsername("updatedAdmin"))
	            .thenReturn(false);

	    usrS.updateProfile(updateReq);

	    assertEquals("updatedAdmin", user.getUsername());
	    assertEquals(UserRole.ADMIN, user.getRole());
	    assertEquals("encodedPassword", user.getPassword());

	    verify(usrR).save(user);
	}
	
	@Test
	void updateProfileWithoutAuthentication() {

	    UpdateProfileReq updateReq = new UpdateProfileReq();
	    updateReq.setUsername("updatedUser");

	    // Simulate a missing authentication
	    when(authenticatedUserService.getCurrentUserId())
	            .thenThrow(
	                new AuthenticationCredentialsNotFoundException(
	                    "Authentication required"
	                )
	            );

	    assertThrows(
	            AuthenticationCredentialsNotFoundException.class,
	            () -> usrS.updateProfile(updateReq)
	    );

	    // No user data must be accessed or modified
	    verifyNoInteractions(usrR);
	    verifyNoInteractions(passwordEncoder);
	}
	
	// ==============================
	// UPDATE ROLE
	// ==============================
	
	@Test
	void updateRoleToAdmin() throws Exception {

	    // Authenticate as another administrator
	    authenticateAsAdmin();
	    authenticateAsUser(2);

	    UpdateRoleReq updateReq = new UpdateRoleReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole(UserRole.ADMIN);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.updateRole(updateReq);

	    // Verify the new role
	    assertEquals(UserRole.ADMIN, user.getRole());

	    // Verify that the other fields remain unchanged
	    assertEquals(1, user.getIdUser());
	    assertEquals("testUser", user.getUsername());
	    assertEquals("testuser@example.com", user.getEmail());
	    assertEquals("encodedPassword", user.getPassword());
	    assertEquals("3331234567", user.getPhoneNumber());

	    verify(authenticatedUserService).isAdmin();
	    verify(authenticatedUserService).getCurrentUserId();
	    verify(usrR).findById(1);
	    verify(usrR).save(user);

	    // Promoting a user does not require counting administrators
	    verify(usrR, never()).countByRole(any());

	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void updateRoleToCustomer() throws Exception {

	    authenticateAsAdmin();
	    authenticateAsUser(2);

	    // Set the target user's initial role
	    user.setRole(UserRole.ADMIN);

	    UpdateRoleReq updateReq = new UpdateRoleReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole(UserRole.CUSTOMER);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate two existing administrators
	    when(usrR.countByRole(UserRole.ADMIN))
	            .thenReturn(2L);

	    usrS.updateRole(updateReq);

	    assertEquals(UserRole.CUSTOMER, user.getRole());

	    verify(usrR).countByRole(UserRole.ADMIN);
	    verify(usrR).save(user);

	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void updateRoleAsCustomer() {

	    authenticateAsCustomer();

	    UpdateRoleReq updateReq = new UpdateRoleReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole(UserRole.ADMIN);

	    AccessDeniedException exception = assertThrows(
	            AccessDeniedException.class,
	            () -> usrS.updateRole(updateReq)
	    );

	    assertEquals(
	            "Administrator privileges required",
	            exception.getMessage()
	    );

	    // Verify that the original role was preserved
	    assertEquals(UserRole.CUSTOMER, user.getRole());

	    verify(authenticatedUserService).isAdmin();

	    // Unauthorized requests must not access the repository
	    verifyNoInteractions(usrR);
	    verifyNoInteractions(passwordEncoder);
	}
	
	@Test
	void updateOwnRoleAsAdmin() {

	    authenticateAsAdmin();
	    authenticateAsUser(1);

	    user.setRole(UserRole.ADMIN);

	    UpdateRoleReq updateReq = new UpdateRoleReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole(UserRole.CUSTOMER);

	    AccessDeniedException exception = assertThrows(
	            AccessDeniedException.class,
	            () -> usrS.updateRole(updateReq)
	    );

	    assertEquals(
	            "Administrators cannot modify their own role",
	            exception.getMessage()
	    );

	    assertEquals(UserRole.ADMIN, user.getRole());

	    verify(authenticatedUserService).isAdmin();
	    verify(authenticatedUserService).getCurrentUserId();

	    verifyNoInteractions(usrR);
	}
	
	@Test
	void updateRoleForNonExistingUser() {

	    authenticateAsAdmin();
	    authenticateAsUser(2);

	    UpdateRoleReq updateReq = new UpdateRoleReq();
	    updateReq.setIdUser(99);
	    updateReq.setRole(UserRole.ADMIN);

	    when(usrR.findById(99))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.updateRole(updateReq)
	    );

	    assertEquals("usrn-ntfnd", exception.getMessage());

	    verify(usrR).findById(99);
	    verify(usrR, never()).save(any(User.class));
	    verify(usrR, never()).countByRole(any());
	}
	
	@Test
	void updateRoleOfLastAdmin() {

	    authenticateAsAdmin();
	    authenticateAsUser(2);

	    user.setRole(UserRole.ADMIN);

	    UpdateRoleReq updateReq = new UpdateRoleReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole(UserRole.CUSTOMER);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate only one remaining administrator
	    when(usrR.countByRole(UserRole.ADMIN))
	            .thenReturn(1L);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.updateRole(updateReq)
	    );

	    assertEquals("last-admin", exception.getMessage());

	    // Verify that the administrator role was preserved
	    assertEquals(UserRole.ADMIN, user.getRole());

	    verify(usrR).countByRole(UserRole.ADMIN);
	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void updateRoleWithSameCustomerRole() throws Exception {

	    authenticateAsAdmin();
	    authenticateAsUser(2);

	    UpdateRoleReq updateReq = new UpdateRoleReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole(UserRole.CUSTOMER);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.updateRole(updateReq);

	    assertEquals(UserRole.CUSTOMER, user.getRole());

	    verify(usrR).save(user);
	    verify(usrR, never()).countByRole(any());
	}
	
	@Test
	void updateRoleWithSameAdminRole() throws Exception {

	    authenticateAsAdmin();
	    authenticateAsUser(2);

	    user.setRole(UserRole.ADMIN);

	    UpdateRoleReq updateReq = new UpdateRoleReq();
	    updateReq.setIdUser(1);
	    updateReq.setRole(UserRole.ADMIN);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    usrS.updateRole(updateReq);

	    assertEquals(UserRole.ADMIN, user.getRole());

	    verify(usrR).save(user);
	    verify(usrR, never()).countByRole(any());
	}
	
	// ==============================
	// CHANGE PASSWORD
	// ==============================
	
	@Test
	void changePasswordSuccessfully() throws Exception {

	    authenticateAsUser(1);

	    ChangePasswordReq passwordReq = new ChangePasswordReq();
	    passwordReq.setCurrentPassword("testPassword");
	    passwordReq.setNewPassword("newPassword");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate a valid current password
	    when(passwordEncoder.matches(
	            "testPassword",
	            "encodedPassword"
	    )).thenReturn(true);

	    // Verify that the new password is different
	    when(passwordEncoder.matches(
	            "newPassword",
	            "encodedPassword"
	    )).thenReturn(false);

	    // Simulate encoding the new password
	    when(passwordEncoder.encode("newPassword"))
	            .thenReturn("newEncodedPassword");

	    usrS.changePassword(passwordReq);

	    // Verify that the new encoded password was assigned
	    assertEquals("newEncodedPassword", user.getPassword());
	    assertNotEquals("newPassword", user.getPassword());

	    // Verify that the other fields remain unchanged
	    assertEquals(1, user.getIdUser());
	    assertEquals("testUser", user.getUsername());
	    assertEquals("testuser@example.com", user.getEmail());
	    assertEquals("3331234567", user.getPhoneNumber());
	    assertEquals(UserRole.CUSTOMER, user.getRole());

	    verify(authenticatedUserService).getCurrentUserId();
	    verify(usrR).findById(1);

	    verify(passwordEncoder).matches(
	            "testPassword", "encodedPassword");

	    verify(passwordEncoder).matches(
	            "newPassword", "encodedPassword");

	    verify(passwordEncoder).encode("newPassword");

	    verify(usrR).save(user);
	}
	
	@Test
	void changePasswordWithInvalidCurrentPassword() {

	    authenticateAsUser(1);

	    ChangePasswordReq passwordReq = new ChangePasswordReq();
	    passwordReq.setCurrentPassword("wrongPassword");
	    passwordReq.setNewPassword("newPassword");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    // Simulate an incorrect current password
	    when(passwordEncoder.matches(
	            "wrongPassword",
	            "encodedPassword"
	    )).thenReturn(false);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.changePassword(passwordReq)
	    );

	    assertEquals("current-pwd-invalid", exception.getMessage());

	    // Verify that the original password was preserved
	    assertEquals("encodedPassword", user.getPassword());

	    verify(passwordEncoder).matches(
	            "wrongPassword", "encodedPassword");

	    // The new password must not be checked or encoded
	    verify(passwordEncoder, never()).matches(
	            "newPassword", "encodedPassword");

	    verify(passwordEncoder, never()).encode(any());

	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void changePasswordWithSamePassword() {

	    authenticateAsUser(1);

	    ChangePasswordReq passwordReq = new ChangePasswordReq();
	    passwordReq.setCurrentPassword("testPassword");
	    passwordReq.setNewPassword("testPassword");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(passwordEncoder.matches(
	            "testPassword",
	            "encodedPassword"
	    )).thenReturn(true);

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.changePassword(passwordReq)
	    );

	    assertEquals("new-pwd-same", exception.getMessage());

	    // Verify that the original password was preserved
	    assertEquals("encodedPassword", user.getPassword());

	    // Both password checks use the same arguments
	    verify(passwordEncoder, times(2)).matches(
	            "testPassword", "encodedPassword");

	    verify(passwordEncoder, never()).encode(any());

	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void changePasswordForNonExistingUser() {

	    authenticateAsUser(99);

	    ChangePasswordReq passwordReq = new ChangePasswordReq();
	    passwordReq.setCurrentPassword("testPassword");
	    passwordReq.setNewPassword("newPassword");

	    when(usrR.findById(99))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.changePassword(passwordReq)
	    );

	    assertEquals("usrn-ntfnd", exception.getMessage());

	    verify(authenticatedUserService).getCurrentUserId();
	    verify(usrR).findById(99);

	    verifyNoInteractions(passwordEncoder);

	    verify(usrR, never()).save(any(User.class));
	}
	
	@Test
	void changePasswordAsAdmin() throws Exception {

	    user.setRole(UserRole.ADMIN);

	    authenticateAsUser(1);

	    ChangePasswordReq passwordReq = new ChangePasswordReq();
	    passwordReq.setCurrentPassword("testPassword");
	    passwordReq.setNewPassword("newAdminPassword");

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    when(passwordEncoder.matches(
	            "testPassword",
	            "encodedPassword"
	    )).thenReturn(true);

	    when(passwordEncoder.matches(
	            "newAdminPassword",
	            "encodedPassword"
	    )).thenReturn(false);

	    when(passwordEncoder.encode("newAdminPassword"))
	            .thenReturn("newEncodedAdminPassword");

	    usrS.changePassword(passwordReq);

	    assertEquals(
	            "newEncodedAdminPassword",
	            user.getPassword()
	    );

	    // Verify that administrator privileges were preserved
	    assertEquals(UserRole.ADMIN, user.getRole());

	    assertEquals(1, user.getIdUser());
	    assertEquals("testUser", user.getUsername());
	    assertEquals("testuser@example.com", user.getEmail());
	    assertEquals("3331234567", user.getPhoneNumber());

	    verify(passwordEncoder).encode("newAdminPassword");
	    verify(usrR).save(user);
	}
	
	@Test
	void changePasswordWithoutAuthentication() {

	    ChangePasswordReq passwordReq = new ChangePasswordReq();
	    passwordReq.setCurrentPassword("testPassword");
	    passwordReq.setNewPassword("newPassword");

	    when(authenticatedUserService.getCurrentUserId())
	            .thenThrow(
	                new AuthenticationCredentialsNotFoundException(
	                    "Authentication required"
	                )
	            );

	    assertThrows(
	            AuthenticationCredentialsNotFoundException.class,
	            () -> usrS.changePassword(passwordReq)
	    );

	    // No user data must be accessed
	    verifyNoInteractions(usrR);

	    // No password operation must be performed
	    verifyNoInteractions(passwordEncoder);
	}
	
	// ==============================
	// GET CURRENT USER
	// ==============================
	
	@Test
	void getCurrentUserAsCustomer() throws Exception {

	    authenticateAsUser(1);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    UserDTO result = usrS.getCurrentUser();

	    // Verify the returned user information
	    assertNotNull(result);
	    assertEquals(1, result.getIdUser());
	    assertEquals("testUser", result.getUsername());
	    assertEquals("testuser@example.com", result.getEmail());
	    assertEquals("3331234567", result.getPhoneNumber());
	    assertEquals("CUSTOMER", result.getRole());

	    // Verify that the authenticated user ID was used
	    verify(authenticatedUserService).getCurrentUserId();
	    verify(usrR).findById(1);

	    // No administrator privileges are required
	    verify(authenticatedUserService, never()).isAdmin();

	    verifyNoInteractions(passwordEncoder);
	    verifyNoInteractions(jwtService);
	    verifyNoInteractions(cartS);
	}
	
	@Test
	void getCurrentUserAsAdmin() throws Exception {

	    user.setRole(UserRole.ADMIN);

	    authenticateAsUser(1);

	    when(usrR.findById(1))
	            .thenReturn(Optional.of(user));

	    UserDTO result = usrS.getCurrentUser();

	    // Verify the returned administrator information
	    assertNotNull(result);
	    assertEquals(1, result.getIdUser());
	    assertEquals("testUser", result.getUsername());
	    assertEquals("testuser@example.com", result.getEmail());
	    assertEquals("3331234567", result.getPhoneNumber());
	    assertEquals("ADMIN", result.getRole());

	    verify(authenticatedUserService).getCurrentUserId();
	    verify(usrR).findById(1);

	    verify(authenticatedUserService, never()).isAdmin();

	    verifyNoInteractions(passwordEncoder);
	    verifyNoInteractions(jwtService);
	    verifyNoInteractions(cartS);
	}
	
	@Test
	void getCurrentNonExistingUser() {

	    authenticateAsUser(99);

	    when(usrR.findById(99))
	            .thenReturn(Optional.empty());

	    GomitoloException exception = assertThrows(
	            GomitoloException.class,
	            () -> usrS.getCurrentUser()
	    );

	    assertEquals("usrn-ntfnd", exception.getMessage());

	    verify(authenticatedUserService).getCurrentUserId();
	    verify(usrR).findById(99);

	    verifyNoInteractions(passwordEncoder);
	    verifyNoInteractions(jwtService);
	    verifyNoInteractions(cartS);
	}
	
	@Test
	void getCurrentUserWithoutAuthentication() {

	    when(authenticatedUserService.getCurrentUserId())
	            .thenThrow(
	                new AuthenticationCredentialsNotFoundException(
	                    "Authentication required"
	                )
	            );

	    AuthenticationCredentialsNotFoundException exception =
	            assertThrows(
	                AuthenticationCredentialsNotFoundException.class,
	                () -> usrS.getCurrentUser()
	            );

	    assertEquals(
	            "Authentication required",
	            exception.getMessage()
	    );

	    verify(authenticatedUserService).getCurrentUserId();

	    // No user data must be accessed
	    verifyNoInteractions(usrR);
	    verifyNoInteractions(passwordEncoder);
	    verifyNoInteractions(jwtService);
	    verifyNoInteractions(cartS);
	}
		
}