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

import com.gomitolo.be.dto.input.LoginReq;
import com.gomitolo.be.dto.input.UserReq;
import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.models.User;
import com.gomitolo.be.repositories.ICartRepository;
import com.gomitolo.be.repositories.IUserRepository;
import com.gomitolo.be.utils.TestHelper;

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
    private LoginReq createLoginRequest(
            String username, String password) {

        LoginReq req = new LoginReq();

        req.setUsername(username);
        req.setPassword(password);

        return req;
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

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.msg")
                        .value("create successful"));

        // Retrieve the persisted user and store its generated ID
        User user = usrR.findByUsername("user1")
                .orElseThrow();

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

        User user = usrR.findById(userId)
                .orElseThrow();

        assertNotEquals("user1", user.getPassword());

        assertTrue(passwordEncoder.matches(
                "user1", user.getPassword()));
    }

    // 3. Verify that a cart is automatically created
    @Test
    @Order(3)
    void cartIsCreated() {

        var cart = cartR.findByUser_IdUser(userId)
                .orElseThrow();

        cartId = cart.getId();

        assertNotNull(cartId);
        assertEquals(userId, cart.getUser().getIdUser());
    }

    // 4. Verify that the default user role is CUSTOMER
    @Test
    @Order(4)
    void defaultRoleIsCustomer() {

        User user = usrR.findById(userId)
                .orElseThrow();

        assertEquals(UserRole.CUSTOMER, user.getRole());
    }

    // 5. Reject a duplicate username
    @Test
    @Order(5)
    void usernameExists() throws Exception {

        UserReq req = createValidRequest();

        req.setUsername("user1");

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("usrn-exists"));
    }

    // 6. Reject a duplicate email
    @Test
    @Order(6)
    void userEmailExists() throws Exception {

        UserReq req = createValidRequest();

        req.setEmail("user1@gmail.com");

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("email-exists"));
    }

    // 7. Reject a duplicate phone number
    @Test
    @Order(7)
    void userPhoneExists() throws Exception {

        UserReq req = createValidRequest();

        req.setPhoneNumber("1111111111");

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("phone-exists"));
    }

    // 8. Reject a missing username
    @Test
    @Order(8)
    void createUserWithoutUsername() throws Exception {

        UserReq req = createValidRequest();

        req.setUsername(null);

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("usrn-ntfnd"));
    }

    // 9. Reject a blank username
    @Test
    @Order(9)
    void createUserWithBlankUsername() throws Exception {

        UserReq req = createValidRequest();

        req.setUsername("   ");

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("usrn-ntfnd"));
    }

    // 10. Reject a missing password
    @Test
    @Order(10)
    void createUserWithoutPassword() throws Exception {

        UserReq req = createValidRequest();

        req.setPassword(null);

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("pwd-ntfnd"));
    }

    // 11. Reject a blank password
    @Test
    @Order(11)
    void createUserWithBlankPassword() throws Exception {

        UserReq req = createValidRequest();

        req.setPassword("   ");

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("pwd-ntfnd"));
    }

    // 12. Reject a missing email
    @Test
    @Order(12)
    void createUserWithoutEmail() throws Exception {

        UserReq req = createValidRequest();

        req.setEmail(null);

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("email-ntfnd"));
    }

    // 13. Reject an invalid email format
    @Test
    @Order(13)
    void createUserWithInvalidEmail() throws Exception {

        UserReq req = createValidRequest();

        req.setEmail("invalidEmail");

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("email-invalid"));
    }

    // 14. Verify that the phone number is optional
    @Test
    @Order(14)
    void createUserWithoutPhoneNumber() throws Exception {

        UserReq req = createValidRequest();

        req.setPhoneNumber(null);

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.msg")
                        .value("create successful"));

        User user = usrR.findByUsername("newUser")
                .orElseThrow();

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

        helper.post(BASE_URL + "/create", req)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.msg")
                        .value("create successful"));

        User user = usrR.findByUsername("newUser")
                .orElseThrow();

        // Registration must always assign the CUSTOMER role
        assertEquals(UserRole.CUSTOMER, user.getRole());

        // Remove the temporary user
        usrR.deleteById(user.getIdUser());
    }

    // =========================================================
    // UPDATE USER TESTS
    // =========================================================

    // 16. Reject an update request without a user ID
    @Test
    @Order(16)
    void updateUserWithoutId() throws Exception {

        UserReq req = new UserReq();

        req.setUsername("user2");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("usr-no-id"));
    }

    // 17. Reject an update for a nonexistent user
    @Test
    @Order(17)
    void updateUserNotExists() throws Exception {

        UserReq req = new UserReq();

        req.setIdUser(-1);
        req.setUsername("user2");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("usrn-ntfnd"));
    }

    // 18. Reject an invalid email during an update
    @Test
    @Order(18)
    void updateUserWithInvalidEmail() throws Exception {

        UserReq req = createUpdateRequest();

        req.setEmail("invalidEmail");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("email-invalid"));
    }

    // 19. Reject a username that already exists
    @Test
    @Order(19)
    void updateUsernameExists() throws Exception {

        UserReq req = createUpdateRequest();

        req.setUsername("user1");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("usrn-exists"));
    }

    // 20. Verify that the username can be updated
    @Test
    @Order(20)
    void updateUsername() throws Exception {

        UserReq req = createUpdateRequest();

        req.setUsername("user2");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg")
                        .value("update successful"));

        User user = usrR.findById(userId)
                .orElseThrow();

        assertEquals("user2", user.getUsername());
    }

    // 21. Reject an email that already exists
    @Test
    @Order(21)
    void updateEmailExists() throws Exception {

        UserReq req = createUpdateRequest();

        req.setEmail("user1@gmail.com");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("email-exists"));
    }

    // 22. Verify that the email can be updated
    @Test
    @Order(22)
    void updateEmail() throws Exception {

        UserReq req = createUpdateRequest();

        req.setEmail("user2@gmail.com");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg")
                        .value("update successful"));

        User user = usrR.findById(userId)
                .orElseThrow();

        assertEquals("user2@gmail.com", user.getEmail());
    }

    // 23. Reject a phone number that already exists
    @Test
    @Order(23)
    void updatePhoneExists() throws Exception {

        UserReq req = createUpdateRequest();

        req.setPhoneNumber("1111111111");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("phone-exists"));
    }

    // 24. Verify that the phone number can be updated
    @Test
    @Order(24)
    void updatePhone() throws Exception {

        UserReq req = createUpdateRequest();

        req.setPhoneNumber("22222222222");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg")
                        .value("update successful"));

        User user = usrR.findById(userId)
                .orElseThrow();

        assertEquals("22222222222", user.getPhoneNumber());
    }

    // 25. Verify that an updated password is encrypted
    @Test
    @Order(25)
    void updatePassword() throws Exception {

        UserReq req = createUpdateRequest();

        req.setPassword("updatedPassword");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg")
                        .value("update successful"));

        User user = usrR.findById(userId)
                .orElseThrow();

        assertNotEquals(
                "updatedPassword", user.getPassword());

        assertTrue(passwordEncoder.matches(
                "updatedPassword", user.getPassword()));
    }

    // 26. Verify that an empty password does not overwrite the old one
    @Test
    @Order(26)
    void updateWithEmptyPassword() throws Exception {

        User userBefore = usrR.findById(userId)
                .orElseThrow();

        String oldPassword = userBefore.getPassword();

        UserReq req = createUpdateRequest();

        req.setPassword("");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg")
                        .value("update successful"));

        User userAfter = usrR.findById(userId)
                .orElseThrow();

        assertEquals(oldPassword, userAfter.getPassword());
    }

    // 27. Verify that a blank password does not overwrite the old one
    @Test
    @Order(27)
    void updateWithBlankPassword() throws Exception {

        User userBefore = usrR.findById(userId)
                .orElseThrow();

        String oldPassword = userBefore.getPassword();

        UserReq req = createUpdateRequest();

        req.setPassword("   ");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg")
                        .value("update successful"));

        User userAfter = usrR.findById(userId)
                .orElseThrow();

        assertEquals(oldPassword, userAfter.getPassword());
    }

    // 28. Reject an invalid user role
    @Test
    @Order(28)
    void updateRoleInvalid() throws Exception {

        UserReq req = createUpdateRequest();

        req.setRole("INVALID_ROLE");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("role-ntfnd"));
    }

    // 29. Verify that the user role can be changed to ADMIN
    @Test
    @Order(29)
    void updateRole() throws Exception {

        UserReq req = createUpdateRequest();

        req.setRole("ADMIN");

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg")
                        .value("update successful"));

        User user = usrR.findById(userId)
                .orElseThrow();

        assertEquals(UserRole.ADMIN, user.getRole());
    }

    // 30. Verify that an empty update preserves existing information
    @Test
    @Order(30)
    void updateWithoutChangingFields() throws Exception {

        UserReq req = createUpdateRequest();

        helper.patch(BASE_URL + "/update", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg")
                        .value("update successful"));

        User user = usrR.findById(userId)
                .orElseThrow();

        assertEquals("user2", user.getUsername());
        assertEquals("user2@gmail.com", user.getEmail());
        assertEquals("22222222222", user.getPhoneNumber());
        assertEquals(UserRole.ADMIN, user.getRole());

        assertTrue(passwordEncoder.matches(
                "updatedPassword", user.getPassword()));
    }

    // =========================================================
    // LIST AND SEARCH USER TESTS
    // =========================================================

    // 31. Verify that the user list is returned without passwords
    @Test
    @Order(31)
    void listUsers() throws Exception {

        helper.get(BASE_URL + "/list")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath(
                        "$[?(@.username == 'user2')]")
                        .isNotEmpty())
                .andExpect(jsonPath("$[*].password")
                        .doesNotExist());
    }

    // 32. Retrieve a user by its exact username
    @Test
    @Order(32)
    void getByUsername() throws Exception {

        helper.get(
                BASE_URL + "/getByUsername/{username}",
                "user2")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUser")
                        .value(userId))
                .andExpect(jsonPath("$.username")
                        .value("user2"))
                .andExpect(jsonPath("$.email")
                        .value("user2@gmail.com"))
                .andExpect(jsonPath("$.phoneNumber")
                        .value("22222222222"))
                .andExpect(jsonPath("$.role")
                        .value("ADMIN"))
                .andExpect(jsonPath("$.password")
                        .doesNotExist());
    }

    // 33. Reject a search for a nonexistent exact username
    @Test
    @Order(33)
    void getByUsernameNotExists() throws Exception {

        helper.get(
                BASE_URL + "/getByUsername/{username}",
                "nonExistingUser")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("usrn-ntfnd"));
    }

    // 34. Verify that a partial username search returns matching users
    @Test
    @Order(34)
    void searchByPartialUsername() throws Exception {

        helper.get(
                BASE_URL + "/searchByUsername/{username}",
                "ser2")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath(
                        "$[?(@.username == 'user2')]")
                        .isNotEmpty())
                .andExpect(jsonPath("$[*].password")
                        .doesNotExist());
    }

    // 35. Verify that username searches are case-insensitive
    @Test
    @Order(35)
    void searchByUsernameIgnoringCase() throws Exception {

        helper.get(
                BASE_URL + "/searchByUsername/{username}",
                "USER2")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath(
                        "$[?(@.username == 'user2')]")
                        .isNotEmpty());
    }

    // 36. Verify that a search without matches returns an empty list
    @Test
    @Order(36)
    void searchByUsernameWithoutResults() throws Exception {

        helper.get(
                BASE_URL + "/searchByUsername/{username}",
                "xyz987")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    // =========================================================
    // LOGIN TESTS
    // =========================================================

    // 37. Reject a login request without a username
    @Test
    @Order(37)
    void loginWithoutUsername() throws Exception {

        LoginReq req = createLoginRequest(
                null, "updatedPassword");

        helper.post(BASE_URL + "/login", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("user-ntfnd"));
    }

    // 38. Reject a login request with a blank username
    @Test
    @Order(38)
    void loginWithBlankUsername() throws Exception {

        LoginReq req = createLoginRequest(
                "   ", "updatedPassword");

        helper.post(BASE_URL + "/login", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("user-ntfnd"));
    }

    // 39. Reject a login request without a password
    @Test
    @Order(39)
    void loginWithoutPassword() throws Exception {

        LoginReq req = createLoginRequest("user2", null);

        helper.post(BASE_URL + "/login", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("user-ntfnd"));
    }

    // 40. Reject a login request with a blank password
    @Test
    @Order(40)
    void loginWithBlankPassword() throws Exception {

        LoginReq req = createLoginRequest("user2", "   ");

        helper.post(BASE_URL + "/login", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("user-ntfnd"));
    }

    // 41. Reject login with a nonexistent username
    @Test
    @Order(41)
    void loginUserInvalid() throws Exception {

        LoginReq req = createLoginRequest(
                "invalidUser", "updatedPassword");

        helper.post(BASE_URL + "/login", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("user-ntfnd"));
    }

    // 42. Reject login with an incorrect password
    @Test
    @Order(42)
    void loginPasswordInvalid() throws Exception {

        LoginReq req = createLoginRequest(
                "user2", "wrongPassword");

        helper.post(BASE_URL + "/login", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("user-ntfnd"));
    }

    // 43. Verify that the old password is no longer valid
    @Test
    @Order(43)
    void loginWithOldPassword() throws Exception {

        LoginReq req = createLoginRequest("user2", "user1");

        helper.post(BASE_URL + "/login", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("user-ntfnd"));
    }

    // 44. Verify successful login with the ADMIN role
    @Test
    @Order(44)
    void loginAsAdmin() throws Exception {

        LoginReq req = createLoginRequest(
                "user2", "updatedPassword");

        helper.post(BASE_URL + "/login", req)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUser")
                        .value(userId))
                .andExpect(jsonPath("$.username")
                        .value("user2"))
                .andExpect(jsonPath("$.role")
                        .value("ADMIN"))
                .andExpect(jsonPath("$.msg")
                        .value("login successful"))
                .andExpect(jsonPath("$.password")
                        .doesNotExist());
    }

    // 45. Change the role to CUSTOMER and verify successful login
    @Test
    @Order(45)
    void loginAsCustomer() throws Exception {

        // Change the existing user's role
        UserReq updateReq = createUpdateRequest();

        updateReq.setRole("CUSTOMER");

        helper.patch(BASE_URL + "/update", updateReq)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg")
                        .value("update successful"));

        // Verify that the new role is returned during login
        LoginReq loginReq = createLoginRequest(
                "user2", "updatedPassword");

        helper.post(BASE_URL + "/login", loginReq)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idUser")
                        .value(userId))
                .andExpect(jsonPath("$.username")
                        .value("user2"))
                .andExpect(jsonPath("$.role")
                        .value("CUSTOMER"))
                .andExpect(jsonPath("$.msg")
                        .value("login successful"))
                .andExpect(jsonPath("$.password")
                        .doesNotExist());
    }

    // =========================================================
    // DELETE USER TESTS
    // =========================================================

    // 46. Reject deletion of a nonexistent user
    @Test
    @Order(46)
    void deleteIdNotExists() throws Exception {

        helper.delete(BASE_URL + "/delete/{idUser}", -1)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("usrn-ntfnd"));
    }

    // 47. Verify that an existing user can be deleted
    @Test
    @Order(47)
    void deleteUser() throws Exception {

        helper.delete(
                BASE_URL + "/delete/{idUser}", userId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg")
                        .value("delete successful"));

        assertFalse(usrR.existsById(userId));
    }

    // 48. Verify that deleting a user also deletes its cart
    @Test
    @Order(48)
    void cartIsDeleted() {

        assertNotNull(cartId);

        assertFalse(cartR.existsById(cartId));

        assertTrue(
                cartR.findByUser_IdUser(userId).isEmpty());
    }

    // 49. Verify that a deleted user can no longer be retrieved
    @Test
    @Order(49)
    void getDeletedUser() throws Exception {

        helper.get(
                BASE_URL + "/getByUsername/{username}",
                "user2")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("usrn-ntfnd"));
    }

    // 50. Verify that a deleted user can no longer log in
    @Test
    @Order(50)
    void loginAfterUserDeletion() throws Exception {

        LoginReq req = createLoginRequest(
                "user2", "updatedPassword");

        helper.post(BASE_URL + "/login", req)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg")
                        .value("user-ntfnd"));
    }
}