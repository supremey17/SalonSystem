package edu.secourse.salonapp.services;

import edu.secourse.salonapp.models.Appointment;
import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Business logic for creating, reading, updating, cancelling and removing
 * {@link Appointment}s. Appointments are kept in memory; there is no
 * database backing this service.
 */
public class AppointmentService {
    private final Map<Integer, Appointment> appointments = new LinkedHashMap<>();
    private int nextId = 1;

    /**
     * Creates and schedules a new appointment.
     *
     * @param customer  the customer the appointment is for, required
     * @param stylist   the stylist performing the service, required
     * @param dateTime  the date and time of the appointment, required
     * @param price     the price of the service, required and non-negative
     * @return the created appointment
     * @throws IllegalArgumentException if customer, stylist, or dateTime is null,
     *                                  or price is null/negative
     */
    public Appointment createAppointment(Customer customer, Stylist stylist, LocalDateTime dateTime, Double price){
        validate(customer, stylist, dateTime, price);
        Appointment appointment = new Appointment(nextId++, dateTime, customer, stylist, price);
        appointments.put(appointment.getId(), appointment);
        return appointment;
    }

    /**
     * Looks up an appointment by id.
     *
     * @param id the appointment id
     * @return the matching appointment
     * @throws IllegalArgumentException if no appointment has that id
     */
    public Appointment getAppointment(int id){
        Appointment appointment = appointments.get(id);
        if (appointment == null) throw new IllegalArgumentException("No appointment with id: " + id);
        return appointment;
    }

    /** @return every appointment currently known to the service */
    public List<Appointment> getAllAppointments(){
        return new ArrayList<>(appointments.values());
    }

    /**
     * Finds every appointment a given user (customer or stylist) is part of.
     *
     * @param userId id of the customer or stylist
     * @return appointments involving that user, in creation order
     */
    public List<Appointment> getAppointmentsForUser(int userId){
        List<Appointment> result = new ArrayList<>();
        for(Appointment appointment : appointments.values()){
            if (appointment.involvesUser(userId)) result.add(appointment);
        }
        return result;
    }

    /**
     * Modifies the date/time, stylist, and/or price of an existing appointment.
     * Any argument that is null leaves the corresponding field unchanged.
     *
     * @param id        id of the appointment to modify
     * @param dateTime  new date/time, or null to leave unchanged
     * @param stylist   new stylist, or null to leave unchanged
     * @param price     new price, or null to leave unchanged
     * @return the updated appointment
     * @throws IllegalArgumentException if no appointment has that id, or the
     *                                  appointment is cancelled
     */
    public Appointment modifyAppointment(int id, LocalDateTime dateTime, Stylist stylist, Double price){
        Appointment appointment = getAppointment(id);
        if (appointment.getStatus() == Appointment.Status.CANCELLED){
            throw new IllegalArgumentException("Cannot modify a cancelled appointment");
        }
        if (dateTime != null) appointment.setDateTime(dateTime);
        if (stylist != null) appointment.setStylist(stylist);
        if (price != null) appointment.setPrice(price);
        return appointment;
    }

    /**
     * Cancels an appointment.
     *
     * @param id id of the appointment to cancel
     * @return the cancelled appointment
     * @throws IllegalArgumentException if no appointment has that id, or it
     *                                  is already cancelled
     */
    public Appointment cancelAppointment(int id){
        Appointment appointment = getAppointment(id);
        if (appointment.getStatus() == Appointment.Status.CANCELLED){
            throw new IllegalArgumentException("Appointment " + id + " is already cancelled");
        }
        appointment.setStatus(Appointment.Status.CANCELLED);
        return appointment;
    }

    /**
     * Permanently removes an appointment from the system.
     *
     * @param id id of the appointment to remove
     * @throws IllegalArgumentException if no appointment has that id
     */
    public void removeAppointment(int id){
        if (appointments.remove(id) == null) throw new IllegalArgumentException("No appointment with id: " + id);
    }

    private void validate(Customer customer, Stylist stylist, LocalDateTime dateTime, Double price){
        if (customer == null) throw new IllegalArgumentException("Customer is required");
        if (stylist == null) throw new IllegalArgumentException("Stylist is required");
        if (dateTime == null) throw new IllegalArgumentException("Date/time is required");
        if (price == null || price < 0) throw new IllegalArgumentException("Price must be a non-negative number");
    }
}
