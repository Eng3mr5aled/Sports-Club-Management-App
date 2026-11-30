package clubpulse;

import clubhub.*;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.function.Consumer;

/** [S1, S3] The popup form that adds an activity (a new slot in the weekly timetable). */
public class ActivityForm extends Card {
    private final MainPane app;
    private final ClubManager club;
    private final ArrayList<Coach> coaches;
    private final Consumer<SportsActivity> onClash; // told which activity is in the way

    private final Chips type = new Chips("Group class", "Personal training", "Tournament");
    private final Field name = new Field("Name", "Evening Swim");
    private final Field venue = new Field("Venue", "Pool");
    private final Chips coach = new Chips();
    private final Chips day = new Chips();
    private final Field start = new Field("Starts", "18:00");
    private final Field end = new Field("Ends", "19:00");
    private final Field capacity = new Field("Places", "12");
    private final Field fee = new Field("Fee (EGP)", "80");
    private final Label personalNote = Theme.muted(
            "Personal training has one place. Its fee is the coach's hourly rate times the length.");
    private final HBox numbers = new HBox(12);
    private final Label error = Theme.colored("", Theme.bold(12.5), Theme.RED);

    public static void open(MainPane app, String title, Consumer<SportsActivity> onClash) {
        if (app.getClub().getCoaches().isEmpty()) {
            app.showMessage("Add a coach first", "Every activity needs a coach. Add one on the Coaches screen.");
            return;
        }
        app.openPopup(new ActivityForm(app, title, onClash), 740);
    }

    private ActivityForm(MainPane app, String title, Consumer<SportsActivity> onClash) {
        super(title);
        this.app = app;
        this.club = app.getClub();
        this.onClash = onClash;
        this.coaches = new ArrayList<>(club.getCoaches());

        for (Coach c : coaches) coach.add(c.getName());
        for (DayOfWeek d : DayOfWeek.values()) day.add(Fmt.shortDay(d));
        day.setHgap(6);
        type.select(0);
        coach.select(0);
        day.select(0);
        type.setOnChange(this::showFieldsForType);

        for (Field field : new Field[]{name, venue, start, end, capacity, fee}) {
            HBox.setHgrow(field, Priority.ALWAYS);
            field.setPrefWidth(160);
        }
        personalNote.setPrefWidth(332); // as wide as the two boxes it replaces
        HBox.setHgrow(personalNote, Priority.ALWAYS);
        error.setWrapText(true);
        showFieldsForType();

        StyledButton cancel = StyledButton.secondary("Cancel");
        cancel.setOnAction(e -> app.closePopup());
        StyledButton add = StyledButton.primary("Add activity");
        add.setDefaultButton(true);
        add.setOnAction(e -> save());
        HBox buttons = new HBox(10, cancel, add);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(numbers, Priority.ALWAYS);
        numbers.setPrefWidth(332);
        getChildren().addAll(type,
                labelled("Coach", coach),
                labelled("Day", day),
                new HBox(12, name, venue),
                new HBox(12, start, end, numbers),
                error, buttons);
    }

    private VBox labelled(String caption, Chips chips) {
        return new VBox(5, Theme.colored(caption, Theme.bold(12), Theme.MUTED), chips);
    }

    private void showFieldsForType() {
        numbers.getChildren().clear();
        if (type.getSelected() == 1) {
            numbers.getChildren().add(personalNote);
        } else {
            fee.getChildren().set(0, Theme.colored(type.getSelected() == 2 ? "Entry fee (EGP)" : "Fee (EGP)",
                    Theme.bold(12), Theme.MUTED));
            numbers.getChildren().addAll(capacity, fee);
        }
    }

    private void save() {
        error.setText("");
        boolean ok = true;
        if (name.getText().isEmpty()) {
            name.setError("Give the activity a name.");
            ok = false;
        }
        if (venue.getText().isEmpty()) {
            venue.setError("Say where it takes place.");
            ok = false;
        }
        LocalTime from = readTime(start, "The start time");
        LocalTime to = readTime(end, "The end time");
        if (from != null && to != null && !to.isAfter(from)) {
            end.setError("The end time must be after the start time.");
            to = null;
        }
        int places = 0;
        double price = 0;
        if (type.getSelected() != 1) {
            try {
                places = Input.capacity(capacity.getText());
            } catch (IllegalArgumentException e) {
                capacity.setError(e.getMessage());
                ok = false;
            }
            try {
                price = Input.amount(fee.getText(), "The fee");
            } catch (IllegalArgumentException e) {
                fee.setError(e.getMessage());
                ok = false;
            }
        }
        if (!ok || from == null || to == null) return;

        String id = Ids.next("A", club.getActivities(), a -> a.getId());
        Schedule slot = new Schedule(DayOfWeek.values()[day.getSelected()], from, to, venue.getText());
        Coach chosen = coaches.get(coach.getSelected());
        SportsActivity activity;
        if (type.getSelected() == 0) {
            activity = new GroupClass(id, name.getText(), chosen, slot, places, price);
        } else if (type.getSelected() == 1) {
            activity = new PersonalTraining(id, name.getText(), chosen, slot);
        } else {
            activity = new Tournament(id, name.getText(), chosen, slot, places, price);
        }

        try {
            club.addActivity(activity);
            app.closePopup();
            app.refresh();
            app.toast("Added " + activity.getName());
        } catch (ScheduleConflictException e) {
            error.setText("Schedule clash: " + e.getMessage() + ". Change the time, venue or coach.");
            for (SportsActivity other : club.getActivities()) {
                if (activity.conflictsWith(other)) {
                    if (onClash != null) onClash.accept(other);
                    break;
                }
            }
        }
    }

    /** Returns null and shows the message under the box if the time is not valid. */
    private LocalTime readTime(Field field, String what) {
        try {
            return Input.time(field.getText(), what);
        } catch (IllegalArgumentException e) {
            field.setError(e.getMessage());
            return null;
        }
    }
}
