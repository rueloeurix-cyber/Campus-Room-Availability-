# Campus Room Availability System
### PUP San Pedro Campus – Classroom Availability and Reservation
**Beginner Java version: Console (terminal) + SQLite Database**

This program follows your flowchart exactly, but written with only
first-semester basics: `Scanner`, `if-else`, loops, methods, and JDBC.

The database file **`campus.db` is created automatically** on the first run.
Rooms, class schedules, and reservations are saved there — so an occupied /
reserved room is still saved after you close and reopen the program.

---

## 1. Sample accounts (created automatically)

| Username    | Password      | Role       | Can do |
|-------------|---------------|------------|--------|
| `student`   | `student123`  | STUDENT    | Check availability, view schedule, reserve, cancel own reservation |
| `professor` | `prof123`     | PROFESSOR  | Same as student |
| `faculty`   | `faculty123`  | FACULTY    | All of the above + Faculty Dashboard |

Sample rooms: `101, 102, 103, 104, 201` (Main Building), `Lab 1, Lab 2` (Annex Building).
Sample classes are added for **tomorrow** (Room 101, 08:00–12:00; Lab 1, 13:00–16:00)
so you can demo the **OCCUPIED** status to your examiner right away.

> Room status key (from your flowchart):
> **AVAILABLE** = no class or reservation at that date/time ·
> **OCCUPIED** = a scheduled class is using the room ·
> **RESERVED** = an approved reservation exists for that slot

---

## 2. How to run

### Option A — Command line (works anywhere: Windows / Mac / Linux)

You need: Java 17+ and the 3 jars already in the `lib/` folder of this project.
If you lose the `lib/` folder, download the jars from the link in section 4.

**Windows (Command Prompt, inside this project folder):**
```bat
javac -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" CampusRoomAvailabilitySystem
```

**Mac / Linux:**
```bash
javac -cp "lib/*" -d out src/*.java
java -cp "out:lib/*" CampusRoomAvailabilitySystem
```

Or just double-click / run the ready-made scripts: `run.bat` (Windows) or `run.sh` (Mac/Linux).

### Option B — NetBeans / IntelliJ / VS Code

1. Create a new Java project and copy **all files in `src/`** (10 class files) into it.
2. Add the jars in `lib/` to your project libraries:
   - **NetBeans:** Project → Properties → Libraries → Add JAR/Folder → select the 3 jars in `lib/`
   - **IntelliJ:** File → Project Structure → Libraries → + → Java → select the 3 jars → OK
   - **VS Code:** install the **Extension Pack for Java** by Microsoft, open the
     `CampusRoomAvailabilitySystem` folder, then press **F5** (the included
     `.classpath` already adds the 3 jars from `lib/`, and `.vscode/launch.json`
     already points to `CampusRoomAvailabilitySystem`). No Run button?
     Ctrl+Shift+P → **Java: Configure Classpath** → add the 3 jars in `lib/` → Apply
3. Run `CampusRoomAvailabilitySystem`.
   If you get *"No suitable driver found"* or *ClassNotFoundException: org.sqlite.JDBC*,
   it only means the sqlite jar was not added. Go back to step 2.

No XAMPP / MySQL server is needed. SQLite is one file: `campus.db`.

---

## 3. Demo script for the exam (follow this order)

Use tomorrow's date (check your phone/PC calendar — example below uses `2026-12-20` only as format).

1. **Login (invalid, then valid)** — type a wrong password first, then:
   `student` / `student123` → *"Invalid credentials"* shows, then login succeeds.
2. **OCCUPIED** — Main Menu → `1`, Room ID `1` (Room 101), tomorrow, `08:00`–`10:00`
   → *"Room Currently Occupied"* (COMP 101 class).
3. **AVAILABLE then RESERVE** — Main Menu → `1`, Room ID `2` (Room 102), tomorrow, `09:00`–`11:00`
   → *"AVAILABLE"* → answer `yes` → enter a purpose → confirmation with Reference No. `RES-0001`.
4. **RESERVED (proves the database saved it)** — Main Menu → `1`, same room/date/time again
   → *"Room Already Reserved"*. Now **close and reopen the program**, log in again, check once more → still RESERVED.
5. **View schedule** — Main Menu → `2`, Room ID `2`, tomorrow → shows your `[RESERVED]` entry.
6. **Cancel** — Main Menu → `4`, enter the Reference No. → room becomes AVAILABLE again.
   (Re-reserve it afterwards if you want to show it reserved in step 7.)
7. **Faculty** — Logout (`6`), log in as `faculty` / `faculty123` → Main Menu → `5` Faculty Dashboard:
   - `1` Add Room (try Room 105)
   - `3` Add Class Schedule for Room 105 tomorrow 08:00–10:00 → press `0` to go back, then check availability for Room 105: it shows OCCUPIED
   - `4` Review and Reject Requests → enter a Reference No. (like `RES-0001`) to reject that reservation
8. **Logout** — `6`. Program prints END (flowchart END).

---

## 4. Project files

