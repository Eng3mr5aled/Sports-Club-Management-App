package clubpulse;

import clubhub.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;

/** [S3] Weekly timetable: GridPane of days x hours with coloured Labels. A clash highlights the clashing cell. */
public class TimetableView extends BaseView {
    private final VBox root;
    private final GridPane grid = new GridPane();
    private final ComboBox<Coach> coachFilter = new ComboBox<>();
    private String clashId;
    private boolean refreshing;

    public TimetableView(ClubManager club, Runnable onChange) {
        super(club, onChange);
        coachFilter.setPromptText("Filter by coach");
        coachFilter.setButtonCell(new ListCell<Coach>() {
            @Override protected void updateItem(Coach it, boolean empty) {
                super.updateItem(it, empty);
                setText(empty || it == null ? "Filter by coach" : it.toString());
                setStyle(empty || it == null ? "-fx-text-fill: #94A3B8;" : "");
            }
        });
        coachFilter.setOnAction(e -> { if (!refreshing) refresh(); });
        Button all = new Button("Show all");
        all.setOnAction(e -> { coachFilter.setValue(null); refresh(); });
        Button add = new Button("+ Add Slot");
        add.getStyleClass().add("primary-button");
        add.setOnAction(e -> {
            clashId = null;
            ActivityFormDialog.open(club, true, other -> clashId = other.getId(), onChange);
            refresh();
        });
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox bar = new HBox(10, coachFilter, all, sp, legend(), add);
        bar.setAlignment(Pos.CENTER_LEFT);
        grid.setHgap(4);
        grid.setVgap(4);
        VBox card = new VBox(grid);
        card.getStyleClass().add("card");
        ScrollPane sc = new ScrollPane(card);
        sc.setFitToWidth(true);
        VBox.setVgrow(sc, Priority.ALWAYS);
        root = page("Weekly Timetable", "Hover a cell for details. Red means a clash.", bar, sc);
        refresh();
    }

    private HBox legend() {
        HBox h = new HBox(8, chip("Group", "cell-group"), chip("Personal", "cell-personal"), chip("Tournament", "cell-tournament"));
        h.setAlignment(Pos.CENTER);
        return h;
    }

    private Label chip(String t, String style) {
        Label l = new Label(t);
        l.getStyleClass().add(style);
        l.setPadding(new Insets(3, 10, 3, 10));
        return l;
    }

    @Override public void refresh() {
        Coach keep = coachFilter.getValue();
        refreshing = true;
        coachFilter.setItems(FXCollections.observableArrayList(club.getCoaches()));
        if (keep != null && club.getCoaches().contains(keep)) coachFilter.setValue(keep);
        refreshing = false;
        grid.getChildren().clear();
        int minH = 8, maxH = 21;
        for (SportsActivity a : club.getActivities()) {
            minH = Math.min(minH, a.getSchedule().getStart().getHour());
            int e = a.getSchedule().getEnd().getHour() + (a.getSchedule().getEnd().getMinute() > 0 ? 1 : 0);
            maxH = Math.max(maxH, e - 1);
        }
        DayOfWeek[] days = DayOfWeek.values();
        for (int d = 0; d < days.length; d++) {
            Label h = new Label(days[d].getDisplayName(TextStyle.FULL, Locale.ENGLISH));
            h.setStyle("-fx-font-weight: bold;");
            h.setMaxWidth(Double.MAX_VALUE);
            h.setAlignment(Pos.CENTER);
            GridPane.setHgrow(h, Priority.ALWAYS);
            grid.add(h, d + 1, 0);
        }
        for (int hr = minH; hr <= maxH; hr++) {
            Label t = new Label(String.format("%02d:00", hr));
            t.setStyle("-fx-text-fill: #94A3B8;"); t.setMinWidth(48);
            grid.add(t, 0, hr - minH + 1);
            for (int d = 0; d < days.length; d++) {
                Label cell = new Label();
                cell.setMaxWidth(Double.MAX_VALUE);
                cell.setMinHeight(34);
                cell.setPrefWidth(120);
                cell.getStyleClass().add("cell-empty");
                GridPane.setHgrow(cell, Priority.ALWAYS);
                grid.add(cell, d + 1, hr - minH + 1);
            }
        }
        Coach f = coachFilter.getValue();
        for (SportsActivity a : club.getActivities()) {
            if (f != null && !a.getCoach().equals(f)) continue;
            Schedule s = a.getSchedule();
            int col = s.getDay().getValue();
            int first = s.getStart().getHour();
            int last = s.getEnd().getHour() - (s.getEnd().getMinute() == 0 ? 1 : 0);
            String style = a.getId().equals(clashId) ? "cell-clash"
                    : a instanceof Tournament ? "cell-tournament" : a instanceof PersonalTraining ? "cell-personal" : "cell-group";
            Tooltip tip = new Tooltip(a.getName() + "\n" + a.getActivityType() + "\n" + s + "\nCoach: "
                    + a.getCoach().getName() + "\nPlaces: " + a.getEnrolledCount() + "/" + a.getCapacity());
            tip.setShowDelay(Duration.millis(150));
            for (int hr = first; hr <= last; hr++) {
                Label cell = new Label(hr == first ? a.getName() : "");
                cell.setMaxWidth(Double.MAX_VALUE);
                cell.setMaxHeight(Double.MAX_VALUE);
                cell.setMinHeight(34);
                cell.setAlignment(Pos.CENTER);
                cell.setWrapText(true);
                cell.setPadding(new Insets(2, 4, 2, 4));
                cell.getStyleClass().add(style);
                cell.setTooltip(tip);
                grid.add(cell, col, hr - minH + 1);
            }
        }
    }

    @Override public Node getView() { return root; }
}
