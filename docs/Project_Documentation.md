# EcoTrack — Project Documentation (Academic Submission)

## Task 1: Professional Code Comments (Implemented)

**Scope:** Core project classes (app/controllers/dao/service/util/model)  
**Primary files updated:** `src/main/java/app/EcoTrackApp.java` and supporting modules across `src/main/java/*`

**What was added**
- Class-level documentation describing purpose, data flow, and design-to-implementation mapping (UI/Controller/Service/DAO/Util).
- Method documentation for `start(...)`, `main(...)`, and a centralized error handler.
- Inline comments for startup flow, validation logic, and error handling.
- Improved startup robustness by validating resources and showing a fatal error dialog before exiting.

---

## Task 2: Unit Test Cases (Test Case Specification)

Notes:
- The table below documents *planned* unit/integration tests.  
- `Actual Output` and `Status` are intended to be filled after executing tests (`Status` should be set to **Pass**/**Fail**).

| Test Case ID | Test Scenario | Input | Expected Output | Actual Output | Status (Pass/Fail) |
|---|---|---|---|---|---|
| TC-01 | App startup with valid `Login.fxml` resource | App launched normally | Login screen loads; window title is “EcoTrack” | TBD | TBD (Pass/Fail) |
| TC-02 | App startup when `Login.fxml` is missing | Remove/rename `/ui/Login.fxml` | Startup error dialog shown; app exits gracefully | TBD | TBD (Pass/Fail) |
| TC-03 | Database schema initialization on first run | Delete `ecotrack.db`, launch app | `Users` and `Activities` tables created; default admin is seeded | TBD | TBD (Pass/Fail) |
| TC-04 | Login with valid credentials (default admin) | Username: `admin`, Password: `admin` | Session created; dashboard screen loads | TBD | TBD (Pass/Fail) |
| TC-05 | Login with invalid credentials | Username: `admin`, Password: `wrong` | Error message: invalid username/password; stays on login screen | TBD | TBD (Pass/Fail) |
| TC-06 | Login validation for empty/blank input | Username: `""` or `"  "`, Password: `""` | Error message prompting for both fields; no DB query performed | TBD | TBD (Pass/Fail) |
| TC-07 | CO2 calculation (valid factor) | `calculateCO2("transport","car",10)` | Returns `2.1` (10 × 0.21) | TBD | TBD (Pass/Fail) |
| TC-08 | CO2 calculation (unknown category/subtype) | `calculateCO2("x","y",10)` | Returns `0.0` (fallback factor) | TBD | TBD (Pass/Fail) |
| TC-09 | Add activity with valid numeric value | Category: transport, Subtype: car, Value: `12.5` | Activity inserted; daily total updates; table refreshes | TBD | TBD (Pass/Fail) |
| TC-10 | Add activity with invalid numeric value | Value: `"abc"` | Validation message shown; activity not saved | TBD | TBD (Pass/Fail) |
| TC-11 | Boundary: value = 0 | Value: `0` | CO2 preview = 0; insert allowed or clearly rejected by validation (consistent behavior) | TBD | TBD (Pass/Fail) |
| TC-12 | Exception handling when DB connection fails | Break DB path/permissions then launch | Startup error dialog shown; app exits (no crash stack trace to user) | TBD | TBD (Pass/Fail) |

---

## Task 3: Bug Reports (Potential / Observed Issues)

| Bug ID | Description | Severity | Cause | Suggested Fix | Status |
|---|---|---|---|---|---|
| BR-01 | App startup could crash if `/ui/Login.fxml` resource is missing | High | `getResource(...)` may return `null` → loader failure | Validate resource existence and fail with user-friendly error | **Fixed** (added validation + dialog) |
| BR-02 | Startup failures were not user-friendly (exception propagates) | Medium | `start(...)` threw exceptions without UI feedback | Catch startup exceptions and show error dialog, then exit | **Fixed** (fatal error handler added) |
| BR-03 | “COâ‚‚e” text appears incorrectly in dashboard labels | Medium | File encoding mismatch for “CO₂” special character | Use UTF-8 consistently; replace with `CO2e` or ensure correct encoding | Open |
| BR-04 | DAOs often swallow SQL exceptions and return defaults | Medium | `catch(SQLException)` returns `false`/`0` without logging | Add structured error reporting/logging and surface failures to UI | Open |
| BR-05 | Authentication supports legacy plaintext passwords | Medium | stored.equals(password) fallback | Removed plaintext fallback; hashed-only verification | **Fixed** |
| BR-06 | Session is a static global state (not easily testable) | Low | `Session` uses static fields (tight coupling) | Introduce injectable session/context for testability (optional) | Open |

---

## Task 4: Testing Documentation

### 1) Testing approach used
- **Unit testing (logic-focused):** `service` computations (CO2 factors), `util` hashing/session behaviors.
- **Integration testing (data-focused):** DAO operations against SQLite schema (create/read/write totals).
- **Manual functional testing (UI-focused):** Login/Register/Dashboard flows via JavaFX screens.

### 2) Modules tested
- `app`: Startup + UI loading + database initialization
- `controller`: Login/Dashboard/Register input validation and navigation
- `dao`: User and Activity persistence, totals, listing
- `service`: CO2 calculations, insights/tips logic
- `util`: DB initialization/connection, password hashing, session handling

### 3) Results summary
- Startup now fails gracefully with a clear error dialog when initialization cannot complete.
- Functional flows are testable via documented cases (see Task 2 table).

### 4) Issues encountered
- Resource-loading failures can occur when FXML paths are incorrect or missing.
- Character encoding issues observed in UI labels for “CO₂”.
- Some database failures are difficult to diagnose because exceptions are suppressed in DAO layers.

### 5) Fixes applied
- Added startup validation and centralized error handling to prevent silent failures and improve user feedback.

### 6) Final system behavior
- On launch, the app initializes SQLite schema, then loads the login UI.
- If initialization fails (database/resource), the app shows an error dialog and exits cleanly.

---

## Task 5: Implementation Documentation

### How implementation follows design specifications
- **Layered structure (MVC + services + DAO):**
  - **Views:** JavaFX FXML screens (`Login.fxml`, `Register.fxml`, `Dashboard.fxml`)
  - **Controllers:** Handle UI events and navigation; validate user input before calling data/services
  - **Services:** Encapsulate business rules (CO2 factor calculations and insight/tip logic)
  - **DAOs:** Isolate SQLite queries and persistence operations
  - **Utilities:** Provide DB connection/init, hashing, and session management

### Module mapping (design → code)
- Login flow → `Login.fxml` + `controller/LoginController.java` + `dao/UserDAO.java` + `util/Session.java`
- Registration flow → `Register.fxml` + `controller/RegisterController.java` + `dao/UserDAO.java`
- Activity tracking → `Dashboard.fxml` + `controller/DashboardController.java` + `dao/ActivityDAO.java` + `service/CO2Calculator.java`
- Insights/tips → `service/InsightService.java` driven by `ActivityDAO` totals
- Persistence setup → `util/DatabaseInitializer.java` + `util/DBConnection.java`

### Deviations from original design (if any)
- Startup now includes explicit validation and a fatal error dialog for reliability (practical improvement for deployment/assessment).

### Performance observations
- SQLite queries are simple and indexed (`idx_activities_user_date`) to support daily views efficiently.
- Computation is lightweight (factor lookup + multiplication), suitable for real-time preview updates.
