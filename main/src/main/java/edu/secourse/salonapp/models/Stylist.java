package edu.secourse.salonapp.models;

/**
 * A salon employee who performs services for customers at booked appointments.
 */
public class Stylist extends User {
    private String specialty;

    /**
     * Creates a new stylist.
     *
     * @param id        unique identifier assigned by the owning service
     * @param name      full name
     * @param email     contact email
     * @param phone     contact phone number
     * @param specialty the stylist's area of specialty, e.g. "Color" or "Cuts"
     */
    public Stylist(int id, String name, String email, String phone, String specialty) {
        super(id, name, email, phone);
        this.specialty = specialty;
    }

    /** @return the stylist's area of specialty */
    public String getSpecialty() {
        return specialty;
    }

    /** @param specialty the new area of specialty */
    public void setSpecialty(String specialty) {
        this.specialty= specialty;
    }

    @Override
    public String toString(){
        return super.toString() + " | specialty: " + specialty;
    }
}
