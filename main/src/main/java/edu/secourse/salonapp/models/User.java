package edu.secourse.salonapp.models;

/**
 * Base class for the other classes in the salon system which represent roles.
 * The roles {@link Customer}, {@link Stylist} extend this class.
 */

public class User {
    private final int id;
    private String name;
    private String email;
    private String phone;

    /**
     * Creates a new user.
     *
     * @param id The unique identifier assigned by the UserService (The service gives the id not you to it)
     * @param name full name of the user
     * @param email contact email of the user
     * @param phone contact phone number of the user
     */

    public User(int id, String name, String email, String phone){
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    /** @return the unique identifier of the user*/
    public int getId(){
        return id;
    }

    /** @return the user's full name */
    public String getName(){
        return name;
    }

    /** @param newName the new full name */
    public void setName(String newName){
        this.name = newName;
    }

    /** @return the user's contact email */
    public String getEmail(){
        return email;
    }

    /** @param newEmail the new contact email */
    public void setEmail(String newEmail){
        this.email = newEmail;
    }

    /** @return the user's contact phone number */
    public String getPhone(){
        return phone;
    }

    /** @param newPhone the new contact phone number */
    public void setPhone(String newPhone){
        this.phone = newPhone;
    }

    /** @return the user's role */
    public String getRole(){
        /* so this essentially returns the class at runtime (getClass())
        and then turns the class into a simple string (getSimpleName()) */
        return getClass().getSimpleName();
    }

    @Override
    public String toString(){
        return getRole() + " #" + id + ": " + name + "_" + phone;
    }
}
