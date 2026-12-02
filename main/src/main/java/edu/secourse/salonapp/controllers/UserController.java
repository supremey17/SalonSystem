package edu.secourse.salonapp.controllers;

import edu.secourse.salonapp.models.Appointment;
import edu.secourse.salonapp.models.User;
import edu.secourse.salonapp.services.AppointmentService;
import edu.secourse.salonapp.services.UserService;

import java.util.List;
import java.util.Scanner;

/**
 * Handles console input/output for everything related to {@link User}s:
 * Creating, updating, listing, removing, and looking up a user's appointments.
 * Input validation here is limited to parsing; business-rule validation
 * lives in {@link UserService}.
 */
public class UserController {
    private final Scanner in;
    private final UserService userService;
    private final AppointmentService appointmentService;

    /**
     * @param in                    source of console input
     * @param userService           service used to manage users
     * @param appointmentService    service used to look up a user's appointments
     */
    public UserController(Scanner in, UserService userService, AppointmentService appointmentService){
        this.in = in;
        this.userService = userService;
        this.appointmentService = appointmentService;
    }

    /** Prompts for the details of a new customer or stylist and creates it. */
    public void createUser(){
        String type = ask("Type (1 = Customer, 2 = Stylist): ");
        if (!type.equals("1") && !type.equals("2")) {
            System.out.println("Error: type must be 1 or 2");
            return;
        }
        String name = ask("Name: ");
        String email = ask("Email: ");
        String phone = ask("Phone: ");
        try{
            User user = type.equals("2")
                    ? userService.createStylist(name, email, phone, ask("Specialty: "))
                    : userService.createCustomer(name, email, phone);
            System.out.println("Created: " + user);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Prompts for a user id and new details, then updates that user. */
    public void updateUser(){
        Integer id = askId("User id: ");
        if(id == null) return;
        String name = ask("New name (blank to keep current): ");
        String email = ask("New email (blank to keep current): ");
        String phone = ask("New phone (blank to keep current): ");
        try{
            User user = userService.updateUser(id, name, email, phone);
            System.out.println("Updated: " + user);
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Prompts for a user id and prints every appointment that user is part of. */
    public void showAppointmentsForUser(){
        Integer id = askId("User id: ");
        if(id == null) return;
        try{
            userService.getUser(id);
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
            return;
        }
        List<Appointment> appointments = appointmentService.getAppointmentsForUser(id);
        if(appointments.isEmpty()){
            System.out.println("No appointments for user " + id);
            return;
        }
        appointments.forEach(System.out::println);
    }

    /** Prompts for a user id and removes that user. */
    public void removeUser(){
        Integer id = askId("User id: ");
        if(id == null) return;
        try{
            userService.removeUser(id);
            System.out.println("Removed user " + id);
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Prints every known user. */
    public void listUsers(){
        List<User> list = userService.getAllUsers();
        if (list.isEmpty()){
            System.out.println("No users");
            return;
        }
        list.forEach(System.out::println);
    }

    private String ask(String prompt){
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private Integer askId(String prompt){
        try{
            return Integer.parseInt(ask(prompt));
        } catch (NumberFormatException e){
            System.out.println("Error: id must be a number");
            return null;
        }
    }
}
