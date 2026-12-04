package edu.secourse.salonapp.services;

import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;
import edu.secourse.salonapp.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService();
    }

    @Test
    void createCustomerAssignsIdAndStoresUser() {
        Customer c = service.createCustomer("Ada Lovelace", "ada@example.com", "555-1000");

        assertEquals(1, c.getId());
        assertEquals("Ada Lovelace", c.getName());
        assertEquals(c, service.getUser(c.getId()));
    }

    @Test
    void createCustomerRejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createCustomer("  ", "ada@example.com", "555-1000"));
    }

    @Test
    void createCustomerRejectsBlankEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createCustomer("Ada Lovelace", "", "555-1000"));
    }

    @Test
    void createStylistAssignsIdAndSpecialty() {
        Stylist s = service.createStylist("Vidal", "vidal@example.com", "555-2000", "Color");

        assertEquals(1, s.getId());
        assertEquals("Color", s.getSpecialty());
    }

    @Test
    void getUserThrowsForUnknownId() {
        assertThrows(IllegalArgumentException.class, () -> service.getUser(999));
    }

    @Test
    void getAllUsersReturnsEveryCreatedUser() {
        service.createCustomer("Ada", "ada@example.com", "1");
        service.createStylist("Vidal", "vidal@example.com", "2", "Color");

        List<User> all = service.getAllUsers();

        assertEquals(2, all.size());
    }

    @Test
    void updateUserChangesOnlyProvidedFields() {
        Customer c = service.createCustomer("Ada", "ada@example.com", "555-1000");

        User updated = service.updateUser(c.getId(), "Ada Byron", "", null);

        assertEquals("Ada Byron", updated.getName());
        assertEquals("ada@example.com", updated.getEmail());
        assertEquals("555-1000", updated.getPhone());
    }

    @Test
    void updateUserThrowsForUnknownId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateUser(999, "New Name", null, null));
    }

    @Test
    void removeUserDeletesTheUser() {
        Customer c = service.createCustomer("Ada", "ada@example.com", "555-1000");

        service.removeUser(c.getId());

        assertThrows(IllegalArgumentException.class, () -> service.getUser(c.getId()));
    }

    @Test
    void removeUserThrowsForUnknownId() {
        assertThrows(IllegalArgumentException.class, () -> service.removeUser(999));
    }
}
