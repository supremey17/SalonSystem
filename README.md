# SalonSystem: Appointment Manager for *Shear Elegance Salon*

**Team Project Portfolio**

| |                                           |
|---|-------------------------------------------|
| **Authors** | Saul Villa, Arber Buzhala, Muame, Williams |
| **Team leader(s)** | Williams, Saul                            |
| **Course** | Software Engineering, Fall 2026           |
| **Repository** | https://github.com/supremey17/SalonSystem |

---

## Contents
1. [Description and metaphor](#1-description-and-metaphor)
2. [High-level requirements](#2-high-level-requirements)
3. [Detailed requirements](#3-detailed-requirements)
4. [CRC cards](#4-crc-cards)
5. [UML class diagram](#5-uml-class-diagram)
6. [GUI mock-ups](#6-gui-mock-ups)
7. [Data-flow diagrams](#7-data-flow-diagrams)
8. [Code documentation (Javadoc)](#8-code-documentation-javadoc)
9. [Testing documentation](#9-testing-documentation)
10. [Design notes](#10-design-notes)
11. [How to build and run](#11-how-to-build-and-run)

---

## 1. Description and metaphor

**Description.** SalonSystem manages appointments at a hypothetical hair salon, *Shear Elegance Salon*. There are three user roles: **admin**, **stylist**, and **customer**. Customers book, change, and cancel appointments with a stylist. Stylists see their schedule. Admins manage user accounts and can see everything.

**Metaphor: the salon's front desk.** The system stands in for the receptionist's appointment book. The *book* holds the pages (the `AppointmentService`), the *client card box* holds everyone's contact details (the `UserService`), and the *receptionist* (the controllers) takes requests at the counter and writes them into the book. Customers only see their own pages, stylists see their own column of the day, and the manager (admin) can flip through the whole book.

**Scope of this release.** The current build is a console application. It implements login with a hashed password and a 6-digit 2FA code, a dashboard for each role, user management, the full appointment life cycle (create, modify, cancel, complete, list), reward points, a stylist schedule with monthly totals, an admin revenue report, and storage of users and appointments in an H2 database. The graphical screens in section 6 are still a design: the dashboards they show are built as console screens. Email/SMS delivery of the 2FA code is simulated by printing the message to the console.

---

## 2. High-level requirements

### 2.1 Actors
| Actor | Description |
|---|---|
| Customer | A salon client who books and manages their own appointments. |
| Stylist | An employee who performs services and works through a daily schedule. |
| Admin | Salon manager who maintains users and oversees all appointments. |
| Email/SMS service (simulated) | External system that delivers the 2FA one-time code. This release prints the message to the console instead of sending it. |

### 2.2 Use cases
| ID | Use case | Actor(s) | Summary |
|---|---|---|---|
| UC1 | Log in | All | Enter username and password, then a one-time 2FA code. |
| UC2 | View dashboard | All | See information and actions for the user's role. |
| UC3 | Create user | Admin | Add a customer or stylist (name, email, phone, specialty). |
| UC4 | Update user | Admin | Change a user's name, email, or phone. |
| UC5 | Remove user | Admin | Delete a user account. |
| UC6 | List users | Admin | View all users and their roles. |
| UC7 | Book appointment | Customer, Admin | Choose a stylist, date/time, and price/service. |
| UC8 | Modify appointment | Customer, Admin | Change the stylist, date/time, or price of a scheduled appointment. |
| UC9 | Cancel appointment | Customer, Admin | Mark an upcoming appointment as cancelled. |
| UC10 | View my appointments | Customer, Stylist | List every appointment the user is part of. |
| UC11 | List all appointments | Admin | View the full appointment book. |
| UC12 | View reward points | Customer | See points earned from completed appointments. |

**Example use case: UC7 Book appointment**
- **Primary actor:** Customer
- **Precondition:** The customer and the chosen stylist exist in the system.
- **Main flow:** 1) Customer selects "Create appointment". 2) The system asks for customer id, stylist id, date/time (`yyyy-MM-dd HH:mm`), and price. 3) The system checks that the ids belong to a Customer and a Stylist, and that the date and price are valid. 4) The system stores the appointment with status `SCHEDULED` and shows its id.
- **Alternate flows:** 3a) Unknown id or wrong role: show an error, nothing is stored. 3b) Bad date format or negative price: show an error, nothing is stored.
- **Postcondition:** A new appointment appears in both the customer's and the stylist's lists.

### 2.3 User stories
- As a **customer**, I want to book an appointment with a stylist I choose, so that I get a time that works for me.
- As a **customer**, I want to cancel an upcoming appointment, so that the slot is freed if I can't come.
- As a **customer**, I want to see my last and upcoming appointments, so that I know when to come in.
- As a **customer**, I want to earn reward points for kept appointments, so that I am rewarded for being loyal.
- As a **stylist**, I want to see today's appointments, so that I can plan my day.
- As a **stylist**, I want to see my total appointments for the month, so that I can track my workload and pay.
- As an **admin**, I want to add, update, and remove users, so that the staff and client list stays correct.
- As an **admin**, I want to see every appointment, so that I can resolve scheduling problems.
- As **any user**, I want to log in with a password and a 2FA code, so that my account is protected.

### 2.4 Use case diagram

```mermaid
flowchart LR
    C([Customer])
    S([Stylist])
    A([Admin])
    subgraph SalonSystem
        UC1((Log in + 2FA))
        UC2((View dashboard))
        UC3((Create / update / remove user))
        UC6((List users))
        UC7((Book appointment))
        UC8((Modify appointment))
        UC9((Cancel appointment))
        UC10((View my appointments))
        UC11((List all appointments))
        UC12((View reward points))
    end
    C --- UC1 & UC2 & UC7 & UC8 & UC9 & UC10 & UC12
    S --- UC1 & UC2 & UC10
    A --- UC1 & UC2 & UC3 & UC6 & UC7 & UC8 & UC9 & UC11
```

---

## 3. Detailed requirements

### 3.1 Functional requirements
| ID | Requirement | Status |
|---|---|---|
| FR1 | The system shall support three roles: Admin, Stylist, Customer. | Done |
| FR2 | Every user shall have a unique id assigned by the system; ids are never reused. | Done |
| FR3 | Creating a user shall require a non-blank name and email; phone is optional. | Done |
| FR4 | A stylist shall have a specialty (e.g. "Color", "Cuts"). | Done |
| FR5 | Updating a user shall change only the fields that are given; blank fields are left unchanged. | Done |
| FR6 | Requests for an unknown user id shall show an error and change nothing. | Done |
| FR7 | Users and appointments shall be saved on exit and loaded on startup (see FR18; this replaced `users.csv`). | Done |
| FR8 | An appointment shall have an id, date/time, customer, stylist, price, and status (`SCHEDULED`, `CANCELLED`, `COMPLETED`). | Done |
| FR9 | Creating an appointment shall require a customer, a stylist, a date/time, and a price ≥ 0. | Done |
| FR10 | The customer id must belong to a Customer and the stylist id to a Stylist. | Done |
| FR11 | Modifying an appointment shall change only the given fields; a cancelled appointment cannot be modified. | Done |
| FR12 | Cancelling shall set the status to `CANCELLED`; cancelling twice is an error. Cancelled appointments stay in the history. | Done |
| FR13 | A user shall be able to list every appointment they are part of (as customer or stylist). | Done |
| FR14 | Users shall log in with a username and password, followed by a 6-digit one-time 2FA code. | Done |
| FR15 | After login, each role shall see its own dashboard (see section 6). | Done |
| FR16 | A customer shall earn 1 reward point for each `COMPLETED` appointment. | Done |
| FR17 | A stylist dashboard shall show today's appointments and the monthly total. | Done |
| FR18 | Users and appointments shall be stored in database tables. | Done |
| FR19 | The email (username) shall be unique across all users. | Done |
| FR20 | A wrong 2FA code may be retried twice; after the third wrong code, or after 5 minutes, the user must log in again. | Done |
| FR21 | Customers and stylists may only change appointments they are part of; a stylist or admin marks an appointment `COMPLETED`. | Done |
| FR22 | A user with `SCHEDULED` appointments cannot be removed. | Done |
| FR23 | An admin can total completed-appointment revenue by stylist for a date range. | Done |

### 3.2 Non-functional requirements
| ID | Requirement |
|---|---|
| NFR1 | Java 21, built with Maven, runs on any OS with a JDK. |
| NFR2 | Invalid input never crashes the program; it prints an error and returns to the menu. |
| NFR3 | Business rules are covered by JUnit 5 tests; line coverage target ≥ 80%. |
| NFR4 | All public classes and methods have Javadoc comments. |
| NFR5 | Passwords shall be stored hashed (salted PBKDF2-SHA256), never in plain text. |

---

## 4. CRC cards

| **User** (superclass of Admin, Stylist, Customer) | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Know its id, name, email, phone | — |
| Report its role (class name) | Admin, Stylist, Customer |

| **Customer** / **Admin** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Be a User with the Customer / Admin role | User |

| **Stylist** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Be a User with the Stylist role | User |
| Know its specialty | — |

| **Appointment** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Know its id, date/time, price, status | — |
| Know its customer and stylist | Customer, Stylist |
| Tell whether a given user is part of it | User |

| **UserService** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Create, find, update, remove users; hand out unique ids | Customer, Stylist, Admin |
| Validate required fields | — |
| Find a user by email; keep emails unique | User |

| **AppointmentService** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Create, find, modify, cancel, remove appointments | Appointment |
| Enforce rules (valid price, no changes after cancel) | Appointment |
| Find all appointments for a user | Appointment, User |
| Complete appointments; count reward points; a day's schedule and monthly total; revenue by stylist | Appointment |

| **UserController** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Read user commands from the console and print results | UserService, AppointmentService |

| **AppointmentController** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Read appointment commands, parse dates/prices, print results | AppointmentService, UserService |

| **AuthService** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Hash and verify passwords | User |
| Check email and password, then generate and send a 6-digit code | UserService, User |
| Verify the code, its expiry, and the number of attempts | — |

| **Database** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Create the `users` and `appointments` tables | — |
| Load all rows into the services; save all rows in one transaction | UserService, AppointmentService |

| **SessionController** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Ask for the first admin when none exists | UserService, AuthService |
| Welcome screen: log in with 2FA, register as a customer | AuthService, UserService |
| Show the dashboard for the user's role | UserController, AppointmentController, AppointmentService |

| **Main** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Load from the database, start the session screens, save on exit | Database, SessionController |

---

## 5. UML class diagram

```mermaid
classDiagram
    class User {
        -int id
        -String name
        -String email
        -String phone
        +getId() int
        +getName() String
        +getEmail() String
        +getPhone() String
        -String passwordHash
        +getRole() String
    }
    class Admin
    class Customer
    class Stylist {
        -String specialty
        +getSpecialty() String
        +setSpecialty(String)
    }
    class Appointment {
        -int id
        -LocalDateTime dateTime
        -Double price
        -Status status
        +involvesUser(int userId) boolean
    }
    class Status {
        <<enumeration>>
        SCHEDULED
        CANCELLED
        COMPLETED
    }
    class UserService {
        -Map~Integer,User~ users
        -int nextId
        +createCustomer(name, email, phone) Customer
        +createStylist(name, email, phone, specialty) Stylist
        +getUser(int id) User
        +getAllUsers() List~User~
        +updateUser(id, name, email, phone) User
        +removeUser(int id)
        +createAdmin(name, email, phone) Admin
        +findByEmail(String email) User
        +restore(User u)
    }
    class AppointmentService {
        -Map~Integer,Appointment~ appointments
        -int nextId
        +createAppointment(customer, stylist, dateTime, price) Appointment
        +getAppointment(int id) Appointment
        +getAllAppointments() List~Appointment~
        +getAppointmentsForUser(int userId) List~Appointment~
        +modifyAppointment(id, dateTime, stylist, price) Appointment
        +cancelAppointment(int id) Appointment
        +removeAppointment(int id)
        +completeAppointment(int id) Appointment
        +getRewardPoints(int customerId) int
        +getAppointmentsOn(int userId, LocalDate day) List~Appointment~
        +countInMonth(int userId, YearMonth month) int
        +revenueByStylist(LocalDate from, LocalDate to) Map~String,Double~
        +restore(Appointment a)
    }
    class AuthService {
        +startLogin(email, password) User
        +verifyCode(String code) User
        +hash(String password)$ String
        +verify(String password, String stored)$ boolean
    }
    class Database {
        +load(UserService, AppointmentService)
        +save(UserService, AppointmentService)
    }
    class SessionController {
        +setupAdminIfNeeded()
        +run()
    }
    class UserController {
        +createUser()
        +updateUser()
        +removeUser()
        +listUsers()
        +showAppointmentsForUser()
    }
    class AppointmentController {
        +createAppointment()
        +cancelAppointment()
        +modifyAppointment()
        +listAppointments()
        +completeAppointment(User actor)
        +revenueReport()
    }
    class Main {
        +main(String[] args)
    }

    User <|-- Admin
    User <|-- Customer
    User <|-- Stylist
    Appointment --> "1" Customer
    Appointment --> "1" Stylist
    Appointment --> Status
    UserService "1" o-- "*" User
    AppointmentService "1" o-- "*" Appointment
    UserController --> UserService
    UserController --> AppointmentService
    AppointmentController --> AppointmentService
    AppointmentController --> UserService
    AuthService --> UserService
    Database --> UserService
    Database --> AppointmentService
    SessionController --> AuthService
    SessionController --> UserController
    SessionController --> AppointmentController
    Main --> Database
    Main --> SessionController
```

---

## 6. GUI mock-ups

The shipped build shows these screens as console menus with the same information (login + 2FA, then a customer, stylist, or admin dashboard). The drawings below are the design for a future graphical version.

**Login + 2FA**
```
+------------------------------------------+
|           Shear Elegance Salon           |
|                                          |
|   Username [______________________]      |
|   Password [______________________]      |
|                                          |
|               [  Log in  ]               |
+------------------------------------------+
|   A 6-digit code was sent to j***@...    |
|   Code     [ _ _ _ _ _ _ ]   [ Verify ]  |
+------------------------------------------+
```

**Customer dashboard**
```
+------------------------------------------------------+
| Shear Elegance Salon       Hi, Jane   ★ 12 points [Log out] |
+------------------------------------------------------+
| Last appointment:  Nov 28, 10:00 — Haircut w/ Alex    |
| Upcoming:                                            |
|   Dec 15, 14:30 — Color w/ Sam   [Modify] [Cancel]    |
|                                                      |
|   [ + Book new appointment ]                         |
+------------------------------------------------------+
```

**Stylist dashboard**
```
+------------------------------------------------------+
| Shear Elegance Salon       Alex (Cuts)       [Log out]|
+------------------------------------------------------+
| Today, Dec 11            | This month: 37 appts       |
|  09:00  Jane D.  Haircut |  +----------------------+  |
|  11:30  Mark T.  Trim    |  |  December calendar   |  |
|  15:00  Ana R.   Cut     |  |  (past / future)     |  |
|                          |  +----------------------+  |
+------------------------------------------------------+
```

**Admin dashboard**
```
+------------------------------------------------------+
| Shear Elegance Salon       Admin             [Log out]|
+------------------------------------------------------+
| [Users] [Appointments]                               |
|  ID  Role      Name       Email            Actions    |
|  1   Stylist   Alex       alex@salon.com   [Edit][X]  |
|  2   Customer  Jane D.    jane@mail.com    [Edit][X]  |
|  [ + Add user ]                                      |
+------------------------------------------------------+
```

---

## 7. Data-flow diagrams

### Level 0 (context diagram)
```mermaid
flowchart LR
    C[Customer] -- booking / cancel / modify requests --> P((0. SalonSystem))
    P -- appointment confirmations, history, points --> C
    S[Stylist] -- login, schedule request --> P
    P -- daily schedule, monthly totals --> S
    A[Admin] -- user details, admin commands --> P
    P -- user and appointment reports --> A
```

### Level 1
```mermaid
flowchart LR
    C[Customer]
    S[Stylist]
    A[Admin]
    P1((1. Authenticate))
    P2((2. Manage users))
    P3((3. Manage appointments))
    P4((4. Report schedules))
    D1[(D1 Users<br/>users table)]
    D2[(D2 Appointments<br/>appointments table)]

    C & S & A -- credentials + 2FA code --> P1
    P1 -- read user --> D1
    A -- create / update / remove user --> P2
    P2 -- write user --> D1
    C & A -- book / modify / cancel --> P3
    P3 -- check customer & stylist --> D1
    P3 -- write appointment --> D2
    C & S & A -- request list --> P4
    D2 -- appointments --> P4
    P4 -- appointment list --> C & S & A
```

---

## 8. Code documentation (Javadoc)

Every class and public method has Javadoc comments. The generated HTML is in [`main/src/Javadoc/`](main/src/Javadoc/). Start at [`main/src/Javadoc/index.html`](main/src/Javadoc/index.html). To view it, clone the repository and open `index.html` in a browser.

To regenerate it:
```bash
cd main
javadoc -d src/Javadoc -sourcepath src/main/java -subpackages edu.secourse.salonapp
```

---

## 9. Testing documentation

### 9.1 Test plan

**Objective.** Verify every functional requirement marked *Done* in section 3.1, and keep line coverage at or above 80%.

**Approach.**
- **Unit tests** (JUnit 5) for the models and services. Each business rule gets a passing case and a failing case (`assertThrows`).
- **Controller tests** feed scripted input through a `Scanner` and check the printed output, so no one has to type at a console.
- **Session tests** (`SessionControllerTest`) log in with a fixed 2FA code and drive every dashboard option.
- **End-to-end test** (`MainTest`) starts the app against an in-memory database and checks that data is saved and loaded between runs.
- **Coverage** measured with JaCoCo (`mvn test` writes the report to `main/target/site/jacoco/index.html`).

**Entry criteria:** code compiles. **Exit criteria:** all tests pass and coverage is at least 80%.

**Test cases**

| Area | Test class | What is tested | Req. |
|---|---|---|---|
| Models | `UserTest` | Setters update fields; `getRole()` returns the subclass name; stylist specialty can change | FR1, FR4 |
| Models | `AppointmentTest` | New appointment is `SCHEDULED`; `involvesUser` for customer and stylist; null customer/stylist handled | FR8, FR13 |
| User service | `UserServiceTest` (services + models packages, 33 tests) | Ids are sequential and never reused; blank name/email rejected; phone optional; failed create stores nothing; update changes only given fields; unknown id throws; remove twice throws; returned list is a copy | FR2–FR6 |
| Appointment service | `AppointmentServiceTest` (18 tests) | Create assigns id and schedules; null customer/stylist/date and negative price rejected; zero price allowed; modify changes only given fields; modify a cancelled appointment throws; cancel twice throws; completed can still be cancelled; remove unknown id throws | FR8–FR13 |
| Controllers | `UserControllerTest` (12 tests) | Create customer/stylist/admin; password stored hashed; blank password rejected; invalid type rejected; update name; remove; can't remove a user with scheduled appointments; unknown id error; empty list message; show a user's appointments | FR3–FR6, FR13, FR22, NFR5 |
| Controllers | `AppointmentControllerTest` (7 tests) | Book; non-customer id rejected; bad date format rejected; cancel; modify price only; list empty and non-empty | FR9–FR12 |
| Appointment service | `AppointmentReportsTest` (4 tests) | Only scheduled appointments can be completed; 1 point per completed appointment; stylist's day (sorted, no cancelled) and month count; revenue by stylist in range | FR16, FR17, FR23 |
| Auth | `AuthServiceTest` (8 tests) | Hash is salted and verifies; login with password + code; wrong password/unknown email rejected; no password means no login; 3 wrong codes end the login; expired code rejected; default codes are 6 digits | FR14, FR20, NFR5 |
| Database | `DatabaseTest` (4 tests) | Users, passwords, appointments, and status survive save + load; ids continue after loading; appointment of a removed user loads; bad url throws | FR7, FR18 |
| Session | `SessionControllerTest` (7 tests) | 2FA login; wrong password and too many codes; customer books/modifies/cancels only own appointments; stylist sees today and month and completes; every admin option; register then log in; first-run admin setup | FR14–FR17, FR19, FR21, FR23 |
| End to end | `MainTest` (3 tests) | First run creates the admin and the next run loads it; warning when the database can't be read or written | FR7, FR18, NFR2 |

### 9.2 Test results and code coverage
![All tests passing](main/src/main/java/edu/secourse/salonapp/picture/Test1.png)
![All tests passing](main/src/main/java/edu/secourse/salonapp/picture/Test2.png)
![All tests passing](main/src/main/java/edu/secourse/salonapp/picture/Test3.png)
![Code coverage report](main/src/main/java/edu/secourse/salonapp/picture/CoverageTest.png)

### Program output
![Main program output](main/src/main/java/edu/secourse/salonapp/picture/MainOutput.png)

---

## 10. Design notes

The app uses three layers: **model** (data), **service** (rules and storage), and **controller** (console input/output).

- **Models** (`User`, `Admin`, `Stylist`, `Customer`, `Appointment`) only hold data. They do no validation and print nothing, so they are easy to create in tests.
- **Services** (`UserService`, `AppointmentService`) hold the rules. Rules like "you can't modify a cancelled appointment" need to look at stored data, which a single model can't see. While the app runs, data lives in an in-memory `Map` plus a `nextId` counter, so the service always hands out unique ids.
- **`Database`** loads every row into the services at startup and writes every row back on exit in one transaction (H2, file `main/salon.mv.db`). Rewriting everything is simple and fast enough for one salon.
- **`AuthService`** stores only salted PBKDF2 hashes. The 2FA code is printed as a pretend email; a real email/SMS sender would replace that one line. Reward points are not stored: they are counted from `COMPLETED` appointments, so they can never get out of step.
- **Controllers** (`UserController`, `AppointmentController`, `SessionController`) only read input and print output. Keeping rules out of them means every rule can be tested with JUnit without a console.
- Errors are reported by throwing `IllegalArgumentException`, which the controllers catch and print.
- A cancelled appointment stays in the list with status `CANCELLED`, so it still shows up in the history.

---

## 11. How to build and run

Requirements: JDK 21 and Maven.

```bash
cd main
mvn test                 # run all tests
mvn compile exec:java   # run the app
```

On the first run there is no admin yet, so the app asks you to create one. Log in with that email and password; the 2FA code appears in the console as `[Email to ...] Your Shear Elegance code is ......`. Data is saved to `main/salon.mv.db` on exit. To use a different database file, pass `-Dsalon.db=jdbc:h2:/path/to/file`.
