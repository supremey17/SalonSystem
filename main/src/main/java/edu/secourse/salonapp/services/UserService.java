package edu.secourse.salonapp.services;

import edu.secourse.salonapp.models.Admin;
import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;
import edu.secourse.salonapp.models.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for creating, reading, updating, and removing {@link User}s.
 * Users are kept in memory while the app runs; {@link Database} saves and loads them.
 */
public class UserService {
    private final Map<Integer, User> users = new LinkedHashMap<>();
    private int nextId = 1;

    /**
     * Creates and stores a new {@link Customer}.
     *
     * @param name  full name, required
     * @param email contact email (also the login username), required and unique
     * @param phone contact phone number
     * @return the created customer
     * @throws IllegalArgumentException if name or email is blank, or the email is taken
     */
    public Customer createCustomer(String name, String email, String phone){
        validate(name, email);
        Customer c = new Customer(nextId++, name, email, phone);
        users.put(c.getId(), c);
        return c;
    }

    /**
     * Creates and stores a new {@link Stylist}.
     *
     * @param name      full name, required
     * @param email     contact email, required
     * @param phone     contact phone number
     * @param specialty the stylist's area of specialty
     * @return the created stylist
     * @throws IllegalArgumentException if name or email is blank, or the email is taken
     */
    public Stylist createStylist(String name, String email, String phone, String specialty){
        validate(name, email);
        Stylist s = new Stylist(nextId++, name, email, phone, specialty);
        users.put(s.getId(), s);
        return s;
    }

    /**
     * Creates and stores a new {@link Admin}.
     *
     * @param name  full name, required
     * @param email contact email (also the login username), required and unique
     * @param phone contact phone number
     * @return the created admin
     * @throws IllegalArgumentException if name or email is blank, or the email is taken
     */
    public Admin createAdmin(String name, String email, String phone){
        validate(name, email);
        Admin a = new Admin(nextId++, name, email, phone);
        users.put(a.getId(), a);
        return a;
    }

    /**
     * Adds a user that already has an id (for example, one loaded from the database).
     * Later ids continue after the highest id seen.
     *
     * @param u the user to add
     */
    public void restore(User u){
        users.put(u.getId(), u);
        nextId = Math.max(nextId, u.getId() + 1);
    }

    /**
     * Finds the user with the given email, ignoring case.
     *
     * @param email the email (login username)
     * @return the matching user, or null if there is none
     */
    public User findByEmail(String email){
        for (User u : users.values()) {
            if (u.getEmail() != null && u.getEmail().equalsIgnoreCase(email)) return u;
        }
        return null;
    }

    /**
     * Looks up a user by id.
     *
     * @param id the user id
     * @return the matching user
     * @throws IllegalArgumentException if no user has that id
     */
    public User getUser(int id){
        User u = users.get(id);
        if(u == null) throw new IllegalArgumentException("No user with id: " + id);
        return u;
    }

    /** @return every user currently known to the service */
    public List<User> getAllUsers(){
        return new ArrayList<>(users.values());
    }

    /**
     * Updates the mutable details of a user. Any argument that is null or
     * blank leaves the corresponding field unchanged.
     *
     * @param id    id of the user to update
     * @param name  new name, or null/blank to leave unchanged
     * @param email new email, or null/blank to leave unchanged
     * @param phone new phone, or null/blank to leave unchanged
     * @return the updated user
     * @throws IllegalArgumentException if no user has that id, or the new email belongs to another user
     */
    public User updateUser(int id, String name, String email, String phone){
        User u = getUser(id);
        if (!isBlank(name)) u.setName(name);
        if (!isBlank(email)) {
            User other = findByEmail(email);
            if (other != null && other != u) throw new IllegalArgumentException("Email already in use: " + email);
            u.setEmail(email);
        }
        if (!isBlank(phone)) u.setPhone(phone);
        return u;
    }

    /**
     * Removes a user by id.
     *
     * @param id id of the user to remove
     * @throws IllegalArgumentException if no user has that id
     */
    public void removeUser(int id){
        if (users.remove(id) == null) throw new IllegalArgumentException("No user with id: " + id);
    }

    private void validate(String name, String email){
        if(isBlank(name)) throw new IllegalArgumentException("Name is required");
        if(isBlank(email)) throw new IllegalArgumentException("Email is required");
        if(findByEmail(email) != null) throw new IllegalArgumentException("Email already in use: " + email);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
