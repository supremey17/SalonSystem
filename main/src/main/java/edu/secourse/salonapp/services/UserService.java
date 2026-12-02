package edu.secourse.salonapp.services;

import edu.secourse.salonapp.models.User;
import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for creating, reading, updating and removing {@link User}s.
 * Users are kept in memory; there is no database backing this service.
 */
public class UserService {
    private final Map<Integer, User> users = new LinkedHashMap<>();
    private int nextId = 1;

    /**
     * Creates and store a new {@link Customer}.
     *
     * @param name      full name, required
     * @param email     contact email, required
     * @param phone     contact phone number
     * @return the created customer
     * @throws IllegalArgumentException if name or email is blank
     */
    public Customer createCustomer(String name, String email, String phone){
        validate(name, email);
        Customer customer = new Customer(nextId++, name, email, phone);
        users.put(customer.getId(), customer);
        return customer;
    }

    /**
     * Creates and stores a new {@link Stylist}.
     *
     * @param name      full name, required
     * @param email     contact email, required
     * @param phone     contact phone number
     * @param specialty the stylist's area of specialty
     * @return the created stylist
     * @throws IllegalArgumentException if name or email is blank
     */
    public Stylist createStylist(String name, String email, String phone, String specialty){
        validate(name, email);
        Stylist stylist = new Stylist(nextId++, name, email, phone, specialty);
        users.put(stylist.getId(), stylist);
        return stylist;
    }

    /**
     * Looks up a usr by id.
     *
     * @param id    the user id
     * @return the matching user
     * @throws IllegalArgumentException if no user has that id
     */
    public User getUser(int id){
        User user = users.get(id);
        if( user == null) throw new IllegalArgumentException("No user with id: " + id);
        return user;
    }

    /** @return every user currently known to the service */
    public List<User> getAllUsers(){
        return new ArrayList<>(users.values());
    }

    /**
     * Updates the mutable details of a user. Any argument that is null or
     * blank leaves the corresponding field unchanged.
     *
     * @param id        id of the user to update
     * @param newName   new name, or null/blank to leave unchanged
     * @param newEmail  new email, or null/blank to leave unchanged
     * @param newPhone  new phone, or null/blank to leave unchanged
     * @return the updated user
     * @throws IllegalArgumentException if no user has that id
     */
    public User updateUser(int id, String newName, String newEmail, String newPhone){
        User user = getUser(id);
        if(!isBlank(newName)) user.setName(newName);
        if(!isBlank(newEmail)) user.setEmail(newEmail);
        if(!isBlank(newPhone)) user.setPhone(newPhone);
        return user;
    }

    /**
     * Removes a user by id
     *
     * @param id id of the user to remove
     * @throws IllegalArgumentException if no user has that id
     */
    public void removeUser(int id){
        if(users.remove(id) == null) throw new IllegalArgumentException("No user with id: " + id);
    }

    private void validate(String newName, String newEmail){
        if(isBlank(newName)) throw new IllegalArgumentException("Name is required");
        if(isBlank(newEmail)) throw new IllegalArgumentException("Email is required");
    }

    private static boolean isBlank(String s){
        return s == null || s.isBlank();
    }
}
