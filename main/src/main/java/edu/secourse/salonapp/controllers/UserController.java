package edu.secourse.salonapp.controllers;

import edu.secourse.salonapp.models.Appointment;
import edu.secourse.salonapp.models.User;
import edu.secourse.salonapp.services.AppointmentService;
import edu.secourse.salonapp.services.UsersService;

import java.util.List;
import java.util.Scanner;

public class UserController {
    private final Scanner in;
    private final UsersService usersService;
    private final AppointmentService appointmentService;

    public UserController(Scanner in, UsersService usersService, AppointmentService appointmentService) {
        this.in = in;
        this.usersService = usersService;
        this.appointmentService = appointmentService;
    }

    public void createUser() {
        String type = ask("Type (1 = customer, 2 = Stylist): ");
        String name = ask("Name: ");
        String email = ask("Email: ");
        String phone = ask("Phone: ");
        try {
            User u = type.equals("2")
                    ? usersService.createStylist(name, email, phone, ask("Specialty: "))
                    : usersService.createCustomer(name, email, phone);
            System.out.println("Created" + u);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //Show all appointments a user might have by having them type in their id
    public void showAppointmentsForUser() {
        Integer id = askId("User id: ");
        if (id == null) return;
        List<Appointment> list = appointmentService.getAppointmentsForUser(id);
        if (List.isEmpty()) System.out.println("No Appointments");
        list.forEach(System.out::println);
    }

    //remove a users appointment by using their id
    public void removeUser() {
        Integer id = new askId("User id: ");
        if (id == null) return;
        try {
            appointmentService.removeUser(id);
            System.out.println("Remove User" + id);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //print every User
    public void listUsers() {
        List<User> list = usersService.getAllUsers();
        if (list.isEmpty()) System.out.println("No Users");
        list.forEach(System.out::println);
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private Integer askId(String prompt) {
        try {
            return Integer.parseInt(ask(prompt));
        } catch (numberFormatException e) {
            System.out.println("Error: id must be a number");
            return null;
        }
    }
}