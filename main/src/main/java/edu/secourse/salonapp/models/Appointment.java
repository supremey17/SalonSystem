package edu.secourse.salonapp.models;

import java.time.LocalDateTime;

/**
 * Booking that pairs a {@link Customer} with a {@link Stylist} at a given time.
 * The instances are created and managed only through AppointmentService.
 */
public class Appointment {

    /** All states of an Appointment */
    public enum Status{
        SCHEDULED,
        CANCELLED,
        COMPLETED
    }

    private final int id;
    private LocalDateTime dateTime;
    private Customer customer;
    private Stylist stylist;
    private Double price;
    private Status status;

    /**
     * Creates a new appointment in the SCHEDULED state.
     *
     * @param id        unique identifier assigned by the AppointmentService
     * @param dateTime  the date and time of the appointment
     * @param customer  the customer the appointment is for
     * @param stylist   the stylist performing the service
     * @param price     the price of the service
     */
    public Appointment(int id, LocalDateTime dateTime, Customer customer, Stylist stylist, Double price){
        this.id = id;
        this.dateTime = dateTime;
        this.customer = customer;
        this.stylist = stylist;
        this.price = price;
        this.status = Status.SCHEDULED;
    }

    /** @return the unique identifier of this appointment */
    public int getId(){
        return id;
    }

    /** @return the date and time of the appointment */
    public LocalDateTime getDateTime(){
        return dateTime;
    }

    /** @param newDateTime the new date and time */
    public void setDateTime(LocalDateTime newDateTime){
        this.dateTime = newDateTime;
    }

    /** @return the customer the appointment is for */
    public Customer getCustomer(){
        return customer;
    }

    /** @return the stylist performing the service for this appointment */
    public Stylist getStylist(){
        return stylist;
    }

    /** @param newStylist the new stylist performing the service */
    public void setStylist(Stylist newStylist){
        this.stylist = newStylist;
    }

    /** @return the price of the service */
    public Double getPrice(){
        return price;
    }

    /** @param newPrice the new price of the service */
    public void setPrice(Double newPrice){
        this.price = newPrice;
    }

    /** @return the current state of the appointment */
    public Status getStatus(){
        return status;
    }

    /** @param newStatus new state of the appointment */
    public void setStatus(Status newStatus){
        this.status = newStatus;
    }

    /** @return true if a user (either customer or stylist) is a party to this appointment */
    public boolean involvesUser(int userId){
        return (customer != null && customer.getId() == userId)
                || (stylist != null && stylist.getId() == userId);
    }

    @Override
    public String toString(){
        return "Appointment #" + id + ": " + dateTime
                + " | Customer: " + (customer != null ? customer.getName() : "none")
                + " | Stylist: " + (stylist != null ? stylist.getName() : "none")
                + " | Price: " + price
                + " | Status: " + status;
    }
}
