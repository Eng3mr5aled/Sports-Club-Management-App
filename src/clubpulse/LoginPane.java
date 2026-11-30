package clubpulse;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** [S5] Admin login: a pitch on the left, the form on the right. Demo login: admin / 1234. */
public class LoginPane extends HBox {
    public static final String USER = "admin";
    public static final String PASS = "1234";

    public LoginPane(Runnable onSuccess) {
        // left side
        VBox words = new VBox(14,
                new LogoMark(72),
                Theme.colored("ClubPulse", Theme.heavy(46), Theme.WHITE),
                Theme.colored("Members, classes and payments in one place.", Theme.regular(15), "#eee8ff"));
        words.setAlignment(Pos.CENTER);
        StackPane left = new StackPane(new PitchPane(0, true, 0.32), words);
        left.setMinWidth(0);
        HBox.setHgrow(left, Priority.ALWAYS);

        // right side
        Field user = new Field("Username", "admin");
        Field pass = new Field("Password", new PasswordField(), "Your password");
        Label error = Theme.colored("", Theme.bold(12.5), Theme.RED);
        StyledButton signIn = StyledButton.primary("Sign in");
        signIn.setMaxWidth(Double.MAX_VALUE);
        signIn.setDefaultButton(true); // Enter presses this button

        signIn.setOnAction(e -> {
            if (user.getText().equals(USER) && pass.getInput().getText().equals(PASS)) {
                onSuccess.run();
            } else {
                pass.clear();
                error.setText("Wrong username or password.");
                pass.getInput().requestFocus();
            }
        });

        VBox form = new VBox(16,
                Theme.heading("Welcome back", 28),
                Theme.muted("Sign in to manage the club."),
                user, pass, signIn, error,
                Theme.muted("Demo account: " + USER + " / " + PASS));
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(40, 60, 40, 60));
        form.setPrefWidth(460);
        form.setMinWidth(460);
        form.setStyle("-fx-background-color: " + Theme.CREAM + ";");

        getChildren().addAll(left, form);
    }
}
