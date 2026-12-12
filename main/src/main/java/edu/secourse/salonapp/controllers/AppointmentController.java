package edu.secourse.salonapp.controllers;

import edu.secourse.salonapp.models.Appointment;
import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;
import edu.secourse.salonapp.models.User;
import edu.secourse.salonapp.services.AppointmentService;
import edu.secourse.salonapp.services.UserService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Handles console input/output for creating, modifying, cancelling, and
 * listing {@link Appointment}s. Input validation here is limited to parsing
 * and role checks; business-rule validation lives in {@link AppointmentService}.
 */
public class AppointmentController {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Scanner in;
    private final UserService userService;
    private final AppointmentService appointmentService;

    /**
     * @param in                 source of console input
     * @param userService        service used to resolve customer/stylist ids
     * @param appointmentService service used to manage appointments
     */
    public AppointmentController(Scanner in, UserService userService, AppointmentService appointmentService) {
        this.in = in;
        this.userService = userService;
        this.appointmentService = appointmentService;
    }

    /** Prompts for a customer id, stylist id, date/time, and price, then books the appointment. */
    public void createAppointment() {
        Customer customer = askCustomer("Customer id: ");
        if (customer != null) createAppointment(customer);
    }

    /**
     * Books an appointment for a known customer (used by the customer dashboard).
     *
     * @param customer the customer the appointment is for
     */
    public void createAppointment(Customer customer) {
        Stylist stylist = askStylist("Stylist id: ");
        if (stylist == null) return;
        LocalDateTime dateTime = askDateTime("Date/time (yyyy-MM-dd HH:mm): ");
        if (dateTime == null) return;
        Double price = askPrice("Price: ");
        if (price == null) return;

        try {
            Appointment a = appointmentService.createAppointment(customer, stylist, dateTime, price);
            System.out.println("Created: " + a);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Prompts for an appointment id and cancels it. */
    public void cancelAppointment() {
        cancelAppointment(null);
    }

    /**
     * Prompts for an appointment id and cancels it.
     *
     * @param actor the logged-in user, who may only cancel their own appointments; null for no limit (admin)
     */
    public void cancelAppointment(User actor) {
        Integer id = askOwnedId(actor);
        if (id == null) return;
        try {
            Appointment a = appointmentService.cancelAppointment(id);
            System.out.println("Cancelled: " + a);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Prompts for an appointment id and new details, leaving blanks unchanged. */
    public void modifyAppointment() {
        modifyAppointment(null);
    }

    /**
     * Prompts for an appointment id and new details, leaving blanks unchanged.
     *
     * @param actor the logged-in user, who may only modify their own appointments; null for no limit (admin)
     */
    public void modifyAppointment(User actor) {
        Integer id = askOwnedId(actor);
        if (id == null) return;

        String dateTimeInput = ask("New date/time (yyyy-MM-dd HH:mm, blank to keep current): ");
        LocalDateTime dateTime = null;
        if (!dateTimeInput.isBlank()) {
            dateTime = parseDateTime(dateTimeInput);
            if (dateTime == null) return;
        }

        String stylistInput = ask("New stylist id (blank to keep current): ");
        Stylist stylist = null;
        if (!stylistInput.isBlank()) {
            stylist = resolveStylist(stylistInput);
            if (stylist == null) return;
        }

        String priceInput = ask("New price (blank to keep current): ");
        Double price = null;
        if (!priceInput.isBlank()) {
            price = parsePrice(priceInput);
            if (price == null) return;
        }

        try {
            Appointment a = appointmentService.modifyAppointment(id, dateTime, stylist, price);
            System.out.println("Modified: " + a);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Prompts for an appointment id and marks it completed (the customer earns a reward point).
     *
     * @param actor the logged-in user, who may only complete their own appointments; null for no limit (admin)
     */
    public void completeAppointment(User actor) {
        Integer id = askOwnedId(actor);
        if (id == null) return;
        try {
            Appointment a = appointmentService.completeAppointment(id);
            System.out.println("Completed: " + a);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Prompts for a date range and prints completed-appointment revenue per stylist. */
    public void revenueReport() {
        LocalDate from = askDate("From (yyyy-MM-dd): ");
        if (from == null) return;
        LocalDate to = askDate("To (yyyy-MM-dd): ");
        if (to == null) return;
        Map<String, Double> totals = appointmentService.revenueByStylist(from, to);
        if (totals.isEmpty()) {
            System.out.println("No completed appointments in that range");
            return;
        }
        totals.forEach((name, total) -> System.out.printf("%s: %.2f%n", name, total));
        System.out.printf("Total: %.2f%n", totals.values().stream().mapToDouble(Double::doubleValue).sum());
    }

    /** Prints every known appointment. */
    public void listAppointments() {
        List<Appointment> appts = appointmentService.getAllAppointments();
        if (appts.isEmpty()) {
            System.out.println("No appointments");
            return;
        }
        appts.forEach(System.out::println);
    }

    private Customer askCustomer(String prompt) {
        return resolveCustomer(ask(prompt));
    }

    private Stylist askStylist(String prompt) {
        return resolveStylist(ask(prompt));
    }

    private Customer resolveCustomer(String idInput) {
        Integer id = parseId(idInput);
        if (id == null) return null;
        try {
            User u = userService.getUser(id);
            if (!(u instanceof Customer)) {
                System.out.println("Error: user " + id + " is not a customer");
                return null;
            }
            return (Customer) u;
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    private Stylist resolveStylist(String idInput) {
        Integer id = parseId(idInput);
        if (id == null) return null;
        try {
            User u = userService.getUser(id);
            if (!(u instanceof Stylist)) {
                System.out.println("Error: user " + id + " is not a stylist");
                return null;
            }
            return (Stylist) u;
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    private Integer askOwnedId(User actor) {
        Integer id = askId("Appointment id: ");
        if (id == null || actor == null) return id;
        try {
            if (appointmentService.getAppointment(id).involvesUser(actor.getId())) return id;
            System.out.println("Error: appointment " + id + " is not yours");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    private LocalDate askDate(String prompt) {
        try {
            return LocalDate.parse(ask(prompt));
        } catch (DateTimeParseException e) {
            System.out.println("Error: date must look like yyyy-MM-dd");
            return null;
        }
    }

    private LocalDateTime askDateTime(String prompt) {
        return parseDateTime(ask(prompt));
    }

    private LocalDateTime parseDateTime(String input) {
        try {
            return LocalDateTime.parse(input, FORMAT);
        } catch (DateTimeParseException e) {
            System.out.println("Error: date/time must look like yyyy-MM-dd HH:mm");
            return null;
        }
    }

    private Double askPrice(String prompt) {
        return parsePrice(ask(prompt));
    }

    private Double parsePrice(String input) {
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            System.out.println("Error: price must be a number");
            return null;
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private Integer askId(String prompt) {
        return parseId(ask(prompt));
    }

    private Integer parseId(String input) {
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Error: id must be a number");
            return null;
        }
    }
}
