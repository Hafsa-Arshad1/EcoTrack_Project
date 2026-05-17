# EcoTrack — Carbon Footprint Calculator and Tracker

A JavaFX desktop application built for the Software Construction and Development course at NUML.
Users can log daily transport, food, and energy activities and track their CO2e footprint.

---

## How to Run

**Requirements:** Java 21, Maven

```bash
mvn javafx:run
```

Or use the provided scripts:
- Windows: `run.cmd`
- PowerShell: `run.ps1`

Default login: **admin / admin**

---

## How to Run Tests

```bash
mvn test
```

Tests are in `src/test/java/`. Results appear in the terminal.
HTML report after running: `target/surefire-reports/index.html`

---

## Project Structure

```
src/main/java/
  app/          - Application entry point (EcoTrackApp.java)
  controller/   - JavaFX screen controllers (Login, Dashboard, Register)
  dao/          - Database access (ActivityDAO, UserDAO)
  service/      - Business logic (CO2Calculator, InsightService)
  model/        - Data classes (Activity, User)
  util/         - Utilities (DBConnection, PasswordUtil, Session, DatabaseInitializer)

src/main/resources/ui/
  Login.fxml, Dashboard.fxml, Register.fxml

src/test/java/
  service/      - CO2CalculatorTest.java  (13 test cases)
  util/         - PasswordUtilTest.java   (5 test cases)
```

---

## Features

- Login and registration with SHA-256 hashed passwords
- Log activities: transport (car/bus/bike), food (beef/chicken/vegetarian), energy (electricity/gas)
- Real-time CO2e preview as you type
- Daily summary: total CO2e, highest category, personalised reduction tip
- Delete selected activity from the table
- Data stored in local SQLite file (ecotrack.db)

---

## Group Members

| Name           | Roll Number |
|----------------|-------------|
| Hafsa Arshad   | SP23938     |
| Murtaza Bashir | SP23976     |
| AtauRehman     | SP23970     |

Course: Software Construction and Development | NUML | Spring 2026
