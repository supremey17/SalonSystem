package edu.secourse.salonapp.services;

import edu.secourse.salonapp.models.Appointment;
import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Business logic for creating, reading, updating, cancelling, and removing
 * {@link Appointment}s. Appointments are kept in memory while the app runs;
 * {@link Database} saves and loads them.
 */
public class AppointmentService {
    private final Map<Integer, Appointment> appointments = new LinkedHashMap<>();
    private int nextId = 1;

    /**
     * Creates and schedules a new appointment.
     *
     * @param customer the customer the appointment is for, required
     * @param stylist  the stylist performing the service, required
     * @param dateTime the date and time of the appointment, required
     * @param price    the price of the service, required and non-negative
     * @return the created appointment
     * @throws IllegalArgumentException if customer, stylist, or dateTime is null,
     *                                   or price is null/negative
     */
    public Appointment createAppointment(Customer customer, Stylist stylist, LocalDateTime dateTime, Double price){
        validate(customer, stylist, dateTime, price);
        Appointment a = new Appointment(nextId++, dateTime, customer, stylist, price);
        appointments.put(a.getId(), a);
        return a;
    }

    /**
     * Looks up an appointment by id.
     *
     * @param id the appointment id
     * @return the matching appointment
     * @throws IllegalArgumentException if no appointment has that id
     */
    public Appointment getAppointment(int id){
        Appointment a = appointments.get(id);
        if (a == null) throw new IllegalArgumentException("No appointment with id: " + id);
        return a;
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
        for (Appointment a : appointments.values()) {
            if (a.involvesUser(userId)) result.add(a);
        }
        return result;
    }

    /**
     * Modifies the date/time, stylist, and/or price of an existing appointment.
     * Any argument that is null leaves the corresponding field unchanged.
     *
     * @param id       id of the appointment to modify
     * @param dateTime new date/time, or null to leave unchanged
     * @param stylist  new stylist, or null to leave unchanged
     * @param price    new price, or null to leave unchanged
     * @return the updated appointment
     * @throws IllegalArgumentException if no appointment has that id, or the
     *                                   appointment is cancelled
     */
    public Appointment modifyAppointment(int id, LocalDateTime dateTime, Stylist stylist, Double price){
        Appointment a = getAppointment(id);
        if (a.getStatus() == Appointment.Status.CANCELLED) {
            throw new IllegalArgumentException("Cannot modify a cancelled appointment");
        }
        if (dateTime != null) a.setDateTime(dateTime);
        if (stylist != null) a.setStylist(stylist);
        if (price != null) a.setPrice(price);
        return a;
    }

    /**
     * Cancels an appointment.
     *
     * @param id id of the appointment to cancel
     * @return the cancelled appointment
     * @throws IllegalArgumentException if no appointment has that id, or it
     *                                   is already cancelled
     */
    public Appointment cancelAppointment(int id){
        Appointment a = getAppointment(id);
        if (a.getStatus() == Appointment.Status.CANCELLED) {
            throw new IllegalArgumentException("Appointment " + id + " is already cancelled");
        }
        a.setStatus(Appointment.Status.CANCELLED);
        return a;
    }

    /**
     * Marks an appointment as completed, which earns the customer a reward point.
     *
     * @param id id of the appointment to complete
     * @return the completed appointment
     * @throws IllegalArgumentException if no appointment has that id, or it is
     *                                   cancelled or already completed
     */
    public Appointment completeAppointment(int id){
        Appointment a = getAppointment(id);
        if (a.getStatus() != Appointment.Status.SCHEDULED) {
            throw new IllegalArgumentException("Only a scheduled appointment can be completed (it is " + a.getStatus() + ")");
        }
        a.setStatus(Appointment.Status.COMPLETED);
        return a;
    }

    /**
     * Reward points for a customer: 1 point per completed appointment.
     *
     * @param customerId id of the customer
     * @return number of completed appointments the customer had
     */
    public int getRewardPoints(int customerId){
        return (int) appointments.values().stream()
                .filter(a -> a.getStatus() == Appointment.Status.COMPLETED)
                .filter(a -> a.getCustomer() != null && a.getCustomer().getId() == customerId)
                .count();
    }

    /**
     * A user's non-cancelled appointments on one day, earliest first.
     *
     * @param userId id of the customer or stylist
     * @param day    the day to look at
     * @return that day's appointments for the user
     */
    public List<Appointment> getAppointmentsOn(int userId, LocalDate day){
        return getAppointmentsForUser(userId).stream()
                .filter(a -> a.getStatus() != Appointment.Status.CANCELLED)
                .filter(a -> a.getDateTime().toLocalDate().equals(day))
                .sorted(Comparator.comparing(Appointment::getDateTime))
                .toList();
    }

    /**
     * Counts a user's non-cancelled appointments in a month.
     *
     * @param userId id of the customer or stylist
     * @param month  the month to count
     * @return the number of appointments
     */
    public int countInMonth(int userId, YearMonth month){
        return (int) getAppointmentsForUser(userId).stream()
                .filter(a -> a.getStatus() != Appointment.Status.CANCELLED)
                .filter(a -> YearMonth.from(a.getDateTime()).equals(month))
                .count();
    }

    /**
     * Totals the price of completed appointments per stylist between two days (inclusive).
     *
     * @param from first day of the range
     * @param to   last day of the range
     * @return stylist name to revenue, sorted by name
     */
    public Map<String, Double> revenueByStylist(LocalDate from, LocalDate to){
        Map<String, Double> totals = new TreeMap<>();
        for (Appointment a : appointments.values()) {
            LocalDate day = a.getDateTime().toLocalDate();
            if (a.getStatus() != Appointment.Status.COMPLETED || day.isBefore(from) || day.isAfter(to)) continue;
            String name = a.getStylist() != null ? a.getStylist().getName() : "(removed stylist)";
            totals.merge(name, a.getPrice(), Double::sum);
        }
        return totals;
    }

    /**
     * Adds an appointment that already has an id (for example, one loaded from the database).
     * Later ids continue after the highest id seen.
     *
     * @param a the appointment to add
     */
    public void restore(Appointment a){
        appointments.put(a.getId(), a);
        nextId = Math.max(nextId, a.getId() + 1);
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
