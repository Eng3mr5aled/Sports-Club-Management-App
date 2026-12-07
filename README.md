<div align="center">

<img src="resources/clubpulse-logo.png" alt="ClubPulse logo" width="160"/>

# ClubPulse

**A desktop Sports Club Management System built with Java and JavaFX**

[![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)](https://openjfx.io/)
[![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)

</div>

---

## Table of Contents

1. [About the Project](#about-the-project)
2. [Features](#features)
3. [Screenshots](#screenshots)
4. [Getting Started](#getting-started)
5. [How to Use the Application](#how-to-use-the-application)
6. [Pricing and Business Rules](#pricing-and-business-rules)
7. [Project Structure](#project-structure)
8. [Object-Oriented Design](#object-oriented-design)
9. [Known Limitations](#known-limitations)
10. [Author](#author)

---

## About the Project

**ClubPulse** is a desktop application that lets a sports club administrator run the day-to-day work of the club from one window: registering members, managing coaches, scheduling activities on a weekly timetable, enrolling members into activities, and collecting and tracking payments.

The project is split into two layers:

| Layer | Package | Role |
|---|---|---|
| **Part 1: Core logic** | `src/clubhub` | Pure Java model and business rules (members, coaches, activities, payments, exceptions). The `ClubManager` class is the single entry point. |
| **Part 2: GUI** | `src/clubpulse` | The JavaFX interface. It talks to the core logic only through `ClubManager`, so the GUI can change without touching the rules. |

The GUI is built entirely in code (no FXML, no CSS file for the current interface). Colours and text styles live in `Theme.java`, and the pitch, logo, avatars and progress bars are drawn with JavaFX shapes.

## Features

- **Admin login** with a show/hide password toggle and a shake animation on a wrong password.
- **Dashboard** with live club statistics (members per type, revenue, upcoming sessions) and a running clock in the header.
- **Member management** with three membership types (Standard, Premium, Student), live search, editable profiles and inline field validation.
- **Coach management** with specialty and hourly rate.
- **Activities** of three kinds: Group Class, Personal Training and Tournament, each with its own fee rule and capacity.
- **Weekly timetable** with automatic clash detection: a session that overlaps another in the same venue is rejected and shown in red.
- **Enrollment** with capacity checks (an activity that is full cannot take more members).
- **Payments** for monthly membership and activity fees, with a printable-style receipt.
- **Payment history** per member.
- **Global search** in the header for members and activities.
- **Clear error handling**: every business error is shown to the user (inline under the field, or as a message), never as a crash.

## Screenshots

| Login | Dashboard |
|:---:|:---:|
| ![Login](assets/screenshots-clubpulse/01-login.png) | ![Dashboard](assets/screenshots-clubpulse/02-dashboard.png) |

| Activities | Weekly timetable |
|:---:|:---:|
| ![Activities](assets/screenshots-clubpulse/03-activities.png) | ![Timetable](assets/screenshots-clubpulse/04-weeklytimetable.png) |

| Coaches | Members |
|:---:|:---:|
| ![Coaches](assets/screenshots-clubpulse/05-coaches.png) | ![Members](assets/screenshots-clubpulse/06-members.png) |

| Register a member | Enroll a member |
|:---:|:---:|
| ![Register](assets/screenshots-clubpulse/07-registermember.png) | ![Enroll](assets/screenshots-clubpulse/08-enroll.png) |

| Payments | Payment history |
|:---:|:---:|
| ![Payments](assets/screenshots-clubpulse/09-payments.png) | ![History](assets/screenshots-clubpulse/10-paymenthistory.png) |

<details>
<summary>More screenshots (dialogs, profile, receipt, clash errors)</summary>

| Activity details | Member profile |
|:---:|:---:|
| ![Activity details](assets/screenshots-clubpulse/11-activity-details.png) | ![Member profile](assets/screenshots-clubpulse/12-member-profile.png) |

| Enroll (member selected) | Payment receipt |
|:---:|:---:|
| ![Enroll selected](assets/screenshots-clubpulse/13-enroll-selected.png) | ![Receipt](assets/screenshots-clubpulse/14-payment-receipt.png) |

| Add timetable slot | Add activity |
|:---:|:---:|
| ![Add slot](assets/screenshots-clubpulse/15-add-slot-dialog.png) | ![Add activity](assets/screenshots-clubpulse/16-add-activity-dialog.png) |

| Timetable clash | Clash shown inside the form |
|:---:|:---:|
| ![Clash](assets/screenshots-clubpulse/17-timetable-clash.png) | ![Clash in form](assets/screenshots-clubpulse/18-clash-in-form.png) |

</details>

## Getting Started

### Requirements

- **JDK 17 or newer** (the code compiles with release 11, but JavaFX 21 needs JDK 17+ to run)
- **Maven** (optional if you use IntelliJ, which bundles it)

You do **not** need to download the JavaFX SDK when using Maven: it fetches JavaFX automatically.

### 1. Clone the repository

```bash
git clone https://github.com/Eng3mr5aled/Sports-Club-Management-App.git
cd Sports-Club-Management-App
```

### 2. Run it

#### Option A: IntelliJ IDEA (easiest)

1. **File > Open** and select the project folder (the one containing `pom.xml`).
2. Wait for IntelliJ to finish importing the Maven project (progress bar at the bottom).
3. Open `src/clubpulse/Main.java` and click the green arrow next to `main`.

No VM options are needed. The `Main` launcher class starts the JavaFX app from the classpath.

#### Option B: Maven from a terminal

```bash
mvn javafx:run
```

#### Option C: Without Maven (manual JavaFX SDK)

Download the JavaFX SDK from [openjfx.io](https://openjfx.io) and note its `lib` folder.

Linux / macOS:

```bash
export PATH_TO_FX=/opt/javafx-sdk-21/lib
./run.sh
```

Windows (cmd):

```bat
set PATH_TO_FX=C:\javafx-sdk-21\lib
run.bat
```

The scripts compile `src/clubhub` and `src/clubpulse` into `out/` and then start `clubpulse.ClubPulseApp`.

### Start with no demo data

By default the app loads sample members, coaches and activities so every screen has something to show. To start with a clean, empty club, add `--empty` to the run command:

```bash
./run.sh --empty
```

## How to Use the Application

### 1. Sign in

Enter the admin credentials on the login page. They are defined as constants in [`src/clubpulse/LoginPane.java`](src/clubpulse/LoginPane.java), so change them there before using the app for real. Use the eye icon to show or hide the password.

### 2. Navigate

The left menu has nine pages: **Dashboard, Activities, Timetable, Coaches, Members, Register member, Enroll member, Payments, Payment history**. The header holds a live clock and a global search box. Popups close with **Esc**.

### 3. Typical workflow

| Step | Page | What to do |
|---|---|---|
| 1 | **Coaches** | Check the coaches available (name, specialty, hourly rate). |
| 2 | **Register member** | Fill in name, phone, e-mail and pick a membership type. Students need a student ID of 6 to 10 digits; Premium members get a locker number. Errors appear under each field. |
| 3 | **Activities** / **Timetable** | Add an activity (type, coach, day, start and end time, venue, capacity, fee). If it overlaps another session in the same venue, the clash is reported and shown in red. |
| 4 | **Enroll member** | Pick a member and an activity, then confirm. The member's fee (with their discount) is shown first. A full activity is refused. |
| 5 | **Payments** | Pay a member's **monthly membership** or an **activity fee**. A receipt is shown after a successful payment. |
| 6 | **Payment history** | Look up a member to see every payment made. |
| 7 | **Dashboard** | See members per type, total revenue and upcoming sessions at a glance. |

### 4. Editing and searching

- Open a member from **Members** to edit their **name, phone and e-mail**.
- Type in the **Members** search box to filter live as you type.
- Use the **header search** to jump to any member or activity from any page.

## Pricing and Business Rules

### Membership types

| Type | Monthly fee | Discount | Extras |
|---|---:|---:|---|
| Standard | 300 | 0% | none |
| Premium | 600 | 20% | guest passes and a locker |
| Student | 200 | 10% | requires a valid student ID (6 to 10 digits) |

### Activity fees

| Activity | Capacity | Fee for a member |
|---|---:|---|
| Group Class | set when created | base fee, minus the full membership discount |
| Personal Training | 1 | coach hourly rate × session hours, minus the membership discount |
| Tournament | set when created | entry fee with **half** the membership discount, plus a fixed **25** insurance charge |

Currency is shown as **EGP**.

### Rules enforced by the system

- An activity cannot be created with zero or negative capacity.
- A coach's hourly rate must be positive.
- Two sessions cannot overlap in the same venue (`ScheduleConflictException`).
- A full activity cannot take more members (`ActivityFullException`).
- A member that does not exist is rejected (`MemberNotFoundException`).
- Invalid payments are rejected (`InvalidPaymentException`).
- Enrolling in a free activity records no payment.

## Project Structure

```
Sports-Club-Management-App/
├── pom.xml                  Maven build (JavaFX 21, main class clubpulse.Main)
├── run.sh / run.bat         Build and run without Maven
├── src/
│   ├── clubhub/             Part 1: core model and business logic
│   └── clubpulse/           Part 2: JavaFX GUI
├── resources/               Logos (clubpulse-logo.png), fonts (Manrope), legacy style.css
└── assets/                  Screenshots used in this README
```

### Core logic (`src/clubhub`)

| Area | Classes |
|---|---|
| People | `Person`, `Member`, `StandardMember`, `PremiumMember`, `StudentMember`, `Coach` |
| Activities | `SportsActivity`, `GroupClass`, `PersonalTraining`, `Tournament`, `Schedule`, `Enrollment` |
| Payments | `Payable`, `Payment`, `MembershipPayment`, `ActivityPayment` |
| Errors | `ClubException`, `ActivityFullException`, `ScheduleConflictException`, `MemberNotFoundException`, `InvalidPaymentException` |
| Manager | `ClubManager` (the only class the GUI talks to) |

### GUI (`src/clubpulse`)

| Area | Classes |
|---|---|
| Shell | `ClubPulseApp`, `Main`, `LoginPane`, `MainPane`, `DashboardPage`, `SeedData` |
| Activities | `ActivitiesPage`, `ActivityForm`, `ActivityDetails` |
| Members | `MembersPage`, `MemberList`, `RegisterPage`, `MemberExtras` |
| Coaches and timetable | `CoachesPage`, `TimetablePage` |
| Enrollment and payments | `EnrollPage`, `ActivityList`, `PaymentsPage`, `ReceiptBox`, `HistoryPage` |
| Reusable building blocks | `Page`, `Theme`, `StyledButton`, `Chips`, `ClickableBox`, `Field`, `Card`, `Banner`, `Avatar`, `LogoMark`, `PitchPane`, `MeterBar`, `ClockTask`, `Input`, `Fmt`, `Ids` |

## Object-Oriented Design

The core logic is a showcase of object-oriented principles:

- **Abstraction and inheritance:** `Person` → `Member` → `Standard/Premium/StudentMember`, and `SportsActivity` → `GroupClass / PersonalTraining / Tournament`.
- **Polymorphism:** `calculateFee(Member)` and `getMonthlyFee()` behave differently per subclass, so the manager never needs `if (type == ...)` checks.
- **Interfaces:** `Payable` for anything that can be paid, `Schedulable` for anything that sits on the timetable, and `Comparable` so activities can be sorted.
- **Custom checked exceptions:** all rules above report a specific `ClubException` subclass, and the GUI catches them in one central method (`MainPane.showError`).
- **Encapsulation:** collections are returned as unmodifiable views, and `ClubManager` is the only way in.

### GUI concepts used

JavaFX `Application`, `Stage` and `Scene`; layout panes (`StackPane`, `BorderPane`, `HBox`, `VBox`, `FlowPane`, `GridPane`); shapes with property binding; inner-class, anonymous-class and lambda event handlers; mouse and key events; property listeners (live search); classes that extend panes (`Card`, `Banner`, `ClickableBox`, `MemberList`); and a background `Thread` for the header clock using `Platform.runLater`.

## Known Limitations

- **No database.** All data lives in memory and is lost when the app closes (use `SeedData` or re-enter data on each start).
- **No delete or full edit.** `ClubManager` has no remove/update methods for activities or members. Members can edit name, phone and e-mail; activities can be added and viewed.
- Single admin account, defined in code.
- Optional date of birth is stored only in the GUI (`MemberExtras`).

Good next steps: add persistence (file or SQLite), delete and edit support in `ClubManager`, and password hashing for the admin account.

## Author

**Amr Khaled Sedik**
Computer Engineering, Faculty of Engineering, Ain Shams University

GitHub: [@Eng3mr5aled](https://github.com/Eng3mr5aled)
Repository: [Sports-Club-Management-App](https://github.com/Eng3mr5aled/Sports-Club-Management-App)
