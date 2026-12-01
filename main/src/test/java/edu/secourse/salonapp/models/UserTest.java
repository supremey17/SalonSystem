package edu.secourse.salonapp.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void settersUpdateFields() {
        Customer c = new Customer(1, "Ada", "ada@example.com", "555-1000");

        c.setName("Ada Byron");
        c.setEmail("byron@example.com");
        c.setPhone("555-2000");

        assertEquals("Ada Byron", c.getName());
        assertEquals("byron@example.com", c.getEmail());
        assertEquals("555-2000", c.getPhone());
    }

    @Test
    void getRoleReturnsConcreteSubclassName() {
        Customer c = new Customer(1, "Ada", "ada@example.com", "555-1000");
        Stylist s = new Stylist(2, "Vidal", "vidal@example.com", "555-2000", "Color");
        Admin a = new Admin(3, "Root", "root@example.com", "555-3000");

        assertEquals("Customer", c.getRole());
        assertEquals("Stylist", s.getRole());
        assertEquals("Admin", a.getRole());
    }

    @Test
    void stylistSpecialtyCanBeChanged() {
        Stylist s = new Stylist(1, "Vidal", "vidal@example.com", "555-2000", "Color");

        s.setSpecialty("Cuts");

        assertEquals("Cuts", s.getSpecialty());
        assertTrue(s.toString().contains("Cuts"));
    }
}
