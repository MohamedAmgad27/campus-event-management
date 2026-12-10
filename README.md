# Smart Campus Services: Campus Event Management

**Course:** CSE336s, Software Design Patterns, Fall 2026
**Assigned scenario:** Scenario B, Campus Event Management
**Language / IDE:** Java, NetBeans

---

## 1. Team


| # | Member | Student ID | Patterns implemented |
|---|--------|-----------|----------------------|
| 1 | Anas Ashraf | 2300044 | Observer, Command |
| 2 | Kareem Hany | 2300353 | Strategy |
| 3 | Lobna Ahmed | 2300360 | MVC |
| 4 | Mariam Ahmed | 2300506 | MVC |
| 5 | Mohamed Amgad | 2300459 | State, Proxy |

---

## 2. What the application does

A console application for discovering, registering for and managing campus events.

- **Participants** (students or staff) create a record, view events and free seats, register, cancel, and see their registrations and notifications.
- **Administrators** create events, change capacity, switch the promotion policy (student-first or staff-first), turn the waiting list on or off, close or reopen registration, remove events and read the audit log.
- When an event is full, eligible participants join a **waiting list**. When a seat is released (cancellation, capacity increase, reopening), the next waiting participant is **promoted automatically** according to the selected policy.
- Invalid operations are rejected with a clear message and do not change any data: duplicate registration, registering for a full event whose waiting list is disabled, registering for a closed event, cancelling without an active registration, unknown event or participant.

---

## 3. Java version

- **JDK 17 or later** is required (the code uses switch expressions and `Stream.toList()`).
- Developed and tested with **JDK 21**.

---

## 4. Project structure

```
src/
├── Main.java                       entry point: wires the objects and runs the main menu
├── model/                          MODEL (MVC)
│   ├── Event.java                  event data, registrations, waiting list; context of State and Strategy; subject of Observer
│   ├── EventManager.java           stores events and participants
│   ├── Participant.java, ParticipantType.java
│   ├── Registration.java, RegistrationStatus.java
│   └── RegistrationResult.java     success/failure + message returned by every operation
├── view/                           VIEW (MVC)
│   ├── ParticipantView.java, AdminView.java, ConsoleInput.java
├── controller/                     CONTROLLER (MVC)
│   └── EventController.java
├── strategy/                       STRATEGY
│   ├── RegistrationPolicy.java, PriorityRegistrationPolicy.java
│   ├── StudentPriorityPolicy.java, StaffPriorityPolicy.java
├── observer/                       OBSERVER
│   ├── EventObserver.java, EventChange.java
│   ├── NotificationObserver.java, AuditLogObserver.java
├── command/                        COMMAND
│   ├── Command.java, RegisterCommand.java, CancelCommand.java
├── state/                          STATE
│   ├── EventState.java, OpenState.java, FullState.java, ClosedState.java
│   └── RegistrationRules.java      shared rules and messages (used by the states and the proxy)
└── proxy/                          PROXY
    ├── IRegistrationService.java, RegistrationService.java, RegistrationProxy.java

docs/
├── Campus_Event_Management_UML.png    UML class diagram (image)
├── Campus_Event_Management_UML.pdf    UML class diagram (vector)
└── Campus_Event_Management_Report.pdf
```

**Runtime call path of every registration or cancellation:**

`View → EventController → Command → RegistrationProxy → RegistrationService → Event → EventState`

`Event` consults the selected `RegistrationPolicy`, and after a successful update it notifies its observers.

### 4.1 UML class diagram

![UML class diagram of Campus Event Management](docs/Campus_Event_Management_UML.png)

The integrated class diagram shows all six patterns (MVC, Strategy, Observer, Command, State, Proxy), colour-coded by pattern, with the relationships between the classes in `src/`. A vector version that can be zoomed without losing quality is in [`docs/Campus_Event_Management_UML.pdf`](docs/Campus_Event_Management_UML.pdf). The same diagram is on page 5 of the design report.

