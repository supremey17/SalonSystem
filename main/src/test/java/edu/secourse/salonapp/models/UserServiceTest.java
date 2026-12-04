package edu.secourse.salonapp.services;

import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;
import edu.secourse.salonapp.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UsersServiceTest {

    private UsersService service;

    @BeforeEach
    void setUp() {
        service = new UsersService();
    }

    @Nested
    class CreateCustomer {
        @Test
        void returnsCustomerWithGivenDetails() {
            Customer c = service.createCustomer("Ana", "ana@mail.com", "555-0101");

            assertEquals(1, c.getId());
            assertEquals("Ana", c.getName());
            assertEquals("ana@mail.com", c.getEmail());
            assertEquals("555-0101", c.getPhone());
            assertEquals("Customer", c.getRole());
        }

        @Test
        void storesTheCustomer() {
            Customer c = service.createCustomer("Ana", "ana@mail.com", "555-0101");
            assertSame(c, service.getUser(c.getId()));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t"})
        void rejectsBlankName(String name) {
            var e = assertThrows(IllegalArgumentException.class,
                    () -> service.createCustomer(name, "ana@mail.com", "555"));
            assertTrue(e.getMessage().toLowerCase().contains("name"));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        void rejectsBlankEmail(String email) {
            var e = assertThrows(IllegalArgumentException.class,
                    () -> service.createCustomer("Ana", email, "555"));
            assertTrue(e.getMessage().toLowerCase().contains("email"));
        }

        @Test
        void phoneIsOptional() {
            assertDoesNotThrow(() -> service.createCustomer("Ana", "ana@mail.com", null));
        }

        @Test
        void failedCreateDoesNotStoreAnythingOrBurnAnId() {
            assertThrows(IllegalArgumentException.class, () -> service.createCustomer("", "x@mail.com", "1"));
            assertTrue(service.getAllUsers().isEmpty());

            Customer c = service.createCustomer("Ana", "ana@mail.com", "1");
            assertEquals(1, c.getId());
        }
    }

    @Nested
    class CreateStylist {
        @Test
        void returnsStylistWithSpecialty() {
            Stylist s = service.createStylist("Bo", "bo@mail.com", "555-0202", "Color");

            assertEquals("Bo", s.getName());
            assertEquals("Color", s.getSpecialty());
            assertEquals("Stylist", s.getRole());
            assertSame(s, service.getUser(s.getId()));
        }

        @Test
        void rejectsBlankName() {
            assertThrows(IllegalArgumentException.class,
                    () -> service.createStylist(" ", "bo@mail.com", "555", "Color"));
        }

        @Test
        void rejectsBlankEmail() {
            assertThrows(IllegalArgumentException.class,
                    () -> service.createStylist("Bo", "", "555", "Color"));
        }
    }

    @Nested
    class Ids {
        @Test
        void areSequentialAcrossCustomersAndStylists() {
            assertEquals(1, service.createCustomer("A", "a@mail.com", "1").getId());
            assertEquals(2, service.createStylist("B", "b@mail.com", "2", "Cut").getId());
            assertEquals(3, service.createCustomer("C", "c@mail.com", "3").getId());
        }

        @Test
        void areNotReusedAfterRemoval() {
            User a = service.createCustomer("A", "a@mail.com", "1");
            service.removeUser(a.getId());

            User b = service.createCustomer("B", "b@mail.com", "2");
            assertNotEquals(a.getId(), b.getId());
        }

        @Test
        void separateServiceInstancesHaveSeparateCounters() {
            service.createCustomer("A", "a@mail.com", "1");
            assertEquals(1, new UsersService().createCustomer("B", "b@mail.com", "2").getId());
        }
    }

    @Nested
    class GetUser {
        @Test
        void throwsForUnknownId() {
            var e = assertThrows(IllegalArgumentException.class, () -> service.getUser(99));
            assertTrue(e.getMessage().contains("99"));
        }
    }

    @Nested
    class GetAllUsers {
        @Test
        void emptyWhenNoUsers() {
            assertTrue(service.getAllUsers().isEmpty());
        }

        @Test
        void returnsUsersInCreationOrder() {
            User a = service.createCustomer("A", "a@mail.com", "1");
            User b = service.createStylist("B", "b@mail.com", "2", "Cut");
            User c = service.createCustomer("C", "c@mail.com", "3");

            assertEquals(List.of(a, b, c), service.getAllUsers());
        }

        @Test
        void returnedListIsACopy() {
            service.createCustomer("A", "a@mail.com", "1");
            service.getAllUsers().clear();

            assertEquals(1, service.getAllUsers().size());
        }
    }

    @Nested
    class UpdateUser {
        @Test
        void changesName() {
            User u = service.createCustomer("Ana", "ana@mail.com", "555");
            service.updateUser(u.getId(), "Ana Maria", null, null);
            assertEquals("Ana Maria", service.getUser(u.getId()).getName());
        }

        @Test
        void changesEmail() {
            User u = service.createCustomer("Ana", "ana@mail.com", "555");
            service.updateUser(u.getId(), null, "new@mail.com", null);
            assertEquals("new@mail.com", service.getUser(u.getId()).getEmail());
        }

        @Test
        void changesPhone() {
            User u = service.createCustomer("Ana", "ana@mail.com", "555");
            service.updateUser(u.getId(), null, null, "999");
            assertEquals("999", service.getUser(u.getId()).getPhone());
        }

        @Test
        void blankOrNullFieldsAreLeftAlone() {
            User u = service.createCustomer("Ana", "ana@mail.com", "555");
            service.updateUser(u.getId(), null, "  ", "");

            User after = service.getUser(u.getId());
            assertEquals("Ana", after.getName());
            assertEquals("ana@mail.com", after.getEmail());
            assertEquals("555", after.getPhone());
        }

        @Test
        void keepsStylistSpecialty() {
            Stylist s = service.createStylist("Bo", "bo@mail.com", "1", "Color");
            service.updateUser(s.getId(), "Bobby", null, null);
            assertEquals("Color", ((Stylist) service.getUser(s.getId())).getSpecialty());
        }

        @Test
        void throwsForUnknownId() {
            assertThrows(IllegalArgumentException.class, () -> service.updateUser(42, "X", null, null));
        }
    }

    @Nested
    class RemoveUser {
        @Test
        void removesTheUser() {
            User a = service.createCustomer("A", "a@mail.com", "1");
            User b = service.createCustomer("B", "b@mail.com", "2");

            service.removeUser(a.getId());

            assertEquals(List.of(b), service.getAllUsers());
            assertThrows(IllegalArgumentException.class, () -> service.getUser(a.getId()));
        }

        @Test
        void throwsForUnknownId() {
            assertThrows(IllegalArgumentException.class, () -> service.removeUser(7));
        }

        @Test
        void throwsWhenRemovedTwice() {
            User a = service.createCustomer("A", "a@mail.com", "1");
            service.removeUser(a.getId());
            assertThrows(IllegalArgumentException.class, () -> service.removeUser(a.getId()));
        }
    }
}
