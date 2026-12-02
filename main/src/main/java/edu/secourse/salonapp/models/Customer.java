package edu.secourse.salonapp.models;

/**
 * A customer who can book appointments with a {@link Stylist} in the Salon.
 */
public class Customer extends User {

    /**
     * Creates a new Customer.
     *
     * @param id unique identifier assigned by the UserService
     * @param name full name of customer
     * @param email contact email of customer
     * @param phone contact phone number of customer
     */
    public Customer(int id, String name, String email, String phone){
        super(id, name, email, phone);
    }
}
