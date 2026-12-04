package edu.secourse.salonapp.models;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentTest {

    @Test
    void newAppointmentIsScheduledByDefault() {
        Customer c = new Customer(1, "Ada", "ada@example.com", "555-1000");
        Stylist s = new Stylist(2, "Vidal", "vidal@example.com", "555-2000", "Color");
        Appointment a = new Appointment(1, LocalDateTime.of(2026, 12, 1, 10, 0), c, s, 50.0);

        assertEquals(Appointment.Status.SCHEDULED, a.getStatus());
    }

    @Test
    void involvesUserIsTrueForCustomerAndStylist() {
        Customer c = new Customer(1, "Ada", "ada@example.com", "555-1000");
        Stylist s = new Stylist(2, "Vidal", "vidal@example.com", "555-2000", "Color");
        Appointment a = new Appointment(1, LocalDateTime.of(2026, 12, 1, 10, 0), c, s, 50.0);

        assertTrue(a.involvesUser(c.getId()));
        assertTrue(a.involvesUser(s.getId()));
        assertFalse(a.involvesUser(999));
    }
}
