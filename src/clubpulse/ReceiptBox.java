package clubpulse;

import clubhub.Payment;

import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

/** A receipt drawn like a paper slip. */
public class ReceiptBox extends VBox {
    public ReceiptBox(Payment payment) {
        super(9);
        setStyle(Theme.box("#fbfaf6", "#e4dfd0", 12) + " -fx-padding: 16;");
        // the model's receipt text is "RECEIPT id | member | what | amount | status date"
        String[] parts = payment.getReceipt().split(" \\| ");
        String status = parts[parts.length - 1];

        getChildren().addAll(Theme.heading("Receipt " + payment.getId(), 14), dashes(),
                Page.fact("Member", payment.getMember().getName()),
                Page.fact("For", payment.getDescription()),
                Page.fact("Status", status), dashes(),
                Theme.heading(Fmt.money(payment.getAmount()), 22));
    }

    /** A dashed line as wide as the receipt. */
    private Pane dashes() {
        Pane holder = new Pane();
        holder.setMinSize(0, 2);
        holder.setPrefSize(0, 2); // the line follows the width, it must not decide it
        Line line = new Line();
        line.setStroke(Color.web("#b9b29d"));
        line.getStrokeDashArray().addAll(5.0, 4.0);
        line.endXProperty().bind(holder.widthProperty());
        holder.getChildren().add(line);
        return holder;
    }
}
