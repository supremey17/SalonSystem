package edu.secourse.salonapp.models;

/**
 * An employee who performs services for {@link Customer} at booked appointments in the salon.
 */
public class Stylist extends User{
    private String specialty;

    /**
     *Creates a new Stylist.
     *
     * @param id        unique identifier assigned by the UserService
     * @param name      full name of the Stylist
     * @param email     contact email of the Stylist
     * @param phone     contact phone number of the Stylist
     * @param specialty the Stylist's area of specialty (Such as "Color" or "Cuts")
     */
    public Stylist(int id, String name, String email, String phone, String specialty){
        super(id, name, email, phone);
        this.specialty = specialty;
    }

    /** @return the Stylist's area of specialty */
    public String getSpecialty(){
        return specialty;
    }

    /** @param newSpecialty the new area of specialty */
    public void setSpecialty(String newSpecialty){
        this.specialty = newSpecialty;
    }

    @Override
    public String toString(){
        return super.toString() + " | Specialty: " + specialty;
    }
}
