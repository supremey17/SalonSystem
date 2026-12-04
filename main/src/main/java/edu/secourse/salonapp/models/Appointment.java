package edu.secourse.salonapp.models;

import java.time.LocalDateTime;

/**
 * A booking that pairs a {@link Customer} with a {@link Stylist} at a given time.
 * Instances are created and managed exclusively through
 * {@code edu.secourse.salonapp.services.AppointmentService}.
 */
public class Appointment {

    /** Lifecycle state of an {@link Appointment}. */
    public enum Status {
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
     * Creates a new, scheduled appointment.
     *
     * @param id       unique identifier assigned by the owning service
     * @param dateTime the date and time of the appointment
     * @param customer the customer the appointment is for
     * @param stylist  the stylist performing the service
     * @param price    the price of the service
     */
    public Appointment(int id, LocalDateTime dateTime, Customer customer, Stylist stylist, Double price) {
        this.id = id;
        this.dateTime = dateTime;
        this.customer = customer;
        this.stylist = stylist;
        this.price = price;
        this.status = Status.SCHEDULED;
    }

    /** @return the unique identifier of this appointment */
    public int getId() {
        return id;
    }

    /** @return the date and time of the appointment */
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    /** @param dateTime the new date and time */
    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    /** @return the customer the appointment is for */
    public Customer getCustomer() {
        return customer;
    }

    /** @return the stylist performing the service */
    public Stylist getStylist() {
        return stylist;
    }

    /** @param stylist the new stylist performing the service */
    public void setStylist(Stylist stylist) {
        this.stylist = stylist;
    }

    /** @return the price of the service */
    public Double getPrice() {
        return price;
    }

    /** @param price the new price of the service */
    public void setPrice(Double price) {
        this.price = price;
    }

    /** @return the current lifecycle status of the appointment */
    public Status getStatus() {
        return status;
    }

    /** @param status the new lifecycle status */
    public void setStatus(Status status) {
        this.status = status;
    }

    /** @return true if a user (as either customer or stylist) is a party to this appointment */
    public boolean involvesUser(int userId) {
        return (customer != null && customer.getId() == userId)
                || (stylist != null && stylist.getId() == userId);
    }

    @Override
    public String toString() {
        return "Appointment #" + id + ": " + dateTime
                + " | customer: " + (customer != null ? customer.getName() : "none")
                + " | stylist: " + (stylist != null ? stylist.getName() : "none")
                + " | price: " + price
                + " | status: " + status;
    }
}
