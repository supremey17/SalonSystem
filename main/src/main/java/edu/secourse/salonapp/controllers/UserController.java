package edu.secourse.salonapp.controllers;

import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;
import edu.secourse.salonapp.models.User;
import edu.secourse.salonapp.services.UsersService;

import java.util.Scanner;

public class UserController {
        private UsersService usersService;
        private Scanner scanner;

    /**
     *
     * @param usersService --
     */
    public UserController(UsersService usersService){
            this.usersService = usersService;
            this.scanner = new Scanner(System.in);

    }

    /**
     *
     */
    public void createUser(){
            IO.println(String.format("Enter user ID: "));
            int id = scanner.nextInt();
            scanner.nextLine();

            int choice = scanner.nextInt();
            scanner.nextLine();

            IO.println(String.format("Enter full name: "));
            String name = scanner.nextLine();

            IO.println(String.format("Enter email: "));
            String email = scanner.nextLine();

            IO.println(String.format("Enter phone number: "));
            String phone = scanner.nextLine();

            try{
                if (choice == 1){
                    Customer customer = usersService.createCustomer(name, email, phone);
                    IO.println(String.format("User created"));
                    IO.println(customer);
                }
                else if (choice == 2) {
                    IO.println(String.format("Enter specialty: "));
                    String specialty = scanner.nextLine();

                    Stylist stylist = usersService.createStylist(name, email, phone, specialty);
                    IO.println(String.format("Stylist created"));
                    IO.println(String.format(String.valueOf(stylist)));
                }
                else {
                    IO.println(String.format("Invalid choice"));
                }
            }
            catch (IllegalArgumentException e){
                IO.println(String.format(e.getMessage()));
            }

    }
    /**
     *
     */
    public void updateUser(){
            IO.println(String.format("Enter new user ID: "));
            int id = scanner.nextInt();
            scanner.nextLine();

            IO.println(String.format("Enter full name: "));
            String name = scanner.nextLine();

            IO.println(String.format("Enter new email: "));
            String email = scanner.nextLine();

            IO.println(String.format("Enter new phone number: "));
            String phone =scanner.nextLine();

            User user = new User(id, name, email, phone);

            usersService.updateUser(user);

            IO.println(String.format("User account updated"));
    }
        public void getUserAppointment(){
            IO.println(String.format("Enter id: "));
            int id = scanner.nextInt();
    }
}
