package clubpulse;

import clubhub.*;

import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** [S2] Register a member: choose the membership, fill in the form, mistakes are shown under each box. */
public class RegisterPage extends Page {
    private static final String[] PLANS = {"Standard", "Premium", "Student"};
    private static final String[] PRICES = {"EGP 300", "EGP 600", "EGP 200"};
    private static final String[] BENEFITS = {
            "Pays the full activity fees.",
            "20% off activities, 4 guest passes and a locker.",
            "10% off activities. Needs a student ID."};

    private int plan = 0;
    private final Field name = new Field("Full name", "Mariam Youssef");
    private final Field phone = new Field("Phone", "01012345678");
    private final Field email = new Field("E-mail", "mariam@mail.com");
    private final Field birth = new Field("Birth date (optional)", "2004-05-31");
    private final Field locker = new Field("Locker number", "L-07");
    private final Field studentId = new Field("Student ID", "20240789");

    public RegisterPage(MainPane app) {
        super(app);
        // pressing Enter in a text box registers the member
        for (Field field : new Field[]{name, phone, email, birth, locker, studentId}) {
            field.getInput().setOnAction(e -> register());
        }
    }

    @Override
    public void refresh() {
        HBox plans = new HBox(14);
        for (int i = 0; i < PLANS.length; i++) {
            plans.getChildren().add(planCard(i));
        }

        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(14);
        form.add(name, 0, 0);
        form.add(phone, 1, 0);
        form.add(email, 0, 1);
        form.add(birth, 1, 1);
        if (plan == 1) form.add(locker, 0, 2);
        if (plan == 2) form.add(studentId, 0, 2);
        for (Node node : form.getChildren()) {
            Field field = (Field) node;
            field.setPrefWidth(360);
            GridPane.setHgrow(field, Priority.ALWAYS);
            GridPane.setValignment(field, VPos.TOP);
        }

        StyledButton register = StyledButton.primary("Register member");
        register.setOnAction(e -> register());
        StyledButton clear = StyledButton.secondary("Clear form");
        clear.setOnAction(e -> clearForm());

        Card details = new Card("Personal details");
        details.getChildren().addAll(form, row(10, register, clear));
        getChildren().setAll(new Banner("Register member", "Choose a membership, then fill in the details.", null),
                plans, details);
    }

    private ClickableBox planCard(int index) {
        Label benefit = Theme.muted(BENEFITS[index]);
        VBox content = new VBox(6,
                row(0, Theme.tag(PLANS[index], Theme.colorOfPlan(PLANS[index]))),
                row(5, Theme.heading(PRICES[index], 22), Theme.muted("per month")),
                benefit);
        ClickableBox box = new ClickableBox(content);
        box.setSelected(plan == index);
        box.setOnChoose(() -> {
            plan = index;
            refresh();
        });
        box.setPrefWidth(250);
        return grow(box);
    }

    private void register() {
        boolean ok = true;
        if (name.getText().isEmpty()) {
            name.setError("Enter the member's name.");
            ok = false;
        }
        if (!phone.getText().matches("\\+?\\d{8,15}")) {
            phone.setError("Enter 8 to 15 digits.");
            ok = false;
        }
        if (!email.getText().matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
            email.setError("Enter an address like name@mail.com.");
            ok = false;
        }
        if (plan == 1 && locker.getText().isEmpty()) {
            locker.setError("Premium members need a locker number.");
            ok = false;
        }
        if (plan == 2 && !StudentMember.isValidStudentId(studentId.getText())) {
            studentId.setError("Enter 6 to 10 digits.");
            ok = false;
        }
        LocalDate born = null;
        if (!birth.getText().isEmpty()) {
            try {
                born = LocalDate.parse(birth.getText());
                if (born.isAfter(LocalDate.now())) {
                    birth.setError("The birth date cannot be in the future.");
                    ok = false;
                }
            } catch (DateTimeParseException e) {
                birth.setError("Use year-month-day, like 2004-05-31.");
                ok = false;
            }
        }
        if (!ok) return;

        try {
            String id = Ids.next("M", club.getMembers(), m -> m.getId());
            Member member;
            if (plan == 1) {
                member = new PremiumMember(id, name.getText(), phone.getText(), email.getText(), locker.getText());
            } else if (plan == 2) {
                member = new StudentMember(id, name.getText(), phone.getText(), email.getText(), studentId.getText());
            } else {
                member = new StandardMember(id, name.getText(), phone.getText(), email.getText());
            }
            club.addMember(member);
            MemberExtras.setBirthDate(id, born);
            clearForm();
            app.openMembers(id);
            app.toast("Registered " + member.getName());
        } catch (IllegalArgumentException e) {
            app.showError(e);
        }
    }

    private void clearForm() {
        for (Field field : new Field[]{name, phone, email, birth, locker, studentId}) {
            field.clear();
        }
    }
}
