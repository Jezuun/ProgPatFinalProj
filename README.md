# Conference Management System — Deliverable 1

A database and JDBC foundation for managing conference users, conferences, registrations, and wait lists.

Java 17, Maven, and SQLite JDBC.

## Deliverable 2

JavaFX desktop app built on top of the Deliverable 1 database layer, using MVC
(models + DAOs, FXML views, JavaFX controllers).

### How to run
- IntelliJ: Maven panel → Plugins → javafx → javafx:run
- Command line: `mvn clean javafx:run`
- Tests: `mvn test`

The database (`conference.db`) is created and seeded automatically on first run.
Delete it to reset the data.

### Test accounts
| Role | Email | Password |
|---|---|---|
| Admin | admin@conference.com | admin123 |
| Participant | lebron@example.com | password1 |

### Features
- Login and participant sign-up (validated input, unique emails, SHA-256 password hashing)
- Admin: create, view and update conferences
- Admin reports: Conference Overview, Conference Participants, Waiting List,
  Participant Registrations, Conference Occupancy, Unregistered Conferences
- Participant: view conferences, register or join the waiting list, view and
  cancel registrations and waiting-list entries, edit profile
- Automatic waiting-list promotion (FIFO) when a confirmed registration is cancelled

### Design patterns
- Factory (Creational): `DashboardFactory` picks the dashboard for the user's role