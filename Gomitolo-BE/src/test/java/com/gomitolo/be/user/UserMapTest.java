package com.gomitolo.be.user;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gomitolo.be.dto.output.UserDTO;
import com.gomitolo.be.enums.UserRole;
import com.gomitolo.be.mapper.UserMap;
import com.gomitolo.be.models.User;

public class UserMapTest {

    private User customer;
    private User admin;

    // Initialize test users before each test
    @BeforeEach
    void setUp() {

        customer = new User();
        customer.setIdUser(1);
        customer.setUsername("testCustomer");
        customer.setEmail("customer@example.com");
        customer.setPassword("encodedPassword");
        customer.setPhoneNumber("3331234567");
        customer.setRole(UserRole.CUSTOMER);

        admin = new User();
        admin.setIdUser(2);
        admin.setUsername("testAdmin");
        admin.setEmail("admin@example.com");
        admin.setPassword("encodedAdminPassword");
        admin.setPhoneNumber("3339876543");
        admin.setRole(UserRole.ADMIN);
    }

    // Verify that a CUSTOMER entity is correctly mapped
    @Test
    void mapCustomerToDTO() {

        UserDTO dto = UserMap.buildUserDTO(customer);

        assertNotNull(dto);
        assertEquals(customer.getIdUser(), dto.getIdUser());
        assertEquals(customer.getUsername(), dto.getUsername());
        assertEquals(customer.getEmail(), dto.getEmail());
        assertEquals(customer.getPhoneNumber(), dto.getPhoneNumber());
        assertEquals("CUSTOMER", dto.getRole());
    }

    // Verify that an ADMIN entity is correctly mapped
    @Test
    void mapAdminToDTO() {

        UserDTO dto = UserMap.buildUserDTO(admin);

        assertNotNull(dto);
        assertEquals(admin.getIdUser(), dto.getIdUser());
        assertEquals(admin.getUsername(), dto.getUsername());
        assertEquals(admin.getEmail(), dto.getEmail());
        assertEquals(admin.getPhoneNumber(), dto.getPhoneNumber());
        assertEquals("ADMIN", dto.getRole());
    }

    // Verify that an optional phone number can be null
    @Test
    void mapUserWithoutPhoneNumber() {

        customer.setPhoneNumber(null);

        UserDTO dto = UserMap.buildUserDTO(customer);

        assertNotNull(dto);
        assertNull(dto.getPhoneNumber());

        // Verify that the remaining fields are preserved
        assertEquals(customer.getIdUser(), dto.getIdUser());
        assertEquals(customer.getUsername(), dto.getUsername());
        assertEquals(customer.getEmail(), dto.getEmail());
        assertEquals("CUSTOMER", dto.getRole());
    }

    // Verify that multiple users are correctly mapped
    @Test
    void mapUserListToDTOList() {

        List<User> users = List.of(customer, admin);

        List<UserDTO> result = UserMap.buildUserDTO(users);

        assertNotNull(result);
        assertEquals(2, result.size());

        // Verify the first user
        assertEquals(customer.getIdUser(), result.get(0).getIdUser());
        assertEquals(customer.getUsername(), result.get(0).getUsername());
        assertEquals(customer.getEmail(), result.get(0).getEmail());
        assertEquals(customer.getPhoneNumber(), result.get(0).getPhoneNumber());
        assertEquals("CUSTOMER", result.get(0).getRole());

        // Verify the second user
        assertEquals(admin.getIdUser(), result.get(1).getIdUser());
        assertEquals(admin.getUsername(), result.get(1).getUsername());
        assertEquals(admin.getEmail(), result.get(1).getEmail());
        assertEquals(admin.getPhoneNumber(), result.get(1).getPhoneNumber());
        assertEquals("ADMIN", result.get(1).getRole());
    }

    // Verify that an empty list returns an empty DTO list
    @Test
    void mapEmptyUserList() {

        List<User> users = List.of();

        List<UserDTO> result = UserMap.buildUserDTO(users);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // Verify that the original list order is preserved
    @Test
    void mapUserListPreservesOrder() {

        List<User> users = List.of(admin, customer);

        List<UserDTO> result = UserMap.buildUserDTO(users);

        assertEquals(2, result.size());
        assertEquals(admin.getIdUser(), result.get(0).getIdUser());
        assertEquals(customer.getIdUser(), result.get(1).getIdUser());
    }
}