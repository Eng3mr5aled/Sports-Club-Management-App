package pulsearena;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** [S5] Admin login screen with the Clubix logo. Demo login: admin / admin123. */
public class LoginView {
    public static final String USER = "admin";
    public static final String PASS = "admin123";

    private final StackPane root = new StackPane();

    public LoginView(Runnable onSuccess) {
        Label title = new Label(Branding.APP_NAME);
        title.getStyleClass().add("login-title");
        Label tag = new Label(Branding.TAGLINE);
        tag.getStyleClass().add("login-tag");

        TextField user = new TextField();
        user.setPromptText("Username");
        PasswordField pass = new PasswordField();
        pass.setPromptText("Password");
        Label error = new Label();
        error.getStyleClass().add("field-error");
        Label hint = new Label("Demo login: " + USER + " / " + PASS);
        hint.getStyleClass().add("login-tag");

        Button login = new Button("Sign in");
        login.getStyleClass().add("primary-button");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setDefaultButton(true);
        Runnable attempt = () -> {
            if (USER.equals(user.getText().trim()) && PASS.equals(pass.getText())) onSuccess.run();
            else error.setText("Wrong username or password.");
        };
        login.setOnAction(e -> attempt.run());

        VBox card = new VBox(12, Branding.logoView(120), title, tag, user, pass, error, login, hint);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("login-card");
        card.setMaxWidth(360);
        card.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        card.setPadding(new Insets(32));
        root.getChildren().add(card);
        root.getStyleClass().add("login-root");
        root.setAlignment(Pos.CENTER);
        Node logo = card.getChildren().get(0);
        Fx.pulse(logo);
        Fx.popIn(card, 0);
        for (int i = 1; i < card.getChildren().size(); i++) Fx.popIn(card.getChildren().get(i), 120 + i * 60);
        // wrong password: shake the card
        login.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            if (!(USER.equals(user.getText().trim()) && PASS.equals(pass.getText()))) {
                javafx.animation.TranslateTransition sh = new javafx.animation.TranslateTransition(javafx.util.Duration.millis(60), card);
                sh.setFromX(-10); sh.setToX(10); sh.setCycleCount(6); sh.setAutoReverse(true);
                sh.setOnFinished(x -> card.setTranslateX(0));
                sh.play();
            }
        });
    }

    public javafx.scene.Parent getView() { return root; }
}