---

## 5. How to build and run

### Option A: NetBeans

1. **File → New Project → Java with Ant → Java Project with Existing Sources** (or create a normal Java project and copy the `src` contents into its source folder).
2. When asked for source package folders, add the `src` folder of this project.
3. Make sure `Main` (in the default package) is the main class: **Project Properties → Run → Main Class → `Main`**.
4. Press **Run (F6)**. Type your inputs in the **Output** window of NetBeans, pressing Enter after each value.

### Option B: Terminal, Linux or macOS

Run these from the folder that contains `src`:

```bash
javac -d out $(find src -name "*.java")
java -cp out Main
```

### Option C: Terminal, Windows (Command Prompt)

```bat
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out Main
```

### Automatic demo (optional)

The file `demo_input.txt` contains the full demonstration sequence from section 7, one value per line. Run it without typing anything:

```bash
java -cp out Main < demo_input.txt
```

On Windows Command Prompt the same command works: `java -cp out Main < demo_input.txt`.

---

## 6. Menu reference

The program prints a menu, then waits for a number. Every prompt reads one line, so type the value and press Enter.

```
Main menu       1 Participant   2 Admin   0 Exit

Participant     1 Create record   2 Events   3 Register   4 Cancel
                5 My registrations   6 Notifications   0 Back

Admin           1 Create   2 Dashboard   3 Capacity   4 Policy   5 Close
                6 Reopen   7 Waiting list on/off   8 Remove   9 Audit log   0 Back
```

Prompts and the values they expect:

| Action | Prompts, in order |
|--------|-------------------|
| Admin 1 Create | `Event ID`, `Title`, `Date` (format `yyyy-MM-dd HH:mm`), `Capacity`, `Allow waiting list? (y/n)`, `Student priority? (y = student-first, n = staff-first)` |
| Participant 1 Create record | `ID`, `Name`, `Email`, `Student? (y = student, n = staff)` |
| Participant 3 Register / 4 Cancel | `Event ID`, `Your ID` |
| Admin 3 Capacity | `Event ID`, `New capacity` |
| Admin 4 Policy | `Event ID`, `Student priority? (y/n)` |
| Admin 5 Close / 6 Reopen / 8 Remove | `Event ID` |
| Admin 7 Waiting list | `Event ID`, `Allow waiting list? (y/n)` |
| Participant 5 / 6 | `Your ID` |

---

## 7. Demonstration sequence (exact steps)

This sequence exercises **all six patterns** and every required invalid case. It uses one event (**Workshop**, capacity 2, waiting list on, student-first) and four participants:

| ID | Name | Type |
|----|------|------|
| 1 | A | Student |
| 2 | B | Staff |
| 3 | C | Student |
| 4 | D | Staff |

**How to read the steps:** `[Main] 2` means "in the main menu, type 2". Each value is typed on its own line and confirmed with Enter. After each Admin action the dashboard is printed; after each Participant register/cancel the event list is printed, so you can see seats, state and waiting count change.

### Part 1: Setup

**S1. Create the event** (Pattern: MVC, Strategy, Observer attached)

```
[Main] 2                      (Admin)
[Admin] 1                     (Create)
  Event ID: 1
  Title: Workshop
  Date: 2026-12-20 10:00
  Capacity: 2
  Allow waiting list? y
  Student priority? y
[Admin] 0                     (Back)
```

Expected: `OK: Event created`; dashboard shows `#1 Workshop | free 2/2 | OpenState | StudentPriorityPolicy | waiting list on`.

**S2. Create the four participants** (Pattern: MVC)

```
[Main] 1                      (Participant)
[Participant] 1               (Create record)
  ID: 1   Name: A   Email: a@x.edu   Student? y
[Participant] 1
  ID: 2   Name: B   Email: b@x.edu   Student? n
[Participant] 1
  ID: 3   Name: C   Email: c@x.edu   Student? y
[Participant] 1
  ID: 4   Name: D   Email: d@x.edu   Student? n
```

