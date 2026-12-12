package edu.secourse.salonapp;

import edu.secourse.salonapp.controllers.AppointmentController;
import edu.secourse.salonapp.controllers.SessionController;
import edu.secourse.salonapp.controllers.UserController;
import edu.secourse.salonapp.services.AppointmentService;
import edu.secourse.salonapp.services.AuthService;
import edu.secourse.salonapp.services.Database;
import edu.secourse.salonapp.services.UserService;

import java.sql.SQLException;
import java.time.Clock;
import java.util.Scanner;

/**
 * Console entry point. Loads users and appointments from the database, runs the
 * login screen and role dashboards, and saves everything on exit.
 * The database url can be changed with {@code -Dsalon.db=...} (default {@code jdbc:h2:./salon}).
 */
public class Main {

    /** @param args unused */
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        UserService userService = new UserService();
        AppointmentService appointmentService = new AppointmentService();
        Database db = new Database(System.getProperty("salon.db", "jdbc:h2:./salon"));
        try {
            db.load(userService, appointmentService);
        } catch (SQLException e) {
            System.out.println("Warning: could not load database: " + e.getMessage());
        }

        SessionController session = new SessionController(in, userService, appointmentService,
                new AuthService(userService),
                new UserController(in, userService, appointmentService),
                new AppointmentController(in, userService, appointmentService),
                Clock.systemDefaultZone());
        session.setupAdminIfNeeded();
        session.run();

        try {
            db.save(userService, appointmentService);
        } catch (SQLException e) {
            System.out.println("Warning: could not save database: " + e.getMessage());
        }
        System.out.println("Goodbye.");
    }
}
