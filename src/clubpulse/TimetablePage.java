package clubpulse;

import clubhub.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;

/** [S3] The week as seven columns. A slot that blocks a new one is shown in red. */
public class TimetablePage extends Page {
    private String coachId;      // null means all coaches
    private String clashingId;   // the activity that blocked the last attempt

    public TimetablePage(MainPane app) {
        super(app);
    }

    @Override
    public void refresh() {
        StyledButton add = StyledButton.primary("Add time slot");
        add.setOnAction(e -> {
            clashingId = null;
            ActivityForm.open(app, "Add time slot", other -> {
                clashingId = other.getId();
                coachId = null; // show everyone so the clash is visible
                refresh();
            });
        });

        // coach filter
        ArrayList<Coach> coaches = new ArrayList<>(club.getCoaches());
        Chips filter = new Chips("All coaches");
        filter.select(0);
        for (int i = 0; i < coaches.size(); i++) {
            filter.add(coaches.get(i).getName());
            if (coaches.get(i).getId().equals(coachId)) filter.select(i + 1);
        }
        filter.setOnChange(() -> {
            coachId = filter.getSelected() == 0 ? null : coaches.get(filter.getSelected() - 1).getId();
            refresh();
        });

        HBox week = new HBox(8);
        int shown = 0;
        for (DayOfWeek day : DayOfWeek.values()) {
            boolean today = day == LocalDate.now().getDayOfWeek();
            Label heading = Theme.colored(Fmt.day(day), Theme.bold(12.5), today ? Theme.WHITE : Theme.INK);
            heading.setMaxWidth(Double.MAX_VALUE);
            heading.setAlignment(Pos.CENTER);
            heading.setStyle("-fx-text-fill: " + (today ? Theme.WHITE : Theme.INK)
                    + "; -fx-background-color: " + (today ? Theme.NAVY : Theme.CREAM)
                    + "; -fx-background-radius: 10; -fx-padding: 9 2 9 2;");

            VBox column = new VBox(8, heading);
            column.setStyle("-fx-background-color: #e3e8f2; -fx-background-radius: 14;");
            column.setPadding(new Insets(6));
            column.setMinHeight(390);
            column.setMinWidth(0);
            column.setPrefWidth(100); // equal preferred widths give seven equal columns

            for (SportsActivity a : club.getActivitiesSorted()) {
                if (a.getSchedule().getDay() != day) continue;
                if (coachId != null && !a.getCoach().getId().equals(coachId)) continue;
                column.getChildren().add(session(a));
                shown++;
            }
            week.getChildren().add(grow(column));
        }

        String count = shown == 1 ? "1 session shown." : shown + " sessions shown.";
        getChildren().setAll(new Banner("Weekly timetable", count + " Choose a session for its details.", add),
                filter, week,
                row(18, legend("Group class", Theme.BLUE), legend("Personal training", Theme.TEAL),
                        legend("Tournament", Theme.PLUM)));
        if (clashingId != null) {
            SportsActivity other = club.findActivity(clashingId);
            Label note = Theme.colored("The red session, " + other.getName() + ", clashes with the slot you tried to add.",
                    Theme.bold(12.5), Theme.RED);
            getChildren().add(2, note);
        }
    }

    private ClickableBox session(SportsActivity a) {
        boolean clash = a.getId().equals(clashingId);
        String color = clash ? Theme.RED : Theme.colorOf(a);
        Label name = Theme.strong(a.getName());
        name.setWrapText(true);
        VBox content = new VBox(4,
                new Rectangle(22, 4, Color.web(color)),
                Theme.colored(a.getSchedule().getStart() + " - " + a.getSchedule().getEnd(), Theme.bold(11.5), color),
                name,
                Theme.muted(a.getSchedule().getVenue()),
                Theme.muted(a.getCoach().getName()));
        content.setMinWidth(0);
        ClickableBox box = new ClickableBox(content);
        box.setOnChoose(() -> ActivityDetails.open(app, a));
        box.setInnerPadding(8); // the columns are narrow
        box.setWarning(clash);
        return box;
    }

    private HBox legend(String text, String color) {
        return row(7, new Circle(5, Color.web(color)), Theme.muted(text));
    }
}
