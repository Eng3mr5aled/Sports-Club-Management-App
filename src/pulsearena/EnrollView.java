package pulsearena;

import clubhub.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

/** [S4] Enroll Member: member ComboBox, activities ListView, total due label, confirm before enrolling. */
public class EnrollView extends BaseView {
    private final VBox root;
    private final ComboBox<Member> member = new ComboBox<>();
    private final ListView<SportsActivity> activities = new ListView<>();
    private final Label totalDue = new Label("EGP 0.00");
    private final ListView<Enrollment> mine = new ListView<>();

    public EnrollView(ClubManager club, Runnable onChange) {
        super(club, onChange);
        member.setPromptText("Choose a member");
        member.setPrefWidth(320);
        member.setOnAction(e -> update());
        activities.setCellFactory(l -> new ListCell<SportsActivity>() {
            @Override protected void updateItem(SportsActivity a, boolean empty) {
                super.updateItem(a, empty);
                if (empty || a == null) { setText(null); return; }
                Member m = member.getValue();
                String fee = m == null ? Fmt.money(a.getBaseFee()) + " (base)" : Fmt.money(a.calculateFee(m));
                setText(a.getName() + "  |  " + Fmt.slot(a.getSchedule()) + "  |  " + a.getEnrolledCount() + "/"
                        + a.getCapacity() + (a.isFull() ? " FULL" : "") + "  |  " + fee);
            }
        });
        activities.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> update());
        totalDue.getStyleClass().add("total-due");

        Button enroll = new Button("Enroll and pay");
        enroll.getStyleClass().add("primary-button");
        enroll.setOnAction(e -> enroll());
        Button cancel = new Button("Cancel selected enrollment");
        cancel.setOnAction(e -> cancel());

        mine.setPrefHeight(150);
        mine.setPlaceholder(new Label("No active enrollments for this member."));
        VBox left = new VBox(8, bold("1. Member"), member, bold("2. Activity"), activities,
                new HBox(12, new Label("Total due:"), totalDue, spacer(), enroll));
        left.getStyleClass().add("card");
        left.setPadding(new Insets(16));
        VBox.setVgrow(activities, Priority.ALWAYS);
        ((HBox) left.getChildren().get(left.getChildren().size() - 1)).setAlignment(Pos.CENTER_LEFT);
        VBox right = new VBox(8, bold("Active enrollments of this member"), mine, cancel);
        right.getStyleClass().add("card");
        right.setPadding(new Insets(16));
        right.setPrefWidth(360);
        right.setMinWidth(360);
        HBox body = new HBox(16, left, right);
        HBox.setHgrow(left, Priority.ALWAYS);
        VBox.setVgrow(body, Priority.ALWAYS);
        root = page("Enroll Member", "Pick a member and an activity. The fee depends on the membership.", body);
        refresh();
    }

    private Label bold(String t) { Label l = new Label(t); l.getStyleClass().add("section-title"); return l; }
    private Region spacer() { Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); return r; }

    private void update() {
        Member m = member.getValue();
        SportsActivity a = activities.getSelectionModel().getSelectedItem();
        totalDue.setText(m == null || a == null ? "EGP 0.00" : Fmt.money(a.calculateFee(m)));
        List<Enrollment> list = new ArrayList<>();
        if (m != null) for (Enrollment e : club.getEnrollments()) if (e.isActive() && e.getMember().equals(m)) list.add(e);
        mine.setItems(FXCollections.observableArrayList(list));
        activities.refresh();
    }

    private void enroll() {
        Member m = member.getValue();
        SportsActivity a = activities.getSelectionModel().getSelectedItem();
        if (m == null || a == null) { AlertHelper.warn("Nothing selected", "Choose a member and an activity first."); return; }
        if (!AlertHelper.confirm("Confirm enrollment",
                "Enroll " + m.getName() + " in " + a.getName() + " and charge " + Fmt.money(a.calculateFee(m)) + "?")) return;
        if (AlertHelper.run(() -> club.enroll(m.getId(), a.getId()))) {
            AlertHelper.info("Enrolled", m.getName() + " is in " + a.getName() + ". Payment recorded.");
            onChange.run();
        }
    }

    private void cancel() {
        Enrollment e = mine.getSelectionModel().getSelectedItem();
        if (e == null) return;
        if (!AlertHelper.confirm("Cancel enrollment?", e.toString())) return;
        if (AlertHelper.run(() -> club.cancelEnrollment(e.getMember().getId(), e.getActivity().getId()))) onChange.run();
    }

    @Override public void refresh() {
        Member keepM = member.getValue();
        member.setItems(FXCollections.observableArrayList(club.getMembers()));
        if (keepM != null) member.setValue(keepM);
        activities.setItems(FXCollections.observableArrayList(club.getActivitiesSorted()));
        update();
    }

    @Override public Node getView() { return root; }
}
