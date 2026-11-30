# ClubPulse - Part 2 (JavaFX GUI)
Sports Club Management System. The GUI for the club app (working title in the blueprint: ClubHub).
Name: **ClubPulse**.

The GUI talks to Part 1 only through `ClubManager`. Part 1 sources are included in `src/clubhub`; the one change there is that `ClubManager.enroll` records no payment for a free activity.

## Easiest way to run: IntelliJ with Maven (no setup needed)
1. File > Open and pick this folder (the one with `pom.xml`). IntelliJ imports it as a
   Maven project on its own - wait for the progress bar at the bottom to finish.
2. Open `src/clubpulse/Main.java` and click the green arrow next to `main`, or open the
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
    javac --module-path $PATH_TO_FX --add-modules javafx.controls -d out src/clubhub/*.java src/clubpulse/*.java
    java --module-path $PATH_TO_FX --add-modules javafx.controls -cp out:resources clubpulse.ClubPulseApp

Windows (cmd):

    set PATH_TO_FX=C:\javafx-sdk-17\lib
    mkdir out
    javac --module-path %PATH_TO_FX% --add-modules javafx.controls -d out src\clubhub\*.java src\clubpulse\*.java
    java --module-path %PATH_TO_FX% --add-modules javafx.controls -cp out;resources clubpulse.ClubPulseApp

`run.sh` / `run.bat` do the same (set the JavaFX path first).

Add `--empty` at the end of the run command to start with no demo data.

## IntelliJ / Eclipse without Maven
1. New Java project, add `src` as the source folder and `resources` as a resource folder (so `/fonts` is on the classpath).
2. Add the JavaFX SDK `lib` folder as a library.
3. Open `src/clubpulse/Main.java` and run it - the `Main` launcher class starts the app from the classpath, so you do not need any VM options.
   (Or run main class `clubpulse.ClubPulseApp` with VM options `--module-path <path to javafx lib> --add-modules javafx.controls`.)

## Login
Username `admin`, password `1234` (constants in `src/clubpulse/LoginPane.java`).

## Who owns what (same slices as Part 1)
| Slice | Files | Errors handled |
|---|---|---|
| S1 Activities | ActivitiesPage, ActivityForm, ActivityDetails | numeric and time validation under each box |
| S2 Members | MembersPage, MemberList, RegisterPage, MemberExtras | inline field errors, rejected edits change nothing |
| S3 Coaches and timetable | CoachesPage, TimetablePage (adding a slot uses ActivityForm) | ScheduleConflictException (message + red session) |
| S4 Enrollment and payments | EnrollPage, ActivityList, PaymentsPage, ReceiptBox, HistoryPage | InvalidPaymentException, ActivityFullException |
| S5 Shell | ClubPulseApp, Main, LoginPane, MainPane, DashboardPage, SeedData | one central method, `MainPane.showError` |

Shared building blocks: Page, Theme, StyledButton, Chips, ClickableBox, Field, Card, Banner, Avatar, LogoMark,
PitchPane, MeterBar, ClockTask, Input, Fmt, Ids.

## Notes
- Currency is shown as EGP in `Fmt.money`.
- Part 1's `ClubManager` has no delete/update methods for activities or members, so there is no Edit Activity or Delete Member. Members can edit name, phone and e-mail (setters in Person); activities can be added and viewed. Add `removeActivity` / `removeMember` to ClubManager if your team wants delete.
- `ClubManager.enroll` charges the activity fee when it enrolls, so the "Activity fee" option on the Payments screen enrolls and pays in one step.
- The optional date of birth is kept in `MemberExtras` (GUI only), because Part 1's Member does not store it.

## ClubPulse interface
- Colours and text styles are in `Theme.java`. There is no CSS file for ClubPulse.
- The font is Manrope, in `resources/fonts` (SIL Open Font License).
- The pitch, the logo, the initials circles and the bars are drawn with shapes.
- Popups are drawn on top of the window (`MainPane`, a StackPane). Escape closes them.

## Where each lecture topic is used
| Lecture topic | Look at |
|---|---|
| Application, Stage, Scene | `ClubPulseApp` |
| Shapes and property binding | `PitchPane`, `MeterBar`, `LogoMark` |
| Panes: StackPane, BorderPane, HBox, VBox, FlowPane, GridPane | `Avatar`, `MainPane`, `Page`, `ActivitiesPage`, `RegisterPage` |
| Inner class handler | `MainPane.MenuHandler` |
| Anonymous inner class handler | Escape key in the `MainPane` constructor |
| Lambda handlers | every page |
| Classes that extend panes | `Card`, `Banner`, `ClickableBox`, `MemberList` |
| Mouse and key events | `ClickableBox`, `StyledButton` |
| Listeners on properties | `MemberList` (live search), `Field` |
| Thread, Runnable, sleep, interrupt, `Platform.runLater` | `ClockTask` (header clock), `MainPane.toast` |

Used here but not in those lecture slides: `PasswordField`, `ScrollPane`, `setStyle` strings, fonts,
and the `Rectangle` and `Polyline` shapes.

Note: the JavaFX 21 in the pom needs JDK 17 or newer to run (the code itself compiles with release 11).

## Older interface
`src/pulsearena` holds the earlier Clubix GUI (main class `pulsearena.Main`, login admin / admin123, theme `resources/style.css`).
