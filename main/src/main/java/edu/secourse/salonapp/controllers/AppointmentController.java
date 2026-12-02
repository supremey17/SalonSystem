package edu.secourse.salonapp.controllers;

import edu.secourse.salonapp.models.Appointment;
import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;
import edu.secourse.salonapp.models.User;
import edu.secourse.salonapp.services.AppointmentService;
import edu.secourse.salonapp.services.UserService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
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
     * @param in                    source of console input
     * @param userService           service used to resolve customer/stylist ids
     * @param appointmentService    service used to manage appointments
     */
    public AppointmentController (Scanner in, UserService userService, AppointmentService appointmentService) {
        this.in = in;
        this.userService = userService;
        this.appointmentService = appointmentService;
    }

    /** Prompts for a customer id, stylist id, date/time, and price, then books the appointment. */
    public void createAppointment(){
        Customer customer = askCustomer("Customer id: ");
        if(customer == null) return;
        Stylist stylist = askStylist("Stylist id: ");
        if(stylist == null) return;
        LocalDateTime dateTime = askDateTime("Date/time (yyyy-MM-dd HH:mm): ");
        if(dateTime == null) return;
        Double price = askPrice("Price: ");
        if(price == null) return;

        try{
            Appointment appointment = appointmentService.createAppointment(customer, stylist, dateTime, price);
            System.out.println("Created: " + appointment);
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Prompts for an appointment id and cancels it. */
    public void cancelAppointment(){
        Integer id = askId("Appointment id: ");
        if(id == null) return;
        try {
            Appointment appointment = appointmentService.cancelAppointment(id);
            System.out.println("Cancelled: " + appointment);
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Prompts for an appointment id and new details, leaving blanks unchanged. */
    public void modifyAppointment(){
        Integer id = askId("Appointment id: ");
        if (id == null) return;

        String dateTimeInput = ask("New date/time (yyyy-MM-dd HH:mm, blank to keep current): ");
        LocalDateTime dateTime = null;
        if(!dateTimeInput.isBlank()) {
            dateTime = parseDateTime(dateTimeInput);
            if (dateTime == null) return;
        }

        String stylistInput = ask("New stylist id (blank to keep current): ");
        Stylist stylist = null;
        if(!stylistInput.isBlank()) {
            stylist = resolveStylist(stylistInput);
            if (stylist == null) return;
        }

        String priceInput = ask("New price (blank to keep current): ");
        Double price = null;
        if(!priceInput.isBlank()){
            price = parsePrice(priceInput);
            if (price == null) return;
        }

        try{
            Appointment appointment = appointmentService.modifyAppointment(id, dateTime, stylist, price);
            System.out.println("Modified: " + appointment);
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Prints every known appointment. */
    public void listAppointments(){
            List<Appointment> appointments = appointmentService.getAllAppointments();
            if (appointments.isEmpty()) {
                System.out.println("No appointments");
                return;
            }
            appointments.forEach(System.out::println);
    }

    private Customer askCustomer(String prompt){
        return resolveCustomer(ask(prompt));
    }

    private Stylist askStylist(String prompt){
        return resolveStylist(ask(prompt));
    }

    private Customer resolveCustomer(String idInput){
        Integer id = parseId(idInput);
        if (id == null) return null;
        try{
            User user = userService.getUser(id);
            if(!(user instanceof Customer)){
                System.out.println("Error: user " + id + " is not a customer");
                return null;
            }
            return (Customer) user;
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    private Stylist resolveStylist(String idInput){
        Integer id = parseId(idInput);
        if (id == null) return null;
        try {
            User user = userService.getUser(id);
            if(!(user instanceof Stylist)){
                System.out.println("Error: user "+ id + " is not a stylist");
                return null;
            }
            return (Stylist) user;
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    private LocalDateTime askDateTime(String prompt){
        return parseDateTime(ask(prompt));
    }

    private LocalDateTime parseDateTime(String input){
        try{
            return LocalDateTime.parse(input, FORMAT);
        } catch (DateTimeParseException e){
            System.out.println("Error: date/time must look like yyyy-MM-dd HH:mm");
            return null;
        }
    }

    private Double askPrice(String prompt){
        return parsePrice(ask(prompt));
    }

    private Double parsePrice(String input){
        try{
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            System.out.println("Error: price must be a number");
            return null;
        }
    }

    private String ask(String prompt){
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private Integer askId(String prompt){
        return parseId(ask(prompt));
    }

    private Integer parseId(String input){
        try{
            return Integer.parseInt(input);
        } catch (NumberFormatException e){
            System.out.println("Error: id must be a number");
            return null;
        }
    }
}
