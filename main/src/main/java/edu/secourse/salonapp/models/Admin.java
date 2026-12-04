package edu.secourse.salonapp.models;

/**
 * An administrator account. Admins are the only users who interact with the
 * console application directly (see the lab's assumptions), but they are
 * still modeled as a {@link User} subtype so they can be created, listed,
 * and managed like any other user.
 */
public class Admin extends User {

    /**
     * Creates a new admin.
     *
     * @param id    unique identifier assigned by the owning service
     * @param name  full name
     * @param email contact email
     * @param phone contact phone number
     */
    public Admin(int id, String name, String email, String phone) {
        super(id, name, email, phone);
    }
}
