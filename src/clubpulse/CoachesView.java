package clubpulse;

import clubhub.*;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** [S3] Coaches ListView with a detail card and an Add Coach dialog. */
public class CoachesView extends BaseView {
    private final VBox root;
    private final ListView<Coach> list = new ListView<>();
    private final VBox details = new VBox(8);

    public CoachesView(ClubManager club, Runnable onChange) {
        super(club, onChange);
        Button add = new Button("+ Add Coach");
        add.getStyleClass().add("primary-button");
        add.setOnAction(e -> addCoach());
        list.setCellFactory(l -> new ListCell<Coach>() {
            @Override protected void updateItem(Coach c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? null : c.getName() + "  -  " + c.getSpecialty());
                if (!empty && c != null) setTooltip(new Tooltip(c.getEmail() + "\n" + c.getPhone()));
            }
        });
        list.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> show(b));
        details.getStyleClass().add("card");
        details.setPrefWidth(340);
        details.setMinWidth(340);
        HBox body = new HBox(16, list, details);
        HBox.setHgrow(list, Priority.ALWAYS);
        VBox.setVgrow(body, Priority.ALWAYS);
        root = page("Coaches", "Our coaching team and the sessions they lead.", new HBox(add), body);
        refresh();
    }

    private void show(Coach c) {
        details.getChildren().clear();
        Label h = new Label("Coach details");
        h.getStyleClass().add("section-title");
        details.getChildren().add(h);
        if (c == null) { details.getChildren().add(new Label("Select a coach.")); return; }
        Label n = new Label(c.getName());
        n.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        details.getChildren().addAll(n, new Label("Specialty: " + c.getSpecialty()),
                new Label("Hourly rate: " + Fmt.money(c.getHourlyRate())),
                new Label("Phone: " + c.getPhone()), new Label("E-mail: " + c.getEmail()));
        Label s = new Label("Weekly sessions");
        s.getStyleClass().add("section-title");
        details.getChildren().add(s);
        boolean any = false;
        for (SportsActivity a : club.getActivitiesSorted()) {
            if (a.getCoach().equals(c)) {
                any = true;
                details.getChildren().add(new Label("- " + a.getName() + " (" + Fmt.slot(a.getSchedule()) + ")"));
            }
        }
        if (!any) details.getChildren().add(new Label("No sessions yet."));
    }

    private void addCoach() {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Add Coach");
        d.setHeaderText("Add a new coach");
        java.net.URL css = getClass().getResource("/clubpulse-full.css");
        if (css != null) d.getDialogPane().getStylesheets().add(css.toExternalForm());
        TextField name = new TextField(), phone = new TextField(), email = new TextField(),
                spec = new TextField(), rate = new TextField();
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(14));
        g.addRow(0, new Label("Name"), name);
        g.addRow(1, new Label("Phone"), phone);
        g.addRow(2, new Label("E-mail"), email);
        g.addRow(3, new Label("Specialty"), spec);
        g.addRow(4, new Label("Hourly rate (EGP)"), rate);
        d.getDialogPane().setContent(g);
        ButtonType ok = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);
        d.getDialogPane().lookupButton(ok).addEventFilter(ActionEvent.ACTION, ev -> {
            boolean done = AlertHelper.run(() -> {
                double r;
                try { r = Double.parseDouble(rate.getText().trim()); }
                catch (NumberFormatException ex) { throw new IllegalArgumentException("Hourly rate must be a number."); }
                if (r <= 0) throw new IllegalArgumentException("Hourly rate must be above zero.");
                if (spec.getText().trim().isEmpty()) throw new IllegalArgumentException("Specialty is required.");
                club.addCoach(new Coach(Ids.next("C", club.getCoaches(), Coach::getId), name.getText().trim(),
                        phone.getText().trim(), email.getText().trim(), spec.getText().trim(), r));
            });
            if (!done) ev.consume();
        });
        if (d.showAndWait().filter(b -> b == ok).isPresent()) onChange.run();
    }

    @Override public void refresh() {
        Coach keep = list.getSelectionModel().getSelectedItem();
        list.setItems(FXCollections.observableArrayList(club.getCoaches()));
        if (keep != null) list.getSelectionModel().select(keep);
        show(list.getSelectionModel().getSelectedItem());
    }

    @Override public Node getView() { return root; }
}
