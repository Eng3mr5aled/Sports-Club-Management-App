package clubpulse;

import clubhub.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** [S4] Every payment, with member filter and Sort button (by Name or Date modified). */
public class HistoryPage extends Page {
    private final SortButton sortBtn = new SortButton();
    private String memberId; // null means all members

    public HistoryPage(MainPane app) {
        super(app);
        sortBtn.select(SortMode.MODIFIED_NEWEST);
        sortBtn.setOnChange(this::refresh);
    }

    public void select(String memberId) {
        this.memberId = memberId;
    }

    @Override
    public void refresh() {
        ArrayList<Member> members = new ArrayList<>(club.getMembers());
        Chips filter = new Chips("All members");
        filter.select(0);
        for (int i = 0; i < members.size(); i++) {
            filter.add(members.get(i).getName());
            if (members.get(i).getId().equals(memberId)) filter.select(i + 1);
        }
        filter.setOnChange(() -> {
            memberId = filter.getSelected() == 0 ? null : members.get(filter.getSelected() - 1).getId();
            refresh();
        });

        List<Payment> payments;
        if (memberId != null) {
            try {
                payments = new ArrayList<>(club.getPaymentHistory(memberId));
                Sorter.sort(payments, sortBtn.paymentComparator());
            } catch (MemberNotFoundException e) {
                app.showError(e);
                return;
            }
        } else {
            payments = club.getPaymentsSorted(sortBtn.paymentComparator());
        }

        double total = 0;
        for (Payment p : payments) {
            if (p.isPaid()) total += p.getAmount();
        }
        String count = payments.size() == 1 ? "1 payment" : payments.size() + " payments";

        VBox lines = new VBox(8);
        HBox headings = columns(Theme.muted("Receipt"), Theme.muted("Paid on"), Theme.muted("Member"),
                Theme.muted("For"), Theme.muted("Amount"));
        headings.setPadding(new Insets(0, 14, 0, 14));
        lines.getChildren().add(headings);
        for (Payment p : payments) {
            lines.getChildren().add(line(p));
        }
        if (payments.isEmpty()) lines.getChildren().add(Theme.muted("No payments to show."));

        getChildren().setAll(new Banner("Payment history", count + ", " + Fmt.money(total) + " in total.", null),
                row(12, grow(filter), sortBtn),
                lines);
    }

    private ClickableBox line(Payment p) {
        // the receipt ends with "PAID yyyy-MM-dd HH:mm"
        String receipt = p.getReceipt();
        String date = p.isPaid() ? receipt.substring(receipt.lastIndexOf("PAID ") + 5) : "Not paid";
        ClickableBox box = new ClickableBox(columns(Theme.text(p.getId()), Theme.text(date),
                Theme.strong(p.getMember().getName()), Theme.text(p.getDescription()),
                Theme.strong(Fmt.money(p.getAmount()))));
        box.setOnChoose(() -> {
            StyledButton close = StyledButton.primary("Close");
            close.setOnAction(e -> app.closePopup());
            app.showDialog("Payment receipt", new ReceiptBox(p), close);
        });
        return box;
    }

    /** Lays out one line of the list so that the columns of all lines are under each other. */
    private HBox columns(Label id, Label date,
                         Label member, Label what,
                         Label amount) {
        what.setMinWidth(0);
        what.setPrefWidth(120);
        amount.setAlignment(Pos.CENTER_RIGHT);
        return row(12, width(id, 72), width(date, 122), width(member, 130), grow(what), width(amount, 108));
    }
}
