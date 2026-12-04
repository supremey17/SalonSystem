# AI Use Disclosure — SalonSystem (Lab 9)

This log records specific prompts given to Claude Code and what it did in response, session by session, for the CSC 427 AI-use disclosure requirement.

> Note: this file was previously tracked and was moved/lost from the repo; it is being recreated starting from the current session. Earlier sessions' entries are not reconstructed here.

## Session (2026-12-01)

This session was Q&A / code walkthrough only — no files were changed by Claude.

- **Prompt:** "how does the user get removed..i dont see any code that removes it" (re: `UserService.removeUser`)
  **Response:** Explained that `users` is a `Map<Integer, User>` and `Map.remove(id)` is the built-in removal call — it deletes the entry and returns the removed value (or `null`), which is also how the method detects an unknown id.

- **Prompt:** "can u explain the enum on the appointment class"
  **Response:** Explained `Appointment.Status` (`SCHEDULED`, `CANCELLED`, `COMPLETED`), how the constructor defaults new appointments to `SCHEDULED`, and why an enum is used instead of a `String`/`int` for the status field.

- **Prompt:** "it is public but there are getter and setters"
  **Response:** Clarified the difference between the `Status` *type* being public (so other classes can reference it) versus the `status` *field* on `Appointment` staying private and only reachable through `getStatus()`/`setStatus()`.

- **Prompt:** "ohh..so we made a Status type and then a private field for the class of type Status"
  **Response:** Confirmed this understanding was correct.

- **Prompt:** "the test module look complicated" / "all of them..."
  **Response:** Walked through the structure of all six test classes (`UserTest`, `AppointmentTest`, `UserServiceTest`, `AppointmentServiceTest`, `UserControllerTest`, `AppointmentControllerTest`), describing the shared patterns: `@BeforeEach` setup, `assertThrows` with lambdas for invalid-input cases, and the `Scanner`-input / captured-`System.out` technique used in the controller tests.

- **Prompt:** "can they be made simpler"
  **Response:** Pointed out the one real duplication (the `System.out` capture `@BeforeEach`/`@AfterEach` boilerplate repeated in both controller test classes) and the tradeoff of extracting it to a shared base class, versus leaving it as-is for clarity/grading purposes. No changes made per user's follow-up ("dont change them").

- **Prompt:** "should the methods in the test have the same name as the one in the cclass"
  **Response:** Explained the `methodUnderTest + behaviorBeingAsserted` naming convention already used in the test suite (e.g. `removeUserDeletesTheUser`, `cancelAppointmentThrowsWhenAlreadyCancelled`) and why one method under test maps to multiple differently-named test methods.

- **Prompt:** "can u update the ai disclosure file with all this"
  **Response:** Recreated this file (previously moved/lost) and logged the above exchanges.
