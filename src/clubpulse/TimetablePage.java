package clubpulse;

import clubhub.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;

/** [S3] The week as seven columns with per-day quick-add, coach/type filters, and Sort button. */
public class TimetablePage extends Page {
    private final SortButton sortBtn = new SortButton(true);
    private String coachId;      // null means all coaches
    private int typeIndex = 0;   // 0 = all, 1 = group, 2 = personal, 3 = tournament
    private String clashingId;   // the activity that blocked the last attempt

    public TimetablePage(MainPane app) {
        super(app);
        sortBtn.select(SortMode.TIME_ASC);
        sortBtn.setOnChange(this::refresh);
    }

    /** Pre-filters the timetable to one coach (used when jumping from Coaches or ActivityDetails). */
    public void filterByCoach(String coachId) {
        this.coachId = coachId;
        this.clashingId = null;
    }

    @Override
    public void refresh() {
        StyledButton add = StyledButton.primary("Add time slot");
        add.setOnAction(e -> openAddSlot(null));

        // coach filter
        ArrayList<Coach> coaches = new ArrayList<>(club.getCoaches());
        Chips coachFilter = new Chips("All coaches");
        coachFilter.select(0);
        for (int i = 0; i < coaches.size(); i++) {
            coachFilter.add(coaches.get(i).getName());
            if (coaches.get(i).getId().equals(coachId)) coachFilter.select(i + 1);
        }
        coachFilter.setOnChange(() -> {
            coachId = coachFilter.getSelected() == 0 ? null : coaches.get(coachFilter.getSelected() - 1).getId();
            refresh();
        });

        // interactive type filter pills
        Chips typeFilter = new Chips("All types", "Group class", "Personal training", "Tournament");
        typeFilter.select(typeIndex);
        typeFilter.setOnChange(() -> {
            typeIndex = typeFilter.getSelected();
            refresh();
        });

        HBox week = new HBox(8);
        int shown = 0;
        for (DayOfWeek day : DayOfWeek.values()) {
            boolean today = day == LocalDate.now().getDayOfWeek();
            Label dayLabel = Theme.colored(Fmt.day(day), Theme.bold(12.5), today ? Theme.WHITE : Theme.INK);

            StyledButton quickAdd = today ? StyledButton.onDark("+") : StyledButton.secondary("+");
            quickAdd.compact(new Insets(1, 7, 1, 7), 12);
            quickAdd.setTooltip(new Tooltip("Add slot on " + Fmt.day(day)));
            quickAdd.setOnAction(e -> openAddSlot(day));

            HBox heading = row(4, dayLabel, space(), quickAdd);
            heading.setPadding(new Insets(6, 6, 6, 10));
            heading.setBackground(Theme.fill(today ? Theme.NAVY : Theme.CREAM, 10));

            VBox column = new VBox(8, heading);
            column.setBackground(Theme.fill("#e3e8f2", 14));
            column.setPadding(new Insets(6));
            column.setMinHeight(390);
            column.setMinWidth(0);
            column.setPrefWidth(100); // equal preferred widths give seven equal columns

            for (SportsActivity a : club.getActivitiesSorted(sortBtn.activityComparator())) {
                if (a.getSchedule().getDay() != day) continue;
                if (coachId != null && !a.getCoach().getId().equals(coachId)) continue;
                if (!matchesType(a)) continue;
                column.getChildren().add(session(a));
                shown++;
            }
            week.getChildren().add(grow(column));
        }

        String count = shown == 1 ? "1 session shown." : shown + " sessions shown.";
        getChildren().setAll(new Banner("Weekly timetable", count + " Choose a session for details or click + on any day.", add),
                row(12, coachFilter, space(), typeFilter, sortBtn),
                week);
        if (clashingId != null) {
            SportsActivity other = club.findActivity(clashingId);
            Label note = Theme.colored("The red session, " + other.getName() + ", clashes with the slot you tried to add.",
                    Theme.bold(12.5), Theme.RED);
            getChildren().add(2, note);
        }
    }

    private void openAddSlot(DayOfWeek day) {
        clashingId = null;
        ActivityForm.open(app, "Add time slot", day, other -> {
            clashingId = other.getId();
            coachId = null; // show everyone so the clash is visible
            typeIndex = 0;
            refresh();
        });
    }

    private boolean matchesType(SportsActivity a) {
        if (typeIndex == 1) return a instanceof GroupClass;
        if (typeIndex == 2) return a instanceof PersonalTraining;
        if (typeIndex == 3) return a instanceof Tournament;
        return true;
    }

    private ClickableBox session(SportsActivity a) {
        boolean clash = a.getId().equals(clashingId);
        String color = clash ? Theme.RED : Theme.colorOf(a);
        Label name = Theme.strong(a.getName());
        name.setWrapText(true);

        Label capacityBadge = a.isFull()
                ? Theme.tag(a.getEnrolledCount() + "/" + a.getCapacity() + " Full", Theme.RED)
                : Theme.tag(a.getEnrolledCount() + "/" + a.getCapacity(), color);

        HBox topRow = row(6, new Rectangle(22, 4, Color.web(color)), space(), capacityBadge);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(4,
                topRow,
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
}
