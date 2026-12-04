package edu.secourse.salonapp.models;

public class User {
    private final int id;
    private String name;
    private String email;
    private String phone;

    public User(int id, String name, String email, String phone){
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public int getId(){
        return id;
    }
    public String getName(){
        return name;
    }
    public String getEmail(){
        return email;
    }
    public String getPhone(){
        return phone;
    }

    public String getRole() {
        return getClass().getSimpleName();
    }

    @Override
    public String toString(){
        return getRole() + " #" + id + ": " + name + "_" + phone;
    }

    public void setName() {
        this.name = name;
    }

    public void setEmail() {
        this.email = email;
    }

    public void setPhone() {
        this.phone = phone;
    }
}