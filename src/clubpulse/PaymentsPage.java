package clubpulse;

import clubhub.*;

import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * [S4] Take a payment: a month of membership, or an activity fee. The model charges an activity fee
 * when the member is enrolled, so that choice enrolls and pays in one step.
 */
public class PaymentsPage extends Page {
    private final MemberList members;
    private final ActivityList activities;
    private final Chips kind = new Chips("Monthly membership", "Activity fee");
    private final VBox choice = new VBox(14);
    private String receiptId; // the last payment taken on this screen

    public PaymentsPage(MainPane app) {
        super(app);
        members = new MemberList(club);
        activities = new ActivityList(club);
        kind.select(0);
        kind.setOnChange(this::update);
        members.setOnSelect(() -> {
            receiptId = null;
            update();
        });
        activities.setOnSelect(this::update);
    }

    @Override
    public void refresh() {
        members.refresh();
        update();
        VBox left = new VBox(10, Theme.heading("Who is paying?", 15), members);
        getChildren().setAll(new Banner("Payments", "Take a membership or activity payment.", null),
                new HBox(18, width(left, 320), grow(choice)));
    }

    private void update() {
        Member member = members.getSelected();
        boolean forActivity = kind.getSelected() == 1;

        Card card = new Card("What is it for?");
        card.getChildren().add(kind);
        if (forActivity) {
            activities.refresh(member);
            card.getChildren().addAll(Theme.muted("The member is enrolled in the activity and pays its fee."),
                    activities);
        }

        SportsActivity activity = activities.getSelected();
        double due = 0;
        boolean ready = member != null && (!forActivity || activity != null);
        if (ready) due = forActivity ? activity.calculateFee(member) : member.getMonthlyFee();

        StyledButton pay = StyledButton.primary("Pay now");
        pay.setDisable(!ready);
        pay.setOnAction(e -> confirmPayment(member, forActivity ? activity : null));
        VBox total = new VBox(0, Theme.muted("Total due"), Theme.heading(ready ? Fmt.money(due) : "-", 28));
        String hint = ready ? "" : member == null ? "Choose a member first." : "Choose an activity.";
        card.getChildren().add(row(14, total, space(), Theme.muted(hint), pay));

        choice.getChildren().setAll(card);
        for (Payment p : club.getPayments()) {
            if (p.getId().equals(receiptId)) {
                // newest first, so it is seen without scrolling
                choice.getChildren().add(0, new ReceiptBox(p));
            }
        }
    }

    /** @param activity null for a membership payment */
    private void confirmPayment(Member member, SportsActivity activity) {
        double due = activity == null ? member.getMonthlyFee() : activity.calculateFee(member);
        String what = activity == null ? "one month of membership" : activity.getName();
        app.confirm("Confirm payment", member.getName() + " pays " + Fmt.money(due) + " for " + what + ".",
                "Pay now", () -> {
                    try {
                        int before = club.getPayments().size();
                        if (activity == null) club.payMembership(member.getId());
                        else club.enroll(member.getId(), activity.getId());
                        if (club.getPayments().size() > before) {
                            receiptId = club.getPayments().get(club.getPayments().size() - 1).getId();
                            app.toast("Payment taken");
                        } else {
                            app.toast(member.getName() + " is enrolled. Nothing to pay.");
                        }
                        update();
                    } catch (ClubException | IllegalStateException e) {
                        app.showError(e);
                    }
                });
    }
}
