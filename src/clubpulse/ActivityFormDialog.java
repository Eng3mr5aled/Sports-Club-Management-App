package clubpulse;

import clubhub.*;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.function.Consumer;

/**
 * [S1/S3] Add Activity form (fields change per type). In slot mode (opened from the timetable)
 * the type is fixed to Group Class. A schedule clash keeps the dialog open and reports the clashing activity.
 */
public final class ActivityFormDialog {
    private ActivityFormDialog() {}

    public static void open(ClubManager club, boolean slotMode, Consumer<SportsActivity> onClash, Runnable onDone) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle(slotMode ? "Add Slot" : "Add Activity");
        dlg.setHeaderText(slotMode ? "Add a class to the weekly timetable" : "Create a new activity");
        java.net.URL css = ActivityFormDialog.class.getResource("/clubpulse-full.css");
        if (css != null) dlg.getDialogPane().getStylesheets().add(css.toExternalForm());

        TextField name = new TextField();
        name.setPromptText("e.g. Evening Yoga");
        ChoiceBox<String> type = new ChoiceBox<>(
                FXCollections.observableArrayList("Group Class", "Personal Training", "Tournament"));
        type.setValue("Group Class");
        type.setDisable(slotMode);
        ComboBox<Coach> coach = new ComboBox<>(FXCollections.observableArrayList(club.getCoaches()));
        coach.setPromptText("Choose a coach");
        coach.setMaxWidth(Double.MAX_VALUE);
        ComboBox<DayOfWeek> day = new ComboBox<>(FXCollections.observableArrayList(DayOfWeek.values()));
        day.setValue(DayOfWeek.MONDAY);
        TimePicker start = new TimePicker(LocalTime.of(18, 0));
        TimePicker end = new TimePicker(LocalTime.of(19, 0));
        TextField venue = new TextField();
        venue.setPromptText("e.g. Studio");
        TextField capacity = new TextField("15");
        TextField fee = new TextField();
        Label capLabel = new Label("Capacity");
        Label feeLabel = new Label("Base fee (EGP)");
        Label error = new Label();
        error.getStyleClass().add("field-error");
        Label note = new Label();
        note.setStyle("-fx-text-fill: #94A3B8;");

        Runnable adapt = () -> {
            boolean personal = "Personal Training".equals(type.getValue());
            boolean tour = "Tournament".equals(type.getValue());
            capacity.setDisable(personal);
            capLabel.setDisable(personal);
            fee.setDisable(personal);
            feeLabel.setDisable(personal);
            feeLabel.setText(tour ? "Entry fee (EGP)" : "Base fee (EGP)");
            note.setText(personal ? "Personal training: 1 place, fee = coach rate x hours." :
                    tour ? "Tournament: entry fee plus " + Fmt.money(Tournament.INSURANCE) + " insurance." : "");
        };
        type.setOnAction(e -> adapt.run());
        adapt.run();

        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(14));
        int r = 0;
        g.addRow(r++, new Label("Name"), name);
        g.addRow(r++, new Label("Type"), type);
        g.addRow(r++, new Label("Coach"), coach);
        g.addRow(r++, new Label("Day"), day);
        g.addRow(r++, new Label("Start"), start);
        g.addRow(r++, new Label("End"), end);
        g.addRow(r++, new Label("Venue"), venue);
        g.addRow(r++, capLabel, capacity);
        g.addRow(r++, feeLabel, fee);
        g.add(note, 0, r++, 2, 1);
        g.add(error, 0, r, 2, 1);
        dlg.getDialogPane().setContent(g);
        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        dlg.getDialogPane().lookupButton(save).addEventFilter(ActionEvent.ACTION, ev -> {
            error.setText("");
            try {
                if (name.getText().trim().isEmpty()) throw new IllegalArgumentException("Please enter a name.");
                if (coach.getValue() == null) throw new IllegalArgumentException("Please choose a coach.");
                if (venue.getText().trim().isEmpty()) throw new IllegalArgumentException("Please enter a venue.");
                Schedule sch = new Schedule(day.getValue(), start.getTime(), end.getTime(), venue.getText().trim());
                String id = Ids.next("A", club.getActivities(), SportsActivity::getId);
                SportsActivity a;
                if ("Personal Training".equals(type.getValue())) {
                    a = new PersonalTraining(id, name.getText().trim(), coach.getValue(), sch);
                } else {
                    int cap = parseInt(capacity.getText());
                    double f = parseMoney(fee.getText());
                    a = "Tournament".equals(type.getValue())
                            ? new Tournament(id, name.getText().trim(), coach.getValue(), sch, cap, f)
                            : new GroupClass(id, name.getText().trim(), coach.getValue(), sch, cap, f);
                }
                try {
                    club.addActivity(a);
                } catch (ScheduleConflictException ex) {
                    if (onClash != null)
                        for (SportsActivity other : club.getActivities())
                            if (a.conflictsWith(other)) { onClash.accept(other); break; }
                    AlertHelper.handle(ex);
                    ev.consume();
                    return;
                }
                onDone.run();
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
                ev.consume();
            }
        });
        dlg.showAndWait();
    }

    private static int parseInt(String s) {
        try {
            int v = Integer.parseInt(s.trim());
            if (v <= 0) throw new IllegalArgumentException("Capacity must be a positive whole number.");
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Capacity must be a whole number.");
        }
    }

    private static double parseMoney(String s) {
        try {
            double v = Double.parseDouble(s.trim());
            if (v < 0) throw new IllegalArgumentException("Fee cannot be negative.");
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Fee must be a number, for example 80 or 99.5.");
        }
    }
}
