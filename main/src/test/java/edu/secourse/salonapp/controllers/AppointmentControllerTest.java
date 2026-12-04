package edu.secourse.salonapp.controllers;

import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;
import edu.secourse.salonapp.services.AppointmentService;
import edu.secourse.salonapp.services.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentControllerTest {

    private UserService userService;
    private AppointmentService appointmentService;
    private Customer customer;
    private Stylist stylist;
    private ByteArrayOutputStream out;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        userService = new UserService();
        appointmentService = new AppointmentService();
        customer = userService.createCustomer("Ada", "ada@example.com", "555-1000");
        stylist = userService.createStylist("Vidal", "vidal@example.com", "555-2000", "Color");
        out = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(out));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    private AppointmentController controllerWithInput(String input) {
        return new AppointmentController(new Scanner(input), userService, appointmentService);
    }

    @Test
    void createAppointmentBooksIt() {
        AppointmentController controller = controllerWithInput(
                customer.getId() + "\n" + stylist.getId() + "\n2026-12-01 10:00\n50\n");

        controller.createAppointment();

        assertEquals(1, appointmentService.getAllAppointments().size());
        assertTrue(out.toString().contains("Created"));
    }

    @Test
    void createAppointmentRejectsNonCustomerId() {
        AppointmentController controller = controllerWithInput(stylist.getId() + "\n");

        controller.createAppointment();

        assertTrue(appointmentService.getAllAppointments().isEmpty());
        assertTrue(out.toString().contains("not a customer"));
    }

    @Test
    void createAppointmentRejectsBadDateFormat() {
        AppointmentController controller = controllerWithInput(
                customer.getId() + "\n" + stylist.getId() + "\nnot-a-date\n");

        controller.createAppointment();

        assertTrue(appointmentService.getAllAppointments().isEmpty());
        assertTrue(out.toString().contains("Error"));
    }

    @Test
    void cancelAppointmentMarksItCancelled() {
        var a = appointmentService.createAppointment(customer, stylist,
                java.time.LocalDateTime.of(2026, 12, 1, 10, 0), 50.0);
        AppointmentController controller = controllerWithInput(a.getId() + "\n");

        controller.cancelAppointment();

        assertEquals(edu.secourse.salonapp.models.Appointment.Status.CANCELLED, a.getStatus());
    }

    @Test
    void modifyAppointmentUpdatesPriceOnly() {
        var a = appointmentService.createAppointment(customer, stylist,
                java.time.LocalDateTime.of(2026, 12, 1, 10, 0), 50.0);
        AppointmentController controller = controllerWithInput(a.getId() + "\n\n\n75\n");

        controller.modifyAppointment();

        assertEquals(75.0, a.getPrice());
    }

    @Test
    void listAppointmentsPrintsNoAppointmentsWhenEmpty() {
        AppointmentController controller = controllerWithInput("");

        controller.listAppointments();

        assertTrue(out.toString().contains("No appointments"));
    }

    @Test
    void listAppointmentsPrintsEachAppointment() {
        appointmentService.createAppointment(customer, stylist,
                java.time.LocalDateTime.of(2026, 12, 1, 10, 0), 50.0);
        AppointmentController controller = controllerWithInput("");

        controller.listAppointments();

        assertTrue(out.toString().contains("Appointment"));
    }
}
