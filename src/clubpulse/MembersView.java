package clubpulse;

import clubhub.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Function;

/** [S2] Members list with search, right-click menu (profile / edit / pay) and the profile card. */
public class MembersView extends BaseView {
    private final VBox root;
    private final TableView<Member> table = new TableView<>();
    private final TextField search = new TextField();
    private final MemberProfileCard card;

    @SuppressWarnings("unchecked")
    public MembersView(ClubManager club, Runnable onChange) {
        super(club, onChange);
        card = new MemberProfileCard(club);
        search.setPromptText("Search members by name...");
        search.setPrefWidth(280);
        search.textProperty().addListener((o, a, b) -> refresh());

        table.getColumns().addAll(col("ID", Member::getId, 60), col("Name", Member::getName, 160),
                col("Type", Member::getMembershipType, 90), col("Phone", Member::getPhone, 120),
                col("E-mail", Member::getEmail, 170), col("Monthly fee", m -> Fmt.money(m.getMonthlyFee()), 110));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No members found."));
        table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> loadProfile(b));

        MenuItem profile = new MenuItem("View profile");
        profile.setOnAction(e -> loadProfile(table.getSelectionModel().getSelectedItem()));
        MenuItem edit = new MenuItem("Edit contact details");
        edit.setOnAction(e -> edit(table.getSelectionModel().getSelectedItem()));
        MenuItem pay = new MenuItem("Pay monthly membership");
        pay.setOnAction(e -> payMembership(table.getSelectionModel().getSelectedItem()));
        table.setContextMenu(new ContextMenu(profile, edit, new SeparatorMenuItem(), pay));

        HBox bar = new HBox(10, search);
        bar.setAlignment(Pos.CENTER_LEFT);
        HBox body = new HBox(16, table, card);
        HBox.setHgrow(table, Priority.ALWAYS);
        VBox.setVgrow(body, Priority.ALWAYS);
        root = page("Members", "Right-click a member for more actions.", bar, body);
        refresh();
    }

    private TableColumn<Member, String> col(String t, Function<Member, String> f, double w) {
        TableColumn<Member, String> c = new TableColumn<>(t);
        c.setPrefWidth(w);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        return c;
    }

    private void loadProfile(Member m) {
        if (m == null) { card.show(null); return; }
        try {
            card.show(club.findMember(m.getId())); // MemberNotFoundException -> alert
        } catch (MemberNotFoundException e) {
            AlertHelper.handle(e);
        }
    }

    private void payMembership(Member m) {
        if (m == null) return;
        if (!AlertHelper.confirm("Pay membership?", m.getName() + " pays " + Fmt.money(m.getMonthlyFee()) + " for the month.")) return;
        final Payment[] p = new Payment[1];
        if (AlertHelper.run(() -> p[0] = club.payMembership(m.getId()))) {
            AlertHelper.info("Payment received", p[0].getReceipt());
            onChange.run();
        }
    }

    private void edit(Member m) {
        if (m == null) return;
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Edit member");
        d.setHeaderText("Edit contact details of " + m.getName());
        java.net.URL css = getClass().getResource("/clubpulse-full.css");
        if (css != null) d.getDialogPane().getStylesheets().add(css.toExternalForm());
        TextField n = new TextField(m.getName()), p = new TextField(m.getPhone()), e = new TextField(m.getEmail());
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(14));
        g.addRow(0, new Label("Name"), n);
        g.addRow(1, new Label("Phone"), p);
        g.addRow(2, new Label("E-mail"), e);
        d.getDialogPane().setContent(g);
        ButtonType ok = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);
        d.getDialogPane().lookupButton(ok).addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            if (!AlertHelper.run(() -> {
                m.setName(n.getText());
                m.setPhone(p.getText());
                m.setEmail(e.getText());
            })) ev.consume();
        });
        if (d.showAndWait().filter(b -> b == ok).isPresent()) {
            onChange.run();
            loadProfile(m);
        }
    }

    @Override public void refresh() {
        String q = search.getText() == null ? "" : search.getText().trim();
        Member keep = table.getSelectionModel().getSelectedItem();
        table.setItems(FXCollections.observableArrayList(q.isEmpty() ? club.getMembers() : club.searchMembers(q)));
        if (keep != null && table.getItems().contains(keep)) table.getSelectionModel().select(keep);
        loadProfile(table.getSelectionModel().getSelectedItem());
        table.refresh();
    }

    @Override public Node getView() { return root; }
}
