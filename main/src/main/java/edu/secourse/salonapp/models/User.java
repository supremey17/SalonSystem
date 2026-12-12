package edu.secourse.salonapp.models;

/**
 * Base class for any person known to the salon system.
 * Concrete roles ({@link Customer}, {@link Stylist}, {@link Admin}) extend this class.
 */
public class User {
    private final int id;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;

    /**
     * Creates a new user.
     *
     * @param id    unique identifier assigned by the owning service
     * @param name  full name
     * @param email contact email
     * @param phone contact phone number
     */
    public User(int id, String name, String email, String phone){
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    /** @return the unique identifier of this user */
    public int getId(){
        return id;
    }

    /** @return the user's full name */
    public String getName(){
        return name;
    }

    /** @param name the new full name */
    public void setName(String name) {
        this.name = name;
    }

    /** @return the user's email address */
    public String getEmail(){
        return email;
    }

    /** @param email the new email address */
    public void setEmail(String email) {
        this.email = email;
    }

    /** @return the user's phone number */
    public String getPhone(){
        return phone;
    }

    /** @param phone the new phone number */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** @return the stored password hash ({@code salt:hash}), or null if no password is set */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** @param passwordHash the new password hash, as produced by {@code AuthService.hash} */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** @return the simple name of the concrete subclass, used as a human-readable role label */
    public String getRole() {
        return getClass().getSimpleName();
    }

    @Override
    public String toString(){
        return getRole() + " #" + id + ": " + name + "_" + phone;
    }
}