Expected: `OK: Participant created` four times. Stay in the Participant menu for steps 1 to 6.

### Part 2: Registration, waiting list and promotion (student-first policy)

**1. Register A.** `[Participant] 3`, Event ID `1`, Your ID `1`

- Expected: `OK: A registered for "Workshop" (1 seat(s) left)`; list shows `free 1/2 | OpenState | waiting 0`.
- Patterns: **Command** (a `RegisterCommand` is created and executed), **Proxy** (request validated), **State** (`OpenState` confirms), **Observer** (notification and audit entry).

**2. Register A again (duplicate).** `[Participant] 3`, `1`, `1`

- Expected: `REJECTED: A is already registered for "Workshop"`; nothing changes.
- Pattern: **Proxy** rejects before the model is touched.

**3. Register B.** `[Participant] 3`, `1`, `2`

- Expected: `OK: B registered for "Workshop" (event is now full)`; list shows `free 0/2 | FullState`.
- Pattern: **State** (Open changes to Full).

**4. Register C, then D.** `[Participant] 3`, `1`, `3`, then `[Participant] 3`, `1`, `4`

- Expected: `OK: C added to the waiting list for "Workshop" (1 waiting)` and `OK: D added to the waiting list for "Workshop" (2 waiting)`; seats stay `0/2`.
- Pattern: **State** (`FullState` sends eligible participants to the waiting list).

**5. Cancel A, so a waiting participant is promoted.** `[Participant] 4`, `1`, `1`

- Expected: `OK: Registration cancelled; next waiting participant promoted`; list shows `free 0/2 | FullState | waiting 1`. C (a student) was promoted before D because the policy is student-first.
- Patterns: **Command** (`CancelCommand`), **Strategy** (`StudentPriorityPolicy` selects C), **Observer** (CANCELLED and PROMOTED notifications).

**6. Cancel A again (invalid cancellation).** `[Participant] 4`, `1`, `1`

- Expected: `REJECTED: A has no active registration for "Workshop"`.
- Pattern: **Proxy**.

### Part 3: Switching the policy (staff-first)

**7. Switch to staff-first.** `[Participant] 0`, then `[Main] 2`, `[Admin] 4`, Event ID `1`, Student priority `n`, then `[Admin] 0`

- Expected: `OK: Policy changed`; dashboard shows `StaffPriorityPolicy`.
- Pattern: **Strategy** (the policy object is replaced at runtime; no other class is modified).

**8. Register A.** `[Main] 1`, `[Participant] 3`, `1`, `1`

- Expected: `OK: A added to the waiting list for "Workshop" (2 waiting)`. The waiting list is now D (staff) and A (student).
- Patterns: **State** (`FullState`), **Strategy** (order of promotion depends on the policy).

**9. Cancel B, so a waiting participant is promoted.** `[Participant] 4`, `1`, `2`

- Expected: `OK: Registration cancelled; next waiting participant promoted`. **D (staff) is promoted before A (student)**, which shows the different policy. The list shows `free 0/2 | FullState | waiting 1`.
- Patterns: **Strategy**, **Observer**.

### Part 4: Waiting list off, capacity change, closing

**10. Turn the waiting list off, then try to register B.** `[Participant] 0`, `[Main] 2`, `[Admin] 7`, Event ID `1`, Allow waiting list `n`, `[Admin] 0`, then `[Main] 1`, `[Participant] 3`, `1`, `2`

- Expected: `OK: Waiting list setting updated`, then `REJECTED: Event is full and its waiting list is disabled`. No registration is added.
- Patterns: **Proxy** (rejects using the event rule), **State** (`FullState` also enforces it).

**11. Increase capacity to 3.** `[Participant] 0`, `[Main] 2`, `[Admin] 3`, Event ID `1`, New capacity `3`

