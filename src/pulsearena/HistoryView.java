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
import java.util.List;
import java.util.function.Function;

/** [S4] Payment history table with a receipt TextArea. */
public class HistoryView extends BaseView {
    private final VBox root;
    private final TableView<Payment> table = new TableView<>();
    private final ComboBox<Member> filter = new ComboBox<>();
    private boolean refreshing;
    private final TextArea receipt = new TextArea();
    private final Label total = new Label();

    @SuppressWarnings("unchecked")
    public HistoryView(ClubManager club, Runnable onChange) {
        super(club, onChange);
        filter.setPromptText("Filter by member");
        filter.setOnAction(e -> { if (!refreshing) refresh(); });
        filter.setButtonCell(new ListCell<Member>() {
            @Override protected void updateItem(Member it, boolean empty) {
                super.updateItem(it, empty);
                setText(empty || it == null ? "Filter by member" : it.toString());
                setStyle(empty || it == null ? "-fx-text-fill: #8a8a96;" : "");
            }
        });
        Button all = new Button("Show all");
        all.setOnAction(e -> { filter.setValue(null); refresh(); });
        total.setStyle("-fx-font-weight: bold;");
        HBox bar = new HBox(10, filter, all, new Region(), total);
        HBox.setHgrow(bar.getChildren().get(2), Priority.ALWAYS);
        bar.setAlignment(Pos.CENTER_LEFT);
        table.getColumns().addAll(col("Receipt", Payment::getId, 90), col("Member", p -> p.getMember().getName(), 150),
                col("For", Payment::getDescription, 250), col("Amount", p -> Fmt.money(p.getAmount()), 110),
                col("Status", p -> p.isPaid() ? "Paid" : "Unpaid", 80));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No payments yet."));
        table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> receipt.setText(b == null ? "" : b.getReceipt()));
        receipt.setEditable(false);
        receipt.setWrapText(true);
        receipt.setPrefRowCount(3);
        receipt.getStyleClass().add("receipt");
        receipt.setPromptText("Select a payment to see its receipt.");
        VBox.setVgrow(table, Priority.ALWAYS);
        root = page("Payment History", "Every payment, with printable receipts.", bar, table, receipt);
        refresh();
    }

    private TableColumn<Payment, String> col(String t, Function<Payment, String> f, double w) {
        TableColumn<Payment, String> c = new TableColumn<>(t);
        c.setPrefWidth(w);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    @Override public void refresh() {
        Member m = filter.getValue();
        Member keep = m;
        refreshing = true;
        filter.setItems(FXCollections.observableArrayList(club.getMembers()));
        filter.setValue(keep);
        refreshing = false;
        List<Payment> list = new ArrayList<>();
        if (m == null) list.addAll(club.getPayments());
        else AlertHelper.run(() -> list.addAll(club.getPaymentHistory(m.getId())));
        table.setItems(FXCollections.observableArrayList(list));
        double sum = 0;
        for (Payment p : list) if (p.isPaid()) sum += p.getAmount();
        total.setText("Total paid: " + Fmt.money(sum));
    }

    @Override public Node getView() { return root; }
}
