package edu.secourse.salonapp.services;

import edu.secourse.salonapp.models.Admin;
import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;
import edu.secourse.salonapp.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private UserService service;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        service = new UserService();
    }

    @Test
    void createCustomerAssignsIdAndStoresUser() {
        Customer c = service.createCustomer("Ada Lovelace", "ada@example.com", "555-1000");

        assertEquals(1, c.getId());
        assertEquals("Ada Lovelace", c.getName());
        assertEquals(c, service.getUser(c.getId()));
    }

    @Test
    void createCustomerRejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createCustomer("  ", "ada@example.com", "555-1000"));
    }

    @Test
    void createCustomerRejectsBlankEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createCustomer("Ada Lovelace", "", "555-1000"));
    }

    @Test
    void createStylistAssignsIdAndSpecialty() {
        Stylist s = service.createStylist("Vidal", "vidal@example.com", "555-2000", "Color");

        assertEquals(1, s.getId());
        assertEquals("Color", s.getSpecialty());
    }

    @Test
    void getUserThrowsForUnknownId() {
        assertThrows(IllegalArgumentException.class, () -> service.getUser(999));
    }

    @Test
    void getAllUsersReturnsEveryCreatedUser() {
        service.createCustomer("Ada", "ada@example.com", "1");
        service.createStylist("Vidal", "vidal@example.com", "2", "Color");

        List<User> all = service.getAllUsers();

        assertEquals(2, all.size());
    }

    @Test
    void updateUserChangesOnlyProvidedFields() {
        Customer c = service.createCustomer("Ada", "ada@example.com", "555-1000");

        User updated = service.updateUser(c.getId(), "Ada Byron", "", null);

        assertEquals("Ada Byron", updated.getName());
        assertEquals("ada@example.com", updated.getEmail());
        assertEquals("555-1000", updated.getPhone());
    }

    @Test
    void updateUserThrowsForUnknownId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateUser(999, "New Name", null, null));
    }

    @Test
    void removeUserDeletesTheUser() {
        Customer c = service.createCustomer("Ada", "ada@example.com", "555-1000");

        service.removeUser(c.getId());

        assertThrows(IllegalArgumentException.class, () -> service.getUser(c.getId()));
    }

    @Test
    void removeUserThrowsForUnknownId() {
        assertThrows(IllegalArgumentException.class, () -> service.removeUser(999));
    }

    // ---------- saveToFile (covers toCsvLine / escapeCsv) ----------

    @Test
    void saveToFileWritesOneLinePerUser() throws IOException {
        service.createCustomer("Ada", "ada@example.com", "555-1000");
        service.createStylist("Vidal", "vidal@example.com", "555-2000", "Color");
        Path file = tempDir.resolve("users.csv");

        service.saveToFile(file.toString());

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(2, lines.size());
        assertEquals("1,Customer,Ada,ada@example.com,555-1000,", lines.get(0));
        assertEquals("2,Stylist,Vidal,vidal@example.com,555-2000,Color", lines.get(1));
    }

    @Test
    void saveToFileOverwritesExistingFile() throws IOException {
        Path file = tempDir.resolve("users.csv");
        Files.writeString(file, "old,garbage,data\n");
        service.createCustomer("Ada", "ada@example.com", "555-1000");

        service.saveToFile(file.toString());

        assertEquals(1, Files.readAllLines(file).size());
        assertFalse(Files.readString(file).contains("garbage"));
    }

    @Test
    void saveToFileEscapesCommasAndQuotes() throws IOException {
        service.createCustomer("Smith, \"Jr\"", "s@example.com", "555-1000");
        Path file = tempDir.resolve("users.csv");

        service.saveToFile(file.toString());

        assertTrue(Files.readString(file).contains("\"Smith, \"\"Jr\"\"\""));
    }

    // ---------- loadFromFile (covers fromCsvLine / splitCsvLine) ----------

    @Test
    void saveThenLoadRoundTripsUsers() throws IOException {
        service.createCustomer("Ada", "ada@example.com", "555-1000");
        service.createStylist("Vidal", "vidal@example.com", "555-2000", "Color");
        String path = tempDir.resolve("users.csv").toString();
        service.saveToFile(path);

        UserService loaded = new UserService();
        loaded.loadFromFile(path);

        assertEquals(2, loaded.getAllUsers().size());
        assertInstanceOf(Customer.class, loaded.getUser(1));
        assertEquals("Ada", loaded.getUser(1).getName());
        Stylist s = assertInstanceOf(Stylist.class, loaded.getUser(2));
        assertEquals("Color", s.getSpecialty());
        assertEquals("vidal@example.com", s.getEmail());
        assertEquals("555-2000", s.getPhone());
    }

    @Test
    void roundTripPreservesCommasAndQuotes() throws IOException {
        service.createCustomer("Smith, \"Jr\"", "s@example.com", "555-1000");
        String path = tempDir.resolve("users.csv").toString();
        service.saveToFile(path);

        UserService loaded = new UserService();
        loaded.loadFromFile(path);

        assertEquals("Smith, \"Jr\"", loaded.getUser(1).getName());
    }

    @Test
    void loadFromFileSetsNextIdAfterHighestLoadedId() throws IOException {
        Path file = tempDir.resolve("users.csv");
        Files.writeString(file, "5,Customer,Ada,ada@example.com,1,\n9,Customer,Bob,bob@example.com,2,\n");

        service.loadFromFile(file.toString());
        Customer next = service.createCustomer("Cy", "cy@example.com", "3");

        assertEquals(10, next.getId());
    }

    @Test
    void loadFromFileReplacesExistingUsers() throws IOException {
        service.createCustomer("Old", "old@example.com", "1");
        Path file = tempDir.resolve("users.csv");
        Files.writeString(file, "7,Customer,New,new@example.com,2,\n");

        service.loadFromFile(file.toString());

        assertEquals(1, service.getAllUsers().size());
        assertEquals("New", service.getUser(7).getName());
        assertThrows(IllegalArgumentException.class, () -> service.getUser(1));
    }

    @Test
    void loadFromFileMissingFileLeavesUsersUntouched() throws IOException {
        service.createCustomer("Ada", "ada@example.com", "1");

        service.loadFromFile(tempDir.resolve("does-not-exist.csv").toString());

        assertEquals(1, service.getAllUsers().size());
        assertEquals("Ada", service.getUser(1).getName());
    }

    @Test
    void loadFromFileSkipsBlankLines() throws IOException {
        Path file = tempDir.resolve("users.csv");
        Files.writeString(file, "\n1,Customer,Ada,ada@example.com,1,\n   \n2,Customer,Bob,bob@example.com,2,\n");

        service.loadFromFile(file.toString());

        assertEquals(2, service.getAllUsers().size());
    }

    @Test
    void loadFromFileCreatesAdminForAdminRole() throws IOException {
        Path file = tempDir.resolve("users.csv");
        Files.writeString(file, "1,Admin,Root,root@example.com,1,\n");

        service.loadFromFile(file.toString());

        assertInstanceOf(Admin.class, service.getUser(1));
    }

    @Test
    void loadFromFileDefaultsUnknownRoleToCustomer() throws IOException {
        Path file = tempDir.resolve("users.csv");
        Files.writeString(file, "1,Wizard,Merlin,m@example.com,1,\n");

        service.loadFromFile(file.toString());

        assertInstanceOf(Customer.class, service.getUser(1));
    }

    @Test
    void loadFromFileHandlesLineWithoutSpecialtyColumn() throws IOException {
        Path file = tempDir.resolve("users.csv");
        Files.writeString(file, "1,Stylist,Vidal,v@example.com,1\n");

        service.loadFromFile(file.toString());

        Stylist s = assertInstanceOf(Stylist.class, service.getUser(1));
        assertEquals("", s.getSpecialty());
    }

    @Test
    void loadFromFileThrowsOnMalformedId() throws IOException {
        Path file = tempDir.resolve("users.csv");
        Files.writeString(file, "abc,Customer,Ada,ada@example.com,1,\n");

        assertThrows(NumberFormatException.class, () -> service.loadFromFile(file.toString()));
    }
}