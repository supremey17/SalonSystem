package edu.secourse.salonapp;

import edu.secourse.salonapp.controllers.AppointmentController;
import edu.secourse.salonapp.controllers.UserController;
import edu.secourse.salonapp.services.AppointmentService;
import edu.secourse.salonapp.services.UserService;

import java.io.IOException;
import java.util.Scanner;

/**
 * Console entry point for the salon app. Only an admin is assumed to use
 * this menu; there is no authentication, database, or GUI (see the lab's
 * stated assumptions).
 */
public class    Main {

    private static final String USERS_FILE = "users.csv";

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        UserService userService = new UserService();
        try {
            userService.loadFromFile(USERS_FILE);
        } catch (IOException e) {
            System.out.println("Warning: could not load " + USERS_FILE + ": " + e.getMessage());
        }
        AppointmentService appointmentService = new AppointmentService();
        UserController userController = new UserController(in, userService, appointmentService);
        AppointmentController appointmentController = new AppointmentController(in, userService, appointmentService);

        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1" -> userController.createUser();
                case "2" -> userController.updateUser();
                case "3" -> userController.listUsers();
                case "4" -> userController.removeUser();
                case "5" -> userController.showAppointmentsForUser();
                case "6" -> appointmentController.createAppointment();
                case "7" -> appointmentController.cancelAppointment();
                case "8" -> appointmentController.modifyAppointment();
                case "9" -> appointmentController.listAppointments();
                case "0" -> running = false;
                default -> System.out.println("Error: unknown option");
            }
        }
        try {
            userService.saveToFile(USERS_FILE);
        } catch (IOException e) {
            System.out.println("Warning: could not save " + USERS_FILE + ": " + e.getMessage());
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== Salon App ===");
        System.out.println("1. Create user");
        System.out.println("2. Update user");
        System.out.println("3. List users");
        System.out.println("4. Remove user");
        System.out.println("5. Show appointments for a user");
        System.out.println("6. Create appointment");
        System.out.println("7. Cancel appointment");
        System.out.println("8. Modify appointment");
        System.out.println("9. List all appointments");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }
}
