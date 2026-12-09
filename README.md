# SalonSystem

## Appointment vs. AppointmentService

The app uses three layers: **model** (data), **service** (rules + storage), **controller** (console input/output).
`Appointment` is the model, and `AppointmentService` is the service. Keep each class to its own job.

### `models/Appointment.java` — the data

What goes in:

| Field | Type | Why |
|-------|------|-----|
| `id` | `final int` | Unique id. Set by the service and never changed. |
| `customerId` | `final int` | Who booked it. A booking never moves to a different customer. |
| `stylistId` | `int` | Who does the work. Not final, because "modify appointment" can switch the stylist. |
| `dateTime` | `LocalDateTime` | When it happens. Using a real date type makes sorting and comparing easy and rejects bad dates. |
| `serviceType` | `String` | The service, e.g. "Haircut" or "Color". |
| `cancelled` | `boolean` | A cancelled appointment stays in the list but is flagged, so it still shows up in the history. |

Methods: a constructor, getters, setters **only** for the fields that can change (`stylistId`, `dateTime`, `serviceType`), a `cancel()` method, and `toString()`.

**Why so little:** a model holds data and nothing else. It does no validation, does not know about other users, does not print anything, and has no list of appointments.
This keeps it simple to create in tests, and every service and controller can share it.
We store **ids** instead of `Customer`/`Stylist` objects, which is the same thing a database foreign key does. As a result, removing a user doesn't leave a stale object inside the appointment.

### `services/AppointmentService.java` — the rules and the storage

What goes in:

- `Map<Integer, Appointment> appointments` + `int nextId`. This is in-memory storage, since we have no database. The service hands out ids so they are always unique.
- A `UserService` reference, passed into the constructor. The service uses it to check that a customer id really is a `Customer` and a stylist id really is a `Stylist`.
- One method per feature in the spec:

| Feature | Method |
|---------|--------|
| Create an appointment | `createAppointment(customerId, stylistId, dateTime, serviceType)` |
| Get all appointments for a user | `getAppointmentsForUser(userId)`: matches the user as either customer or stylist |
| Cancel an appointment | `cancelAppointment(id)`: marks it cancelled and throws if it is already cancelled |
| Modify an appointment | `modifyAppointment(id, stylistId, dateTime, serviceType)`: a null argument leaves that field unchanged, and a cancelled appointment can't be modified |
| Remove a user | `removeUser(userId)`: removes the user through `UserService`, then cancels their appointments |
| Helpers | `getAppointment(id)`, `getAllAppointments()` |

Errors are reported by throwing `IllegalArgumentException("message")`.

**Why the logic lives here and not in the model or controller:**
- Rules like "the stylist must exist" or "you can't modify a cancelled appointment" need to look at **other** data, such as the user list. A single `Appointment` can't see that data, but the service can.
- The controller only reads input and prints output. Keeping the rules out of it means we can test every rule with JUnit (`assertThrows`) without typing anything into a console.
- With storage in one place, there is only one place to change later if we add a database.
- ## Test results
![All tests passing](main/src/main/java/edu/secourse/salonapp/picture/Test1.png)
![All tests passing](main/src/main/java/edu/secourse/salonapp/picture/Test2.png)
![All tests passing](main/src/main/java/edu/secourse/salonapp/picture/Test3.png)
![All tests passing](main/src/main/java/edu/secourse/salonapp/picture/CoverageTest.png)
## Program output
![Main program output](main/src/main/java/edu/secourse/salonapp/picture/MainOutput.png)
