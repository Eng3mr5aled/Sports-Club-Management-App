package clubpulse;

import clubhub.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Consumer;

/** [S1, S3] The popup form that adds an activity with live clash detection and live fee preview. */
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
    private final Label personalPreview = Theme.colored("", Theme.bold(12.5), Theme.INK);
    private final VBox personalBox = new VBox(3);
    private final HBox numbers = new HBox(12);
    private final Label liveStatus = Theme.colored("", Theme.bold(12.5), Theme.RED);
    private final HBox statusBanner = new HBox(8, liveStatus);
    private final StyledButton addButton = StyledButton.primary("Add activity");

    public static void open(MainPane app, String title, Consumer<SportsActivity> onClash) {
        open(app, title, null, onClash);
    }

    public static void open(MainPane app, String title, DayOfWeek initialDay, Consumer<SportsActivity> onClash) {
        if (app.getClub().getCoaches().isEmpty()) {
            app.showMessage("Add a coach first", "Every activity needs a coach. Add one on the Coaches screen.");
            return;
        }
        app.openPopup(new ActivityForm(app, title, initialDay, onClash), 740);
    }

    private ActivityForm(MainPane app, String title, DayOfWeek initialDay, Consumer<SportsActivity> onClash) {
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
        day.select(initialDay == null ? 0 : initialDay.ordinal());

        type.setOnChange(() -> {
            showFieldsForType();
            updateLiveFeedback();
        });
        coach.setOnChange(this::updateLiveFeedback);
        day.setOnChange(this::updateLiveFeedback);
        start.getInput().textProperty().addListener((o, a, b) -> updateLiveFeedback());
        end.getInput().textProperty().addListener((o, a, b) -> updateLiveFeedback());
        venue.getInput().textProperty().addListener((o, a, b) -> updateLiveFeedback());

        for (Field field : new Field[]{name, venue, start, end, capacity, fee}) {
            HBox.setHgrow(field, Priority.ALWAYS);
            field.setPrefWidth(160);
        }

        personalPreview.setWrapText(true);
        personalBox.getChildren().addAll(
                Theme.colored("LIVE FEE PREVIEW", Theme.bold(10.5), Theme.ORANGE),
                personalPreview);
        personalBox.setPadding(new Insets(10, 12, 10, 12));
        personalBox.setPrefWidth(332);
        Theme.styleBox(personalBox, Theme.PALE_LILAC, "#d8ccef", 10);
        HBox.setHgrow(personalBox, Priority.ALWAYS);

        liveStatus.setWrapText(true);
        statusBanner.setAlignment(Pos.CENTER_LEFT);
        statusBanner.setPadding(new Insets(9, 12, 9, 12));
        statusBanner.setVisible(false);
        statusBanner.setManaged(false);

        showFieldsForType();
        updateLiveFeedback();

        StyledButton cancel = StyledButton.secondary("Cancel");
        cancel.setOnAction(e -> app.closePopup());
        addButton.setDefaultButton(true);
        addButton.setOnAction(e -> save());
        HBox buttons = new HBox(10, cancel, addButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(numbers, Priority.ALWAYS);
        numbers.setPrefWidth(332);
        getChildren().addAll(type,
                labelled("Coach", coach),
                labelled("Day", day),
                new HBox(12, name, venue),
                new HBox(12, start, end, numbers),
                statusBanner, buttons);
    }

    private VBox labelled(String caption, Chips chips) {
        return new VBox(5, Theme.colored(caption, Theme.bold(12), Theme.MUTED), chips);
    }

    private void showFieldsForType() {
        numbers.getChildren().clear();
        if (type.getSelected() == 1) {
            numbers.getChildren().add(personalBox);
        } else {
            fee.getChildren().set(0, Theme.colored(type.getSelected() == 2 ? "Entry fee (EGP)" : "Fee (EGP)",
                    Theme.bold(12), Theme.MUTED));
            numbers.getChildren().addAll(capacity, fee);
        }
    }

    /** Updates live fee preview (for personal training) and live schedule clash indicator. */
    private void updateLiveFeedback() {
        Coach chosen = coaches.get(coach.getSelected());
        LocalTime from = tryParseTime(start.getText());
        LocalTime to = tryParseTime(end.getText());
        boolean validRange = from != null && to != null && to.isAfter(from);

        if (type.getSelected() == 1) {
            if (validRange) {
                double hours = (to.toSecondOfDay() - from.toSecondOfDay()) / 3600.0;
                double estimated = chosen.getHourlyRate() * hours;
                personalPreview.setText(Fmt.money(estimated) + String.format(Locale.US,
                        "  (%.1f hr x %s/hr, 1 place)", hours, Fmt.money(chosen.getHourlyRate())));
            } else {
                personalPreview.setText("Enter valid start and end times to preview fee ("
                        + Fmt.money(chosen.getHourlyRate()) + "/hr).");
            }
        }

        start.setHighlightError(false);
        end.setHighlightError(false);
        addButton.setDisable(false);

        if (!validRange) {
            statusBanner.setVisible(false);
            statusBanner.setManaged(false);
            return;
        }

        DayOfWeek selectedDay = DayOfWeek.values()[day.getSelected()];
        String venueText = venue.getText().isEmpty() ? "_preview_" : venue.getText();
        Schedule candidate = new Schedule(selectedDay, from, to, venueText);

        SportsActivity clash = null;
        for (SportsActivity other : club.getActivities()) {
            if (!candidate.overlaps(other.getSchedule())) continue;
            boolean sameCoach = chosen.equals(other.getCoach());
            boolean sameVenue = !venue.getText().isEmpty()
                    && venue.getText().equalsIgnoreCase(other.getSchedule().getVenue());
            if (sameCoach || sameVenue) {
                clash = other;
                break;
            }
        }

        statusBanner.setVisible(true);
        statusBanner.setManaged(true);
        if (clash != null) {
            liveStatus.setText("Live clash detected: overlaps with " + clash.getName()
                    + " (" + Fmt.slot(clash.getSchedule()) + ", " + clash.getSchedule().getVenue()
                    + ") - change time, coach, or venue.");
            liveStatus.setTextFill(Theme.parseColor(Theme.RED));
            Theme.styleBox(statusBanner, "#fdecec", Theme.RED, 10);
            start.setHighlightError(true);
            end.setHighlightError(true);
            addButton.setDisable(true);
        } else {
            liveStatus.setText("Slot available for " + chosen.getName() + " on " + Fmt.day(selectedDay)
                    + " (" + from + " - " + to + ").");
            liveStatus.setTextFill(Theme.parseColor(Theme.PITCH));
            Theme.styleBox(statusBanner, "#eef7e3", Theme.PITCH, 10);
        }
    }

    private LocalTime tryParseTime(String text) {
        try {
            return Input.time(text, "Time");
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void save() {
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
            liveStatus.setText("Schedule clash: " + e.getMessage() + ". Change the time, venue or coach.");
            liveStatus.setTextFill(Theme.parseColor(Theme.RED));
            Theme.styleBox(statusBanner, "#fdecec", Theme.RED, 10);
            statusBanner.setVisible(true);
            statusBanner.setManaged(true);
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
