package edu.secourse.salonapp.controllers;

import edu.secourse.salonapp.services.AppointmentService;
import edu.secourse.salonapp.services.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class UserControllerTest {

    private UserService userService;
    private AppointmentService appointmentService;
    private ByteArrayOutputStream out;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        userService = new UserService();
        appointmentService = new AppointmentService();
        out = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(out));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private UserController controllerWithInput(String input) {
        return new UserController(new Scanner(input), userService, appointmentService);
    }

    @Test
    void createUserCreatesCustomer() {
        UserController controller = controllerWithInput("1\nAda\nada@example.com\n555-1000\nsecret\n");

        controller.createUser();

        assertEquals(1, userService.getAllUsers().size());
        assertTrue(out.toString().contains("Created"));
    }

    @Test
    void createUserCreatesStylistWithSpecialty() {
        UserController controller = controllerWithInput("2\nVidal\nvidal@example.com\n555-2000\nColor\nsecret\n");

        controller.createUser();

        assertEquals("Color", ((edu.secourse.salonapp.models.Stylist) userService.getUser(1)).getSpecialty());
    }

    @Test
    void createUserRejectsInvalidType() {
        UserController controller = controllerWithInput("9\n");

        controller.createUser();

        assertTrue(userService.getAllUsers().isEmpty());
        assertTrue(out.toString().contains("Error"));
    }

    @Test
    void updateUserChangesName() {
        userService.createCustomer("Ada", "ada@example.com", "555-1000");
        UserController controller = controllerWithInput("1\nAda Byron\n\n\n");

        controller.updateUser();

        assertEquals("Ada Byron", userService.getUser(1).getName());
    }

    @Test
    void removeUserDeletesTheUser() {
        userService.createCustomer("Ada", "ada@example.com", "555-1000");
        UserController controller = controllerWithInput("1\n");

        controller.removeUser();

        assertTrue(userService.getAllUsers().isEmpty());
    }

    @Test
    void removeUserReportsErrorForUnknownId() {
        UserController controller = controllerWithInput("999\n");

        controller.removeUser();

        assertTrue(out.toString().contains("Error"));
    }

    @Test
    void listUsersPrintsNoUsersWhenEmpty() {
        UserController controller = controllerWithInput("");

        controller.listUsers();

        assertTrue(out.toString().contains("No users"));
    }

    @Test
    void showAppointmentsForUserPrintsAppointments() {
        var customer = userService.createCustomer("Ada", "ada@example.com", "555-1000");
        var stylist = userService.createStylist("Vidal", "vidal@example.com", "555-2000", "Color");
        appointmentService.createAppointment(customer, stylist, LocalDateTime.of(2026, 12, 1, 10, 0), 50.0);
        UserController controller = controllerWithInput(customer.getId() + "\n");

        controller.showAppointmentsForUser();

        assertTrue(out.toString().contains("Appointment"));
    }

    @Test
    void showAppointmentsForUserReportsErrorForUnknownUser() {
        UserController controller = controllerWithInput("999\n");

        controller.showAppointmentsForUser();

        assertTrue(out.toString().contains("Error"));
    }

    @Test
    void createUserStoresHashedPasswordAndCanCreateAdmin() {
        controllerWithInput("3\nRoot\nroot@example.com\n\nsecret\n").createUser();

        edu.secourse.salonapp.models.User u = userService.getUser(1);
        assertEquals("Admin", u.getRole());
        assertNotEquals("secret", u.getPasswordHash());
        assertTrue(edu.secourse.salonapp.services.AuthService.verify("secret", u.getPasswordHash()));
    }

    @Test
    void createUserRejectsBlankPasswordAndStoresNothing() {
        controllerWithInput("1\nAda\nada@example.com\n\n\n").createUser();

        assertTrue(userService.getAllUsers().isEmpty());
        assertTrue(out.toString().contains("Password is required"));
    }

    @Test
    void removeUserRefusesWhileAppointmentsAreScheduled() {
        var c = userService.createCustomer("Ada", "ada@example.com", "");
        var s = userService.createStylist("Vidal", "vidal@example.com", "", "Color");
        appointmentService.createAppointment(c, s, LocalDateTime.of(2026, 12, 1, 10, 0), 50.0);

        controllerWithInput("2\n").removeUser();

        assertEquals(2, userService.getAllUsers().size());
        assertTrue(out.toString().contains("still has scheduled appointments"));
    }
}
