package clubpulse;

import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/** [S5] Admin sign-in page for ClubPulse with show/hide password toggle and shake feedback. */
public class LoginPane extends VBox {
    public static final String USER = "amrkhaled@gmail.com";
    public static final String PASS = "mora2006#";

    public LoginPane(Runnable onSuccess) {
        setBackground(Theme.fill(Theme.WHITE, 0));

        HBox brand = new HBox(10, new LogoMark(44), Theme.heading("ClubPulse", 22));
        brand.setAlignment(Pos.CENTER_LEFT);
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox header = new HBox(16, brand, headerSpacer, Theme.tag("ADMIN PORTAL", Theme.ORANGE));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 56, 18, 56));
        header.setBackground(Theme.fill(Theme.WHITE, 0));
        header.setBorder(new Border(new BorderStroke(
                Color.TRANSPARENT, Color.TRANSPARENT, Color.web("#eeebf2"), Color.TRANSPARENT,
                BorderStrokeStyle.NONE, BorderStrokeStyle.NONE, BorderStrokeStyle.SOLID, BorderStrokeStyle.NONE,
                CornerRadii.EMPTY, new BorderWidths(0, 0, 1, 0), Insets.EMPTY)));

        Label eyebrow = Theme.colored("YOUR CLUB, IN MOTION", Theme.bold(12), Theme.ORANGE);
        Label headline = Theme.heading("Your club,\nin great shape.", 38);
        headline.setWrapText(true);
        Label description = Theme.muted("Keep members, activities and payments moving together with one simple club management hub.");
        description.setFont(Theme.regular(14));

        Label previewTitle = Theme.colored("CLUBPULSE, AT A GLANCE", Theme.bold(11), Theme.BLUE);
        Label previewHeading = Theme.heading("Everything in sync.", 20);
        Label previewDescription = Theme.muted("Members, schedules and payments, all together in one place.");
        previewDescription.setFont(Theme.regular(12.5));
        VBox previewCopy = new VBox(8, previewTitle, previewHeading, previewDescription);
        previewCopy.setPadding(new Insets(20));
        Theme.styleBox(previewCopy, Theme.WHITE, "#e8e2f0", 16);

        HBox areas = new HBox(10,
                Theme.tag("MEMBERS", Theme.BLUE),
                Theme.tag("ACTIVITIES", Theme.TEAL),
                Theme.tag("PAYMENTS", Theme.PLUM));
        VBox preview = new VBox(16, previewCopy, areas);
        preview.setPadding(new Insets(20));
        Theme.styleBox(preview, "#f5f1fb", "#f5f1fb", 22);

        VBox introduction = new VBox(18, eyebrow, headline, description, preview);
        introduction.setAlignment(Pos.CENTER_LEFT);
        introduction.setMaxWidth(560);
        HBox.setHgrow(introduction, Priority.ALWAYS);

        Field user = new Field("Username", "Enter your username");

        // Password field with show/hide toggle (pure JavaFX, no CSS)
        PasswordField maskedPass = new PasswordField();
        maskedPass.setPromptText("Your password");
        maskedPass.setFont(Theme.regular(13));
        maskedPass.setPadding(new Insets(9, 12, 9, 12));
        Theme.styleBox(maskedPass, Theme.CREAM, "#cfc3ea", 10);

        TextField visiblePass = new TextField();
        visiblePass.setPromptText("Your password");
        visiblePass.setFont(Theme.regular(13));
        visiblePass.setPadding(new Insets(9, 12, 9, 12));
        Theme.styleBox(visiblePass, Theme.CREAM, "#cfc3ea", 10);
        visiblePass.setVisible(false);
        visiblePass.setManaged(false);
        visiblePass.textProperty().bindBidirectional(maskedPass.textProperty());

        maskedPass.focusedProperty().addListener((o, a, focused) ->
                Theme.styleBox(maskedPass, Theme.CREAM, focused ? Theme.ORANGE : "#cfc3ea", 10));
        visiblePass.focusedProperty().addListener((o, a, focused) ->
                Theme.styleBox(visiblePass, Theme.CREAM, focused ? Theme.ORANGE : "#cfc3ea", 10));

        StackPane passStack = new StackPane(maskedPass, visiblePass);
        HBox.setHgrow(passStack, Priority.ALWAYS);

        StyledButton togglePass = StyledButton.secondary("Show");
        togglePass.compact(new Insets(9, 12, 9, 12), 10);
        togglePass.setOnAction(e -> {
            boolean showing = visiblePass.isVisible();
            visiblePass.setVisible(!showing);
            visiblePass.setManaged(!showing);
            maskedPass.setVisible(showing);
            maskedPass.setManaged(showing);
            togglePass.setText(showing ? "Show" : "Hide");
            if (showing) maskedPass.requestFocus();
            else visiblePass.requestFocus();
        });

        HBox passRow = new HBox(8, passStack, togglePass);
        passRow.setAlignment(Pos.CENTER_LEFT);
        VBox passBox = new VBox(5, Theme.colored("Password", Theme.bold(12), Theme.MUTED), passRow);

        Label error = Theme.colored("", Theme.bold(12.5), Theme.RED);
        StyledButton signIn = StyledButton.primary("Sign in");
        signIn.setMaxWidth(Double.MAX_VALUE);
        signIn.setDefaultButton(true); // Enter presses this button

        Label accessNote = Theme.muted("Secure access for authorized club administrators.");
        accessNote.setWrapText(true);
        VBox form = new VBox(18,
                Theme.heading("Welcome back", 28),
                Theme.muted("Sign in to manage your club."),
                user, passBox, signIn, error, accessNote);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(34));
        form.setPrefWidth(430);
        form.setMinWidth(360);
        form.setMaxWidth(430);
        Theme.styleBox(form, Theme.WHITE, "#eeebf2", 20);
        form.setEffect(Theme.hoverShadow());

        signIn.setOnAction(e -> {
            if (user.getText().equals(USER) && maskedPass.getText().equals(PASS)) {
                onSuccess.run();
            } else {
                maskedPass.clear();
                error.setText("Wrong username or password.");
                shake(form);
                if (visiblePass.isVisible()) visiblePass.requestFocus();
                else maskedPass.requestFocus();
            }
        });

        HBox content = new HBox(58, introduction, form);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(48, 56, 56, 56));
        VBox.setVgrow(content, Priority.ALWAYS);
        getChildren().addAll(header, content);
    }

    private void shake(Region node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(55), node);
        tt.setFromX(0);
        tt.setByX(9);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.setOnFinished(e -> node.setTranslateX(0));
        tt.play();
    }
}
