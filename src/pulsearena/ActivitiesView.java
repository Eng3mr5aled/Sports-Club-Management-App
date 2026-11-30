package pulsearena;

import clubhub.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** [S1] Activities list (sort + type filter), details panel and Add Activity button. */
public class ActivitiesView extends BaseView {
    private static final String ALL = "All types";
    private final VBox root;
    private final TableView<SportsActivity> table = new TableView<>();
    private final ComboBox<String> sortBox = new ComboBox<>(FXCollections.observableArrayList("Time", "Fee", "Name"));
    private final ChoiceBox<String> typeFilter = new ChoiceBox<>(
            FXCollections.observableArrayList(ALL, "Group Class", "Personal Training", "Tournament"));
    private final VBox details = new VBox(8);

    @SuppressWarnings("unchecked")
    public ActivitiesView(ClubManager club, Runnable onChange) {
        super(club, onChange);
        sortBox.setValue("Time");
        typeFilter.setValue(ALL);
        sortBox.setOnAction(e -> refresh());
        typeFilter.setOnAction(e -> refresh());
        Button add = new Button("+ Add Activity");
        add.getStyleClass().add("primary-button");
        add.setOnAction(e -> ActivityFormDialog.open(club, false, null, onChange));
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox bar = new HBox(10, new Label("Sort by"), sortBox, new Label("Type"), typeFilter, sp, add);
        bar.setAlignment(Pos.CENTER_LEFT);

        TableColumn<SportsActivity, String> name = col("Name", a -> a.getName(), 190);
        TableColumn<SportsActivity, String> type = col("Type", a -> a.getActivityType(), 130);
        TableColumn<SportsActivity, String> when = col("When", a -> Fmt.slot(a.getSchedule()), 150);
        TableColumn<SportsActivity, String> coach = col("Coach", a -> a.getCoach().getName(), 120);
        TableColumn<SportsActivity, String> fee = col("Base fee", a -> Fmt.money(a.getBaseFee()), 100);
        TableColumn<SportsActivity, SportsActivity> cap = new TableColumn<>("Capacity");
        cap.setPrefWidth(160);
        cap.setCellValueFactory(d -> new javafx.beans.property.SimpleObjectProperty<>(d.getValue()));
        cap.setCellFactory(c -> new TableCell<SportsActivity, SportsActivity>() {
            @Override protected void updateItem(SportsActivity a, boolean empty) {
                super.updateItem(a, empty);
                if (empty || a == null) { setGraphic(null); return; }
                ProgressBar pb = new ProgressBar((double) a.getEnrolledCount() / a.getCapacity());
                pb.setPrefWidth(46);
                if (a.isFull()) pb.getStyleClass().add("full-bar");
                Label l = new Label(a.getEnrolledCount() + "/" + a.getCapacity());
                HBox h = new HBox(8, pb, l);
                h.setAlignment(Pos.CENTER_LEFT);
                setGraphic(h);
            }
        });
        table.getColumns().addAll(name, type, when, coach, cap, fee);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No activities yet. Click Add Activity."));
        table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> showDetails(b));

        details.getStyleClass().add("card");
        details.setPrefWidth(300);
        details.setMinWidth(300);
        showDetails(null);
        HBox body = new HBox(16, table, details);
        HBox.setHgrow(table, Priority.ALWAYS);
        VBox.setVgrow(body, Priority.ALWAYS);
        root = page("Activities", "Group classes, personal training and tournaments.", bar, body);
        refresh();
    }

    private TableColumn<SportsActivity, String> col(String title, java.util.function.Function<SportsActivity, String> f, double w) {
        TableColumn<SportsActivity, String> c = new TableColumn<>(title);
        c.setPrefWidth(w);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    private void showDetails(SportsActivity a) {
        details.getChildren().clear();
        Label h = new Label("Activity details");
        h.getStyleClass().add("section-title");
        details.getChildren().add(h);
        if (a == null) {
            details.getChildren().add(new Label("Select an activity to see its details."));
            return;
        }
        Label n = new Label(a.getName());
        n.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        ProgressBar pb = new ProgressBar((double) a.getEnrolledCount() / a.getCapacity());
        pb.setMaxWidth(Double.MAX_VALUE);
        details.getChildren().addAll(n, new Label(a.getActivityType()),
                new Label("When: " + a.getSchedule()),
                new Label("Coach: " + a.getCoach().getName()),
                new Label("Base fee: " + Fmt.money(a.getBaseFee())),
                new Label("Places taken: " + a.getEnrolledCount() + " of " + a.getCapacity()), pb);
        Label f = new Label("Fee per membership");
        f.getStyleClass().add("section-title");
        details.getChildren().add(f);
        for (String type : new String[]{"Standard", "Premium", "Student"}) {
            for (Member m : club.getMembers()) {
                if (m.getMembershipType().equals(type)) {
                    details.getChildren().add(new Label(type + ": " + Fmt.money(a.calculateFee(m))));
                    break;
                }
            }
        }
        Label p = new Label("Participants");
        p.getStyleClass().add("section-title");
        details.getChildren().add(p);
        if (a.getParticipants().isEmpty()) details.getChildren().add(new Label("Nobody yet."));
        for (Member m : a.getParticipants())
            details.getChildren().add(new Label("- " + m.getName() + " (" + m.getMembershipType() + ")"));
    }

    @Override public void refresh() {
        Comparator<SportsActivity> cmp = null;
        if ("Fee".equals(sortBox.getValue())) cmp = Sorter.BY_FEE;
        else if ("Name".equals(sortBox.getValue())) cmp = Sorter.BY_NAME;
        List<SportsActivity> sorted = cmp == null ? club.getActivitiesSorted() : club.getActivitiesSorted(cmp);
        List<SportsActivity> shown = new ArrayList<>();
        for (SportsActivity a : sorted)
            if (ALL.equals(typeFilter.getValue()) || a.getActivityType().equals(typeFilter.getValue())) shown.add(a);
        String keep = table.getSelectionModel().getSelectedItem() == null ? null
                : table.getSelectionModel().getSelectedItem().getId();
        table.setItems(FXCollections.observableArrayList(shown));
        if (keep != null)
            for (SportsActivity a : shown) if (a.getId().equals(keep)) table.getSelectionModel().select(a);
        showDetails(table.getSelectionModel().getSelectedItem());
    }

    @Override public Node getView() { return root; }
}
