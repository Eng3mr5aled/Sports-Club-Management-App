# Clubix - Part 2 (JavaFX GUI)
Sports Club Management System. The GUI for the club app (working title in the blueprint: ClubHub).
Name: **Clubix** - tagline "Join. Play. Compete."

The GUI talks to Part 1 only through `ClubManager`. Part 1 sources are included in `src/clubhub` (unchanged).

## Easiest way to run: IntelliJ with Maven (no setup needed)
1. File > Open and pick this folder (the one with `pom.xml`). IntelliJ imports it as a
   Maven project on its own - wait for the progress bar at the bottom to finish.
2. Open `src/pulsearena/Main.java` and click the green arrow next to `main`, or open the
   Maven tool window on the right: clubix > Plugins > javafx > double-click `javafx:run`.
No VM options and no JavaFX SDK download: Maven fetches JavaFX by itself.

From a terminal with Maven installed it is just:

    mvn javafx:run

## Requirements (only for the non-Maven way)
- JDK 11 or newer
- JavaFX SDK 17 or newer (https://openjfx.io). Unzip it and note the `lib` folder, for example `C:\javafx-sdk-17\lib` or `/opt/javafx-sdk-17/lib`.

## Compile and run (command line, no Maven)
Linux / macOS:

    export PATH_TO_FX=/opt/javafx-sdk-17/lib
    mkdir -p out
    javac --module-path $PATH_TO_FX --add-modules javafx.controls -d out src/clubhub/*.java src/pulsearena/*.java
    java --module-path $PATH_TO_FX --add-modules javafx.controls -cp out:resources pulsearena.PulseArenaApp

Windows (cmd):

    set PATH_TO_FX=C:\javafx-sdk-17\lib
    mkdir out
    javac --module-path %PATH_TO_FX% --add-modules javafx.controls -d out src\clubhub\*.java src\pulsearena\*.java
    java --module-path %PATH_TO_FX% --add-modules javafx.controls -cp out;resources pulsearena.PulseArenaApp

`run.sh` / `run.bat` do the same (set the JavaFX path first).

Add `--empty` at the end of the run command to start with no demo data.

## IntelliJ / Eclipse without Maven
1. New Java project, add `src` as the source folder and `resources` as a resource folder (so `/logo.png` and `/style.css` are on the classpath).
2. Add the JavaFX SDK `lib` folder as a library.
3. Open `src/pulsearena/Main.java` and run it - the `Main` launcher class starts the app from the classpath, so you do not need any VM options.
   (Or run main class `pulsearena.PulseArenaApp` with VM options `--module-path <path to javafx lib> --add-modules javafx.controls`.)

## Logo
`resources/logo.png` is loaded by `Branding.java` and shown on the login screen, the sidebar and the window icon. If the file is missing the app draws a simple fallback badge. `assets/` holds the logo with the name (`logo-wordmark.png`) for the report or slides.

## Login
Username `admin`, password `admin123` (constants in `LoginView.java`).

## Who owns what (same slices as Part 1)
| Slice | Files | Errors handled |
|---|---|---|
| S1 Activities | ActivitiesView, ActivityFormDialog | ActivityFullException, numeric validation |
| S2 Members | RegisterMemberView, MembersView, MemberProfileCard, MemberExtras | MemberNotFoundException, inline field errors |
| S3 Coaches and timetable | CoachesView, TimetableView (Add Slot uses ActivityFormDialog) | ScheduleConflictException (warning + red cell) |
| S4 Enrollment and payments | EnrollView, PaymentView, HistoryView | InvalidPaymentException, ActivityFullException |
| S5 Shell | PulseArenaApp, Main, LoginView, Shell, DashboardView, AlertHelper, Branding, SeedData, style.css | one central handler for ClubException |

Shared helpers: BaseView, Refreshable, Fmt, Ids, TimePicker.

## Notes
- Currency is shown as EGP in `Fmt.money`.
- Part 1's `ClubManager` has no delete/update methods for activities or members, so there is no Edit Activity or Delete Member. Members can edit name, phone and e-mail (setters in Person); activities can be added and viewed. Add `removeActivity` / `removeMember` to ClubManager if your team wants delete.
- `ClubManager.enroll` charges the activity fee when it enrolls, so the "Activity fee" option on the Payments screen enrolls and pays in one step.
- The date of birth from the DatePicker is kept in `MemberExtras` (GUI only), because Part 1's Member does not store it.

## Theme
Black, red and white with a touch of yellow. Everything is in `resources/style.css` (colours at the top of the file).
Hover, press and page-change animations are in `src/pulsearena/Fx.java`.
Note: the JavaFX 21 in the pom needs JDK 17 or newer to run (the code itself compiles with release 11).

## ClubPulse GUI (user-supplied)
`src/clubpulse/ClubPulseApp.java` is the single-class GUI written by the user, fitted to the Part 1 `clubhub` API.
Run it from IntelliJ: right-click `src/clubpulse/Main.java` > Run (login admin / 1234). The Clubix app still starts from `pulsearena.Main`.
Its theme is `resources/clubpulse.css` and its logo is `resources/clubpulse-logo.png` (JavaFX 17+ and JDK 17+ recommended).
Changes made to fit Part 1: getTitle -> getName, getMemberId -> getId, enrollMemberInActivity -> enroll(memberId, activityId),
Schedule built from DayOfWeek and LocalTime, ids added to coaches and activities, switch expressions replaced by if/else (release 11),
and the dropped "||" operators restored. Extra list, dropdown and active-menu styles were added at the end of the CSS.
