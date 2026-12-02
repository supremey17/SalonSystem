package edu.secourse.salonapp.models;

/**
 * A salon customer who can book appointments with a {@link Stylist}.
 */
public class Customer extends User {

    /**
     * Creates a new customer.
     *
     * @param id    unique identifier assigned by the owning service
     * @param name  full name
     * @param email contact email
     * @param phone contact phone number
     */
    public Customer(int id, String name, String email, String phone) {
        super(id, name, email, phone);
    }
}
