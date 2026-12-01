package edu.secourse.salonapp.services;

import edu.secourse.salonapp.models.Admin;
import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;
import edu.secourse.salonapp.models.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for creating, reading, updating, and removing {@link User}s.
 * Users are kept in memory; there is no database backing this service.
 */
public class UserService {
    private final Map<Integer, User> users = new LinkedHashMap<>();
    private int nextId = 1;

    /**
     * Creates and stores a new {@link Customer}.
     *
     * @param name  full name, required
     * @param email contact email, required
     * @param phone contact phone number
     * @return the created customer
     * @throws IllegalArgumentException if name or email is blank
     */
    public Customer createCustomer(String name, String email, String phone){
        validate(name, email);
        Customer c = new Customer(nextId++, name, email, phone);
        users.put(c.getId(), c);
        return c;
    }

    /**
     * Creates and stores a new {@link Stylist}.
     *
     * @param name      full name, required
     * @param email     contact email, required
     * @param phone     contact phone number
     * @param specialty the stylist's area of specialty
     * @return the created stylist
     * @throws IllegalArgumentException if name or email is blank
     */
    public Stylist createStylist(String name, String email, String phone, String specialty){
        validate(name, email);
        Stylist s = new Stylist(nextId++, name, email, phone, specialty);
        users.put(s.getId(), s);
        return s;
    }

    /**
     * Looks up a user by id.
     *
     * @param id the user id
     * @return the matching user
     * @throws IllegalArgumentException if no user has that id
     */
    public User getUser(int id){
        User u = users.get(id);
        if(u == null) throw new IllegalArgumentException("No user with id: " + id);
        return u;
    }

    /** @return every user currently known to the service */
    public List<User> getAllUsers(){
        return new ArrayList<>(users.values());
    }

    /**
     * Updates the mutable details of a user. Any argument that is null or
     * blank leaves the corresponding field unchanged.
     *
     * @param id    id of the user to update
     * @param name  new name, or null/blank to leave unchanged
     * @param email new email, or null/blank to leave unchanged
     * @param phone new phone, or null/blank to leave unchanged
     * @return the updated user
     * @throws IllegalArgumentException if no user has that id
     */
    public User updateUser(int id, String name, String email, String phone){
        User u = getUser(id);
        if (!isBlank(name)) u.setName(name);
        if (!isBlank(email)) u.setEmail(email);
        if (!isBlank(phone)) u.setPhone(phone);
        return u;
    }

    /**
     * Removes a user by id.
     *
     * @param id id of the user to remove
     * @throws IllegalArgumentException if no user has that id
     */
    public void removeUser(int id){
        if (users.remove(id) == null) throw new IllegalArgumentException("No user with id: " + id);
    }

    private void validate(String name, String email){
        if(isBlank(name)) throw new IllegalArgumentException("Name is required");
        if(isBlank(email)) throw new IllegalArgumentException("Email is required");
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /**
     * Writes every known user to a CSV file, one user per line, overwriting
     * any existing file at that path.
     *
     * @param path path of the file to write
     * @throws IOException if the file cannot be written
     */
    public void saveToFile(String path) throws IOException {
        List<String> lines = new ArrayList<>();
        for (User u : users.values()) {
            lines.add(toCsvLine(u));
        }
        Files.write(Path.of(path), lines, StandardCharsets.UTF_8);
    }

    /**
     * Replaces the current users with those read from a CSV file previously
     * written by {@link #saveToFile(String)}. If the file does not exist,
     * the current users are left untouched.
     *
     * @param path path of the file to read
     * @throws IOException if the file exists but cannot be read
     */
    public void loadFromFile(String path) throws IOException {
        Path p = Path.of(path);
        if (!Files.exists(p)) return;

        users.clear();
        int maxId = 0;
        for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            User u = fromCsvLine(line);
            users.put(u.getId(), u);
            maxId = Math.max(maxId, u.getId());
        }
        nextId = maxId + 1;
    }

    private static String toCsvLine(User u) {
        String specialty = (u instanceof Stylist s) ? s.getSpecialty() : "";
        return String.join(",",
                escapeCsv(String.valueOf(u.getId())),
                escapeCsv(u.getRole()),
                escapeCsv(u.getName()),
                escapeCsv(u.getEmail()),
                escapeCsv(u.getPhone()),
                escapeCsv(specialty));
    }

    private static User fromCsvLine(String line) {
        List<String> fields = splitCsvLine(line);
        int id = Integer.parseInt(fields.get(0));
        String role = fields.get(1);
        String name = fields.get(2);
        String email = fields.get(3);
        String phone = fields.get(4);
        String specialty = fields.size() > 5 ? fields.get(5) : "";

        return switch (role) {
            case "Stylist" -> new Stylist(id, name, email, phone, specialty);
            case "Admin" -> new Admin(id, name, email, phone);
            default -> new Customer(id, name, email, phone);
        };
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static List<String> splitCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        fields.add(field.toString());
        return fields;
    }
}
