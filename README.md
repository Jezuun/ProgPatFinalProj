# Conference Management System

A desktop application for managing conferences, users, registrations, and wait lists.

Java 17, Maven, JavaFX, SQLite JDBC, and JUnit 5.

## Deliverable 2

JavaFX desktop app built on top of the Deliverable 1 database layer, using MVC
(models + DAOs, FXML views, JavaFX controllers) with a service layer for business rules.

### How to run
- Requirements: JDK 17 or newer, and internet access on the first build
- IntelliJ: Maven panel → Plugins → javafx → javafx:run
- Command line: `mvn clean javafx:run`
- Tests: `mvn clean test`

The database (`conference.db`) is created and seeded automatically on first run.
Delete it to reset the data.

### Test accounts
| Role | Email | Password |
|---|---|---|
| Admin | admin@conference.com | admin123 |
| Participant | lebron@example.com | password1 |
| Participant | chen@example.com | password1 |
| Participant | rikachy@example.com | password1 |
| Participant | micky@example.com | password1 |

### Features
- Login and participant sign-up (validated input, unique emails, SHA-256 password hashing)
- Admin: create, view, update and delete conferences
- Admin reports: Conference Overview, Conference Participants, Waiting List,
  Participant Registrations, Conference Occupancy, Unregistered Conferences
- Participant: view conferences, register or join the waiting list, view and
  cancel registrations and waiting-list entries, edit profile
- Automatic waiting-list promotion (FIFO) when a seat opens

### Business rules
- Registration is refused if it overlaps a conference the participant is confirmed for
- Waiting-list candidates with a time conflict are skipped and stay on the list
- Raising capacity promotes from the waiting list
- Capacity cannot go below the number of confirmed participants
- Only administrators can create, update or delete conferences
- Register, cancel and promotion each run in one database transaction

### Design patterns
- Factory (Creational): `DashboardFactory` picks the dashboard for the user's role
- Strategy (Behavioural): `PromotionPolicy` / `NoConflictPolicy` decide who can be promoted from the waiting list

### Languages
English (Canada) and French (Canada). The language button shows the current language
(English or Français); click it to switch.

### Project layout
- `src/main/java/com/conference`: models, DAOs, services, database, language switching, validation
- `src/main/java/Admin`, `src/main/java/Participant`: controllers
- `src/main/resources`: FXML screens, SQL scripts, language files
- `src/test/java`: JUnit tests
