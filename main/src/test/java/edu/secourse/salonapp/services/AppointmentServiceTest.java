package edu.secourse.salonapp.services;

import edu.secourse.salonapp.models.Appointment;
import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentServiceTest {

    private AppointmentService appointmentService;
    private UserService userService;
    private Customer customer;
    private Stylist stylist;
    private final LocalDateTime when = LocalDateTime.of(2026, 12, 1, 10, 0);

    @BeforeEach
    void setUp() {
        appointmentService = new AppointmentService();
        userService = new UserService();
        customer = userService.createCustomer("Ada", "ada@example.com", "555-1000");
        stylist = userService.createStylist("Vidal", "vidal@example.com", "555-2000", "Color");
    }

    @Test
    void createAppointmentAssignsIdAndSchedulesIt() {
        Appointment a = appointmentService.createAppointment(customer, stylist, when, 50.0);

        assertEquals(1, a.getId());
        assertEquals(Appointment.Status.SCHEDULED, a.getStatus());
        assertEquals(a, appointmentService.getAppointment(a.getId()));
    }

    @Test
    void createAppointmentRejectsNullCustomer() {
        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(null, stylist, when, 50.0));
    }

    @Test
    void createAppointmentRejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(customer, stylist, when, -5.0));
    }

    @Test
    void getAppointmentThrowsForUnknownId() {
        assertThrows(IllegalArgumentException.class, () -> appointmentService.getAppointment(999));
    }

    @Test
    void getAllAppointmentsReturnsEveryCreatedAppointment() {
        appointmentService.createAppointment(customer, stylist, when, 50.0);
        appointmentService.createAppointment(customer, stylist, when.plusDays(1), 60.0);

        assertEquals(2, appointmentService.getAllAppointments().size());
    }

    @Test
    void getAppointmentsForUserFindsAppointmentsForCustomerAndStylist() {
        Appointment a = appointmentService.createAppointment(customer, stylist, when, 50.0);

        List<Appointment> forCustomer = appointmentService.getAppointmentsForUser(customer.getId());
        List<Appointment> forStylist = appointmentService.getAppointmentsForUser(stylist.getId());

        assertEquals(List.of(a), forCustomer);
        assertEquals(List.of(a), forStylist);
    }

    @Test
    void getAppointmentsForUserReturnsEmptyListWhenNoneMatch() {
        appointmentService.createAppointment(customer, stylist, when, 50.0);

        assertTrue(appointmentService.getAppointmentsForUser(999).isEmpty());
    }

    @Test
    void modifyAppointmentUpdatesOnlyProvidedFields() {
        Appointment a = appointmentService.createAppointment(customer, stylist, when, 50.0);
        LocalDateTime newTime = when.plusHours(2);

        Appointment modified = appointmentService.modifyAppointment(a.getId(), newTime, null, 75.0);

        assertEquals(newTime, modified.getDateTime());
        assertEquals(stylist, modified.getStylist());
        assertEquals(75.0, modified.getPrice());
    }

    @Test
    void modifyAppointmentThrowsWhenCancelled() {
        Appointment a = appointmentService.createAppointment(customer, stylist, when, 50.0);
        appointmentService.cancelAppointment(a.getId());

        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.modifyAppointment(a.getId(), when.plusDays(1), null, null));
    }

    @Test
    void cancelAppointmentSetsStatusToCancelled() {
        Appointment a = appointmentService.createAppointment(customer, stylist, when, 50.0);

        Appointment cancelled = appointmentService.cancelAppointment(a.getId());

        assertEquals(Appointment.Status.CANCELLED, cancelled.getStatus());
    }

    @Test
    void cancelAppointmentThrowsWhenAlreadyCancelled() {
        Appointment a = appointmentService.createAppointment(customer, stylist, when, 50.0);
        appointmentService.cancelAppointment(a.getId());

        assertThrows(IllegalArgumentException.class, () -> appointmentService.cancelAppointment(a.getId()));
    }

    @Test
    void removeAppointmentDeletesIt() {
        Appointment a = appointmentService.createAppointment(customer, stylist, when, 50.0);

        appointmentService.removeAppointment(a.getId());

        assertThrows(IllegalArgumentException.class, () -> appointmentService.getAppointment(a.getId()));
    }

    @Test
    void removeAppointmentThrowsForUnknownId() {
        assertThrows(IllegalArgumentException.class, () -> appointmentService.removeAppointment(999));
    }

    @Test
    void createAppointmentRejectsNullStylistDateTimeAndPrice() {
        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(customer, null, when, 50.0));
        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(customer, stylist, null, 50.0));
        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.createAppointment(customer, stylist, when, null));
        assertTrue(appointmentService.getAllAppointments().isEmpty());
    }

    @Test
    void createAppointmentAllowsZeroPrice() {
        assertEquals(0.0, appointmentService.createAppointment(customer, stylist, when, 0.0).getPrice());
    }

    @Test
    void modifyAppointmentChangesStylistAndKeepsOtherFields() {
        Stylist other = userService.createStylist("Bo", "bo@example.com", "1", "Cut");
        Appointment a = appointmentService.createAppointment(customer, stylist, when, 50.0);

        appointmentService.modifyAppointment(a.getId(), null, other, null);

        assertEquals(other, a.getStylist());
        assertEquals(when, a.getDateTime());
        assertEquals(50.0, a.getPrice());
    }

    @Test
    void modifyAppointmentThrowsForUnknownId() {
        assertThrows(IllegalArgumentException.class,
                () -> appointmentService.modifyAppointment(999, when, null, null));
    }

    @Test
    void completedAppointmentCanStillBeCancelled() {
        Appointment a = appointmentService.createAppointment(customer, stylist, when, 50.0);
        a.setStatus(Appointment.Status.COMPLETED);

        assertEquals(Appointment.Status.CANCELLED, appointmentService.cancelAppointment(a.getId()).getStatus());
    }
}