- Expected: `OK: Capacity updated`. A is promoted automatically from the waiting list, so C, D and A are confirmed and the event is still `FullState` (`free 0/3`).
- Patterns: **State** (state recomputed), **Observer** (CAPACITY_CHANGED and PROMOTED).

**12. Close registration, then try to register B.** `[Admin] 5`, Event ID `1`, `[Admin] 0`, then `[Main] 1`, `[Participant] 3`, `1`, `2`

- Expected: `OK: Registration closed` (dashboard shows `ClosedState`), then `REJECTED: Registration is closed for this event`.
- Patterns: **State** (`ClosedState`), **Proxy**.

### Part 5: Observer output

**13. Show the independent reactions.**

- Participant notifications: `[Participant] 6`, Your ID `3` (participant C). Expected four lines:
  - `You were added to the waiting list for "Workshop".`
  - `A seat opened up: you moved from the waiting list to confirmed for "Workshop".`
  - `Capacity of "Workshop" changed to 3 (0 seats free).`
  - `Registration for "Workshop" has been closed.`
- Audit log: `[Participant] 0`, `[Main] 2`, `[Admin] 9`. Expected **12 lines**, one per successful change, in this order: CONFIRMED (A), CONFIRMED (B), WAITLISTED (C), WAITLISTED (D), CANCELLED (A), PROMOTED (C), WAITLISTED (A), CANCELLED (B), PROMOTED (D), CAPACITY_CHANGED, PROMOTED (A), CLOSED. Each line also shows the event state and seats at that moment. **Rejected requests produce no notification and no audit line.**
- Patterns: **Observer** (`NotificationObserver` and `AuditLogObserver` react independently), **MVC** (views only display what the controller returns).

Finish with `[Admin] 0`, then `[Main] 0` (Exit).

---

## 8. Where each pattern is visible in the demo

| Pattern | Steps | Where to look in the code |
|---------|-------|---------------------------|
| **MVC** | all (S1, S2, 13) | `view/*` display only; `EventController` coordinates; `model/*` owns data and rules |
| **Strategy** | 5, 7, 8, 9 | `RegistrationPolicy`, `StudentPriorityPolicy`, `StaffPriorityPolicy`; used by `Event.promoteWaitingParticipant` |
| **Observer** | 1, 5, 9, 11, 13 | `Event.notifyObservers`, `NotificationObserver`, `AuditLogObserver` |
| **Command** | 1, 5 | `RegisterCommand`, `CancelCommand`, `EventController.executeCommand` |
| **State** | 1, 3, 4, 10, 11, 12 | `OpenState`, `FullState`, `ClosedState`; `Event.register` and `Event.cancel` delegate to them |
| **Proxy** | 1, 2, 6, 10, 12 | `RegistrationProxy` validates before `RegistrationService` is called |

---

## 9. Invalid cases handled

| Case | Step | Message |
|------|------|---------|
| Duplicate registration | 2 | `A is already registered for "Workshop"` |
| Cancellation with no active registration | 6 | `A has no active registration for "Workshop"` |
| Full event, waiting list disabled | 10 | `Event is full and its waiting list is disabled` |
| Closed event | 12 | `Registration is closed for this event` |
| Unknown event or participant | any | `Unknown event or participant` |
| Duplicate event or participant ID, bad capacity, blank fields | create menus | rejected with an explanatory message |

---

## 10. Troubleshooting

- **`Enter a whole number.` or `Invalid date.`** The program re-asks. Dates must look like `2026-12-20 10:00`.
- **`javac` is not recognised.** Install a JDK (not only a JRE) and make sure it is on your `PATH`.
- **Unsupported class file or syntax errors.** Check that the JDK version is 17 or later with `java -version`.
- **The program seems to hang.** It is waiting for input; type the requested value and press Enter.
- **Data disappears after exit.** Everything is in memory, so each run starts empty and the demo must be entered again (or run with `demo_input.txt`).