```
CampusRoomAvailabilitySystem/
├── src/
│   ├── CampusRoomAvailabilitySystem.java   (main() only — start here)
│   ├── DatabaseManager.java                (SQLite connection, tables, sample data, room lookup)
│   ├── Login.java                          (login + identify user role)
│   ├── MainMenu.java                       (main menu choices)
│   ├── CheckAvailability.java              (AVAILABLE / OCCUPIED / RESERVED checks)
│   ├── ViewSchedule.java                   (daily schedule for a room)
│   ├── ReserveRoom.java                    (reserve a room + reservation rules)
│   ├── CancelReservation.java              (cancel a reservation)
│   ├── FacultyDashboard.java               (add/remove room, add class, reject requests)
│   └── InputHelper.java                    (Scanner prompts, date/time validation)
├── lib/
│   ├── sqlite-jdbc.jar      (SQLite driver — official link below)
│   ├── slf4j-api.jar        (required by newer sqlite-jdbc)
│   └── slf4j-simple.jar     (stops harmless "no provider" warnings)
├── run.bat                  (Windows: compile + run)
├── run.sh                   (Mac/Linux: compile + run)
├── .classpath               (VS Code: source folder + the 3 jars above)
├── .vscode/launch.json      (VS Code: F5 run config)
└── campus.db                (created automatically on first run — your database)
```

Jar download (only needed if you lose the `lib/` folder):
<https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.46.1.0/sqlite-jdbc-3.46.1.0.jar>
and `slf4j-api-2.0.16.jar` / `slf4j-simple-2.0.16.jar` from the same Maven site
(`org/slf4j/...`). The class used is `org.sqlite.JDBC`.

## 5. Database tables (inside `campus.db`)

| Table | Columns | Meaning |
|---|---|---|
| `users` | id, username, password, role | Login accounts; role = STUDENT / PROFESSOR / FACULTY |
| `rooms` | id, room_number, building, capacity | Classroom information (faculty can add/remove) |
| `schedules` | id, room_id, subject, teacher, date, start_time, end_time | Regular classes → room is **OCCUPIED** |
| `reservations` | id, reference_no, room_id, requested_by, date, start_time, end_time, purpose, status | User reservations → **APPROVED** = room is **RESERVED**; also CANCELLED / REJECTED |

`room_id` connects tables (e.g. `rooms.id` = `schedules.room_id`).
Dates are text `yyyy-MM-dd`, times are text `HH:mm` (24-hour), so they
can be compared directly — this is what the overlap check uses.

## 6. Flowchart → code mapping (for your exam defense)

| Flowchart step | Class and method |
|---|---|
| User Logs In → Valid Credentials? (NO → retry) | `Login.login()` |
| Identify User (Student/Professor or Faculty) | `Login.login()` sets `currentRole`; faculty sees option 5 in `MainMenu.mainMenu()` |
| Display Main Menu | `MainMenu.mainMenu()` |
| Select Date/Time, Building/Classroom → System Checks Room Schedule | `CheckAvailability.checkAvailability()`, `getClassConflict()`, `getReservationConflict()` |
| AVAILABLE / OCCUPIED / RESERVED | No class conflict and no reservation conflict = AVAILABLE; class = OCCUPIED; reservation = RESERVED |
| Submit Reservation Request (Room·Date·Time·Purpose) | `ReserveRoom.reserveRoom()` / `ReserveRoom.submitReservation()` |
| System Checks Reservation Rules (No overlap · Max hours · Authorized) | `ReserveRoom.submitReservation()` (max 4 hours) |
| Confirm + Update Room Schedule + Display Confirmation + Notify | End of `ReserveRoom.submitReservation()` |
| Reservation Not Approved → try another slot | Messages inside `ReserveRoom.submitReservation()` |
| View Schedule (additional feature) | `ViewSchedule.viewSchedule()` |
| Cancel Reservation (additional feature) | `CancelReservation.cancelReservation()` → status = CANCELLED in database |
| Faculty: Manage Rooms (Add/Remove) | `FacultyDashboard.addRoom()`, `FacultyDashboard.removeRoom()` |
| Faculty: Add class schedules | `FacultyDashboard.addSchedule()` |
| Faculty: Review Requests, Reject, Notify | `FacultyDashboard.reviewReservationRequests()` |
| Logout → END | Main Menu option 6 |

## 7. Beginner simplifications (say this if the examiner asks)

1. **Reservation is auto-APPROVED** when it passes the rules (flowchart left side),
   so the room immediately becomes RESERVED in the database. Faculty can still
   reject/cancel it from the dashboard (flowchart right side).
2. **Email/SMS notification is simulated by a printed message** — real sending needs an email/SMS service, beyond first-sem basics.
3. **One class per section**, all using simple `static` methods — no OOP objects,
   constructors, or extra frameworks. The main class only starts the program and
   stores the logged-in user; each section class handles its own feature.
4. Passwords are plain text in the `users` table (hashing is a later lesson).
   Do not use real passwords in this demo.

## 8. Troubleshooting

- **`ClassNotFoundException: org.sqlite.JDBC`** → jar not added to libraries/classpath (see section 2).
- **`java: command not found`** → install JDK 17+ (NetBeans/IntelliJ bundles one; command line needs your own JDK).
- **Something wrong with the data?** Close the program and delete `campus.db` in the
  project folder, then run again — sample accounts, rooms, and tomorrow's classes are recreated.
- **Time format:** always `HH:mm` 24-hour (`09:00`, `13:30`), date always `yyyy-MM-dd` (`2026-12-20`).
