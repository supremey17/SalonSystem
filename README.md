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
12. [Team retrospective](#12-team-retrospective)
13. [Personal reflections and AI tool usage](#13-personal-reflections-and-ai-tool-usage)
14. [Lab 9 deliverables checklist](#14-lab-9-deliverables-checklist)

---

## 1. Description and metaphor

**Description.** SalonSystem manages appointments at a hypothetical hair salon, *Shear Elegance Salon*. There are three user roles: **admin**, **stylist**, and **customer**. Customers book, change, and cancel appointments with a stylist. Stylists see their schedule. Admins manage user accounts and can see everything.
**Scope of this release.** The current build is a console application. It implements user management and the full appointment life cycle (create, modify, cancel, list), and it saves users to a CSV file. Login with password and 2FA, the role-based dashboards, reward points, and a real database are designed in this portfolio (sections 2, 3, and 6). They are marked **(planned)** where they appear.

---

## 2. High-level requirements

### 2.1 Actors
| Actor | Description |
|---|---|
| Customer | A salon client who books and manages their own appointments. |
| Stylist | An employee who performs services and works through a daily schedule. |
| Admin | Salon manager who maintains users and oversees all appointments. |
| Email/SMS service (planned) | External system that delivers the 2FA one-time code. |

### 2.2 Use cases
| ID | Use case | Actor(s) | Summary |
|---|---|---|---|
| UC1 | Log in (planned) | All | Enter username and password, then a one-time 2FA code. |
| UC2 | View dashboard (planned) | All | See information and actions for the user's role. |
| UC3 | Create user | Admin | Add a customer or stylist (name, email, phone, specialty). |
| UC4 | Update user | Admin | Change a user's name, email, or phone. |
| UC5 | Remove user | Admin | Delete a user account. |
| UC6 | List users | Admin | View all users and their roles. |
| UC7 | Book appointment | Customer, Admin | Choose a stylist, date/time, and price/service. |
| UC8 | Modify appointment | Customer, Admin | Change the stylist, date/time, or price of a scheduled appointment. |
| UC9 | Cancel appointment | Customer, Admin | Mark an upcoming appointment as cancelled. |
| UC10 | View my appointments | Customer, Stylist | List every appointment the user is part of. |
| UC11 | List all appointments | Admin | View the full appointment book. |
| UC12 | View reward points (planned) | Customer | See points earned from completed appointments. |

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
- As a **customer**, I want to earn reward points for kept appointments, so that I am rewarded for being loyal. *(planned)*
- As a **stylist**, I want to see today's appointments, so that I can plan my day.
- As a **stylist**, I want to see my total appointments for the month, so that I can track my workload and pay. *(planned)*
- As an **admin**, I want to add, update, and remove users, so that the staff and client list stays correct.
- As an **admin**, I want to see every appointment, so that I can resolve scheduling problems.
- As **any user**, I want to log in with a password and a 2FA code, so that my account is protected. *(planned)*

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
| FR7 | Users shall be saved to `users.csv` on exit and loaded on startup. | Done |
| FR8 | An appointment shall have an id, date/time, customer, stylist, price, and status (`SCHEDULED`, `CANCELLED`, `COMPLETED`). | Done |
| FR9 | Creating an appointment shall require a customer, a stylist, a date/time, and a price ≥ 0. | Done |
| FR10 | The customer id must belong to a Customer and the stylist id to a Stylist. | Done |
| FR11 | Modifying an appointment shall change only the given fields; a cancelled appointment cannot be modified. | Done |
| FR12 | Cancelling shall set the status to `CANCELLED`; cancelling twice is an error. Cancelled appointments stay in the history. | Done |
| FR13 | A user shall be able to list every appointment they are part of (as customer or stylist). | Done |
| FR14 | Users shall log in with a username and password, followed by a 6-digit one-time 2FA code. | Planned |
| FR15 | After login, each role shall see its own dashboard (see section 6). | Planned |
| FR16 | A customer shall earn 1 reward point for each `COMPLETED` appointment. | Planned |
| FR17 | A stylist dashboard shall show today's appointments and the monthly total. | Planned |
| FR18 | Users and appointments shall be stored in database tables. | Planned |

### 3.2 Non-functional requirements
| ID | Requirement |
|---|---|
| NFR1 | Java 21, built with Maven, runs on any OS with a JDK. |
| NFR2 | Invalid input never crashes the program; it prints an error and returns to the menu. |
| NFR3 | Business rules are covered by JUnit 5 tests; line coverage target ≥ 80%. |
| NFR4 | All public classes and methods have Javadoc comments. |
| NFR5 | Passwords shall be stored hashed, never in plain text. *(planned)* |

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
| Save users to and load users from CSV | User |

| **AppointmentService** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Create, find, modify, cancel, remove appointments | Appointment |
| Enforce rules (valid price, no changes after cancel) | Appointment |
| Find all appointments for a user | Appointment, User |

| **UserController** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Read user commands from the console and print results | UserService, AppointmentService |

| **AppointmentController** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Read appointment commands, parse dates/prices, print results | AppointmentService, UserService |

| **Main** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Load users, show the menu, route choices, save on exit | UserController, AppointmentController, UserService |

### 4.1 CRC cards for planned classes

These classes back the **(planned)** items in sections 2 and 3 (login + 2FA, dashboards, reward points). They aren't implemented in this release; they're here so the next lab can build directly from them instead of redesigning from scratch.

| **AuthenticationService** *(FR14)* | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Registers a new account; checks that the username is unique | User, UserService |
| Hashes and verifies passwords | User |
| Logs a user in; starts 2FA if enabled | UserService, TwoFactorAuth, Session |
| Starts and completes a password reset | PasswordResetToken, NotificationService |
| Logs a user out | Session |

| **TwoFactorAuth** *(FR14)* | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Generates a one-time code | User |
| Sends the code to the user | NotificationService |
| Verifies the code and its expiration | AuthenticationService |
| Limits failed attempts | — |

| **PasswordResetToken** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Knows its token value, owner, and expiration time | User |
| Knows whether it has been used | — |
| Validates itself (not expired, not used) | AuthenticationService |

| **NotificationService** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Sends 2FA codes by email/SMS | TwoFactorAuth |
| Sends password-reset links | AuthenticationService |
| Sends registration confirmations | AuthenticationService |

| **Session** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Knows the logged-in user and login time | User |
| Knows whether it is still valid or has timed out | — |
| Routes the user to the dashboard for their role | Dashboard |

| **Dashboard** *(FR15)* | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Shows the logged-in user the information and actions for their role | Session, UserService, AppointmentService |

| **Admin: Revenue dashboard** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Admin asks for a date range | AdminServices |
| System totals completed-appointment revenue by stylist for that range | AppointmentService, UserService |

| **Admin: Business expenses** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Admin asks for a date range and, optionally, a category | AdminServices |
| System totals expenses by category and overall for that range | AdminServices |

| **Admin: Respond to complaint** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Admin reviews a submitted complaint and its appointment details | AdminServices |
| Admin writes a response; system saves it and notifies the customer | AdminServices, NotificationService |

| **Admin: Add / remove stylist or service** | |
|---|---|
| **Responsibilities** | **Collaborators** |
| Admin adds a new service to the public service list | AdminServices |
| Admin removes a stylist, after the system confirms no upcoming appointments remain | AdminServices, AppointmentService |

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
        +saveToFile(String path)
        +loadFromFile(String path)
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
    Main --> UserController
    Main --> AppointmentController
```

---

## 6. GUI mock-ups

The shipped build uses a console menu (see [Program output](#program-output)). These are the planned screens for the graphical version.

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
    P1((1. Authenticate<br/>planned))
    P2((2. Manage users))
    P3((3. Manage appointments))
    P4((4. Report schedules))
    D1[(D1 Users<br/>users.csv)]
    D2[(D2 Appointments)]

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
- **End-to-end test** (`MainTest`) runs every menu option and checks that users are saved and loaded between runs.
- **Coverage** measured with JaCoCo (`mvn test` writes the report to `main/target/site/jacoco/index.html`).

**Entry criteria:** code compiles. **Exit criteria:** all tests pass and coverage is at least 80%.

**Test cases**

| Area | Test class | What is tested | Req. |
|---|---|---|---|
| Models | `UserTest` | Setters update fields; `getRole()` returns the subclass name; stylist specialty can change | FR1, FR4 |
| Models | `AppointmentTest` | New appointment is `SCHEDULED`; `involvesUser` for customer and stylist; null customer/stylist handled | FR8, FR13 |
| User service | `UserServiceTest` (services + models packages, 33 tests) | Ids are sequential and never reused; blank name/email rejected; phone optional; failed create stores nothing; update changes only given fields; unknown id throws; remove twice throws; returned list is a copy | FR2–FR6 |
| Appointment service | `AppointmentServiceTest` (18 tests) | Create assigns id and schedules; null customer/stylist/date and negative price rejected; zero price allowed; modify changes only given fields; modify a cancelled appointment throws; cancel twice throws; completed can still be cancelled; remove unknown id throws | FR8–FR13 |
| Controllers | `UserControllerTest` (9 tests) | Create customer/stylist; invalid type rejected; update name; remove; unknown id error; empty list message; show a user's appointments | FR3–FR6, FR13 |
| Controllers | `AppointmentControllerTest` (7 tests) | Book; non-customer id rejected; bad date format rejected; cancel; modify price only; list empty and non-empty | FR9–FR12 |
| End to end | `MainTest` (4 tests) | Every menu option runs; users saved on exit and loaded on next start; warning when the file can't be read or written | FR7, NFR2 |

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
- **Services** (`UserService`, `AppointmentService`) hold the rules and the storage. Rules like "you can't modify a cancelled appointment" need to look at stored data, which a single model can't see. Storage is an in-memory `Map` plus a `nextId` counter, so the service always hands out unique ids. Moving to a database later means changing only this layer.
- **Controllers** (`UserController`, `AppointmentController`) only read input and print output. Keeping rules out of them means every rule can be tested with JUnit without a console.
- Errors are reported by throwing `IllegalArgumentException`, which the controllers catch and print.
- A cancelled appointment stays in the list with status `CANCELLED`, so it still shows up in the history.

---

## 11. How to build and run

Prerequisites: JDK 21 and Maven (NFR1).

```bash
git clone https://github.com/supremey17/SalonSystem.git
cd SalonSystem/main
```

**Build and run the tests** (this also regenerates the JaCoCo coverage report used in section 9.2):

```bash
mvn test
# coverage report: target/site/jacoco/index.html
```

**Run the console app:**

```bash
mvn compile exec:java -Dexec.mainClass="edu.secourse.salonapp.Main"
```

> If `exec:java` isn't wired up in `pom.xml`, build and run it directly instead:
> ```bash
> mvn package
> java -cp target/classes edu.secourse.salonapp.Main
> ```

On exit, the app writes the in-memory users to `users.csv` in the working directory (FR7); the next run loads from the same file.

---

## 12. Team retrospective

**Template used:** [Atlassian Team Playbook — Retrospective Play](https://www.atlassian.com/team-playbook/plays/retrospective)

| | |
|---|---|
| **Date** | 09 Dec 2026 |
| **Team** | Frostware |
| **Participants** | Williams Lopez Castro, Arber Buzhala, Muamer Obradovic, Saul Villa |

| ▶️ Start doing | 🛑 Stop doing | 🙌 Keep doing |
|---|---|---|
| Split assignments for lab evenly | Working on lab last minute before due date | Ask teammates for assistance |
| Communicate more during the week | Leaving most of the communication during class | Helping each other |
| Use Jira to distribute work more evenly and efficiently | No clear plan when dividing the work in the lab | Using GitHub to showcase work |
| Have a group where we share our progress in the lab | | Have confirmation from other members before merging to main |

**Action items:**
- [ ] Write the test coverage before building the classes in the project (test-first / TDD, rather than after)

---

## 13. Personal reflections and AI tool usage

### 13.1 Personal self-reflection

*Each team member answers these individually, in their own words.*

1. **Are you happy with your contribution to this project? Why or why not?**
   Saul: I am happy with the contribution to this project. I felt like i was able to connect to mostly everyone to get the task completed. We bounced ideas between each other and help solve problems that arose. 
2. **What was easy for you because you had the technical skills needed?**
   Saul: I felt like I was able to navigate GitHub fairly well and provide support to others when necessary. 
3. **What was difficult for you? What was the reason?**
   Saul: The test cast and completing test coverage was rather difficult. I couldn't quite come up with test cases or provide line coverage. 
4. **Were you fully present for this project?**
   Saul: I would say i was present for a majority of the project. I helped provide deadlines, distribute work, and create the GitHub Repository. 

### 13.2 AI tool usage

Full session-by-session log: [`ai-disclosure.md`](ai-disclosure.md).

Summary: Claude Code was used in a Q&A / code-walkthrough capacity on the already-written codebase — explaining `UserService.removeUser`'s use of `Map.remove`, the `Appointment.Status` enum and why a private field backs a public enum type, and the structure/naming conventions (`methodUnderTest + behaviorBeingAsserted`) shared across the six JUnit test classes. No files were changed by Claude Code in the logged session; a proposed test-deduplication refactor was discussed and explicitly declined by the team ("dont change them").

---

## 14. Lab 9 deliverables checklist

| Done | Pts | Item |
|---|---|---|
| ☐ | 20 | Link to the private GitHub repo with the completed code, tests, and documentation → https://github.com/supremey17/SalonSystem |
| ☐ | 15 | Link to your personal branch where your work was completed → _TBD (add your branch URL)_ |
| ☐ | 5 | Add the instructor as collaborator to your GitHub repository for this assignment |
| ☐ | 5 | Link to the generated `javadoc` HTML (included in the repo at [`main/src/Javadoc/`](main/src/Javadoc/) or attached as a zip to the Brightspace submission) |
| ☑ | 15 | Printout/screen cap of the results of all tests (section 9.2) |
| ☑ | 15 | Test coverage (screen cap) (section 9.2) |
| ☑ | 5 | Team retrospective (section 12) |
| ☐ | 5 | Personal self-reflection (section 13.1) |
| ☐ | 15 | Report on use of AI tools → [`ai-disclosure.md`](ai-disclosure.md) (section 13.2) |

**100 pts total.** Checked items are already satisfied by this README; the rest need either a one-time repo action (collaborator, branch link, Javadoc link) or content only you/the team can still supply (your personal self-reflection answers; the AI-tool report just needs linking/zipping into the Brightspace submission).

---
