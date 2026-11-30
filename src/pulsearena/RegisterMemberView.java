package pulsearena;

import clubhub.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;

/** [S2] Register Member form: membership ChoiceBox changes the extra fields; inline field errors. */
public class RegisterMemberView extends BaseView {
    private final VBox root;
    private final TextField name = new TextField();
    private final TextField phone = new TextField();
    private final TextField email = new TextField();
    private final DatePicker birth = new DatePicker();
    private final ChoiceBox<String> type = new ChoiceBox<>(FXCollections.observableArrayList("Standard", "Premium", "Student"));
    private final TextField locker = new TextField();
    private final TextField studentId = new TextField();
    private final Label nameErr = errorLabel(), phoneErr = errorLabel(), emailErr = errorLabel(),
            birthErr = errorLabel(), lockerErr = errorLabel(), studentErr = errorLabel();
    private final VBox lockerBox, studentBox;
    private final Label summary = new Label();

    public RegisterMemberView(ClubManager club, Runnable onChange) {
        super(club, onChange);
        name.setPromptText("Full name");
        phone.setPromptText("e.g. 01012345678");
        email.setPromptText("name@example.com");
        birth.setPromptText("Date of birth");
        locker.setPromptText("e.g. L-15");
        studentId.setPromptText("6 to 10 digits");
        type.setValue("Standard");
        lockerBox = field("Locker number", locker, lockerErr);
        studentBox = field("Student ID", studentId, studentErr);
        type.setOnAction(e -> adapt());

        Button save = new Button("Register member");
        save.getStyleClass().add("primary-button");
        save.setOnAction(e -> submit());
        Button clear = new Button("Clear");
        clear.setOnAction(e -> clear());

        VBox form = new VBox(12, field("Full name", name, nameErr), field("Phone", phone, phoneErr),
                field("E-mail", email, emailErr), field("Date of birth", birth, birthErr),
                labeled("Membership type", type), lockerBox, studentBox, summary,
                new javafx.scene.layout.HBox(10, save, clear));
        form.getStyleClass().add("card");
        form.setPadding(new Insets(20));
        form.setMaxWidth(480);
        root = page("Register Member", "Add a new standard, premium or student member.", form);
        adapt();
    }

    private VBox labeled(String text, Node n) {
        Label l = new Label(text);
        l.setStyle("-fx-font-weight: bold;");
        return new VBox(4, l, n);
    }

    private VBox field(String text, Node n, Label err) {
        VBox b = labeled(text, n);
        b.getChildren().add(err);
        return b;
    }

    private void adapt() {
        String t = type.getValue();
        lockerBox.setVisible("Premium".equals(t));
        lockerBox.setManaged("Premium".equals(t));
        studentBox.setVisible("Student".equals(t));
        studentBox.setManaged("Student".equals(t));
        double monthly = "Premium".equals(t) ? 600 : "Student".equals(t) ? 200 : 300;
        int disc = "Premium".equals(t) ? 20 : "Student".equals(t) ? 10 : 0;
        summary.setText(t + ": " + Fmt.money(monthly) + " per month, " + disc + "% off activities.");
        summary.setStyle("-fx-text-fill: #9a9aa6;");
    }

    private void clear() {
        name.clear(); phone.clear(); email.clear(); locker.clear(); studentId.clear();
        birth.setValue(null);
        for (Label l : new Label[]{nameErr, phoneErr, emailErr, birthErr, lockerErr, studentErr}) setError(l, null);
    }

    private void submit() {
        boolean ok = true;
        setError(nameErr, name.getText().trim().isEmpty() ? "Name is required." : null);
        ok &= name.getText().trim().length() > 0;
        boolean phoneOk = phone.getText().trim().matches("\\+?\\d{8,15}");
        setError(phoneErr, phoneOk ? null : "Phone needs 8 to 15 digits.");
        ok &= phoneOk;
        boolean emailOk = email.getText().trim().matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
        setError(emailErr, emailOk ? null : "Enter a valid e-mail address.");
        ok &= emailOk;
        boolean birthOk = birth.getValue() == null || birth.getValue().isBefore(LocalDate.now());
        setError(birthErr, birthOk ? null : "Date of birth must be in the past.");
        ok &= birthOk;
        String t = type.getValue();
        boolean lockOk = !"Premium".equals(t) || !locker.getText().trim().isEmpty();
        setError(lockerErr, lockOk ? null : "Locker number is required for Premium.");
        ok &= lockOk;
        boolean stuOk = !"Student".equals(t) || StudentMember.isValidStudentId(studentId.getText().trim());
        setError(studentErr, stuOk ? null : "Student ID must be 6 to 10 digits.");
        ok &= stuOk;
        if (!ok) return;

        String id = Ids.next("M", club.getMembers(), Member::getId);
        boolean done = AlertHelper.run(() -> {
            Member m;
            String n = name.getText().trim(), p = phone.getText().trim(), e = email.getText().trim();
            if ("Premium".equals(t)) m = new PremiumMember(id, n, p, e, locker.getText().trim());
            else if ("Student".equals(t)) m = new StudentMember(id, n, p, e, studentId.getText().trim());
            else m = new StandardMember(id, n, p, e);
            club.addMember(m);
            MemberExtras.setBirthDate(id, birth.getValue());
        });
        if (done) {
            AlertHelper.info("Member registered", name.getText().trim() + " is now member " + id + ".");
            clear();
            onChange.run();
        }
    }

    @Override public void refresh() { adapt(); }
    @Override public Node getView() { return root; }
}
