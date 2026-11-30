package pulsearena;

import clubhub.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * [S4] Payment form: RadioButtons choose monthly membership or an activity fee. The facade charges an
 * activity fee when the member is enrolled, so the "activity" option enrolls and pays in one step.
 */
public class PaymentView extends BaseView {
    private final VBox root;
    private final ComboBox<Member> member = new ComboBox<>();
    private final RadioButton membership = new RadioButton("Monthly membership");
    private final RadioButton activity = new RadioButton("Activity fee (enroll and pay)");
    private final ComboBox<SportsActivity> activityBox = new ComboBox<>();
    private final Label totalDue = new Label("EGP 0.00");
    private final TextArea receipt = new TextArea();

    public PaymentView(ClubManager club, Runnable onChange) {
        super(club, onChange);
        ToggleGroup g = new ToggleGroup();
        membership.setToggleGroup(g);
        activity.setToggleGroup(g);
        membership.setSelected(true);
        g.selectedToggleProperty().addListener((o, a, b) -> update());
        member.setPromptText("Choose a member");
        member.setPrefWidth(320);
        member.setOnAction(e -> update());
        activityBox.setPromptText("Choose an activity");
        activityBox.setPrefWidth(320);
        activityBox.setOnAction(e -> update());
        totalDue.getStyleClass().add("total-due");
        receipt.setEditable(false);
        receipt.setPrefRowCount(4);
        receipt.setWrapText(true);
        receipt.getStyleClass().add("receipt");
        receipt.setPromptText("The receipt appears here after payment.");
        Button pay = new Button("Pay now");
        pay.getStyleClass().add("primary-button");
        pay.setOnAction(e -> pay());

        VBox form = new VBox(10, bold("Member"), member, bold("What are they paying for?"), membership, activity,
                activityBox, new HBox(10, new Label("Total due:"), totalDue), pay, bold("Receipt"), receipt);
        form.getStyleClass().add("card");
        form.setPadding(new Insets(20));
        form.setMaxWidth(520);
        root = page("Payments", "Take a membership or activity payment.", form);
        refresh();
    }

    private Label bold(String t) { Label l = new Label(t); l.getStyleClass().add("section-title"); return l; }

    private void update() {
        boolean act = activity.isSelected();
        activityBox.setDisable(!act);
        Member m = member.getValue();
        double due = 0;
        if (m != null) {
            if (act) { if (activityBox.getValue() != null) due = activityBox.getValue().calculateFee(m); }
            else due = m.getMonthlyFee();
        }
        totalDue.setText(Fmt.money(due));
    }

    private void pay() {
        Member m = member.getValue();
        if (m == null) { AlertHelper.warn("No member", "Choose a member first."); return; }
        if (activity.isSelected() && activityBox.getValue() == null) { AlertHelper.warn("No activity", "Choose an activity first."); return; }
        if (!AlertHelper.confirm("Confirm payment", m.getName() + " pays " + totalDue.getText() + "?")) return;
        final String[] text = new String[1];
        boolean ok = AlertHelper.run(() -> {
            if (activity.isSelected()) {
                SportsActivity a = activityBox.getValue();
                club.enroll(m.getId(), a.getId());
                text[0] = latestReceipt(m);
            } else {
                text[0] = club.payMembership(m.getId()).getReceipt();
            }
        });
        if (ok) {
            receipt.setText(text[0]);
            onChange.run();
        }
    }

    private String latestReceipt(Member m) throws MemberNotFoundException {
        java.util.List<Payment> h = club.getPaymentHistory(m.getId());
        return h.isEmpty() ? "" : h.get(h.size() - 1).getReceipt();
    }

    @Override public void refresh() {
        Member keep = member.getValue();
        member.setItems(FXCollections.observableArrayList(club.getMembers()));
        if (keep != null) member.setValue(keep);
        activityBox.setItems(FXCollections.observableArrayList(club.getActivitiesSorted()));
        update();
    }

    @Override public Node getView() { return root; }
}
