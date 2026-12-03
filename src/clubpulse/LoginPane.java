package clubpulse;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** [S5] Admin sign-in page for ClubPulse. */
public class LoginPane extends VBox {
    public static final String USER = "amrkhaled@gmail.com";
    public static final String PASS = "mora2006#";

    public LoginPane(Runnable onSuccess) {
        setStyle("-fx-background-color: " + Theme.WHITE + ";");

        HBox brand = new HBox(10, new LogoMark(38), Theme.heading("ClubPulse", 22));
        brand.setAlignment(Pos.CENTER_LEFT);
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox header = new HBox(16, brand, headerSpacer, Theme.tag("ADMIN PORTAL", Theme.ORANGE));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 56, 18, 56));
        header.setStyle("-fx-background-color: " + Theme.WHITE + "; -fx-border-color: transparent transparent "
                + "#eeebf2 transparent; -fx-border-width: 0 0 1 0;");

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
        previewCopy.setStyle(Theme.box(Theme.WHITE, "#e8e2f0", 16));

        HBox areas = new HBox(10,
                Theme.tag("MEMBERS", Theme.BLUE),
                Theme.tag("ACTIVITIES", Theme.TEAL),
                Theme.tag("PAYMENTS", Theme.PLUM));
        VBox preview = new VBox(16, previewCopy, areas);
        preview.setPadding(new Insets(20));
        preview.setStyle(Theme.box("#f5f1fb", "#f5f1fb", 22));

        VBox introduction = new VBox(18, eyebrow, headline, description, preview);
        introduction.setAlignment(Pos.CENTER_LEFT);
        introduction.setMaxWidth(560);
        HBox.setHgrow(introduction, Priority.ALWAYS);

        Field user = new Field("Username", "Enter your username");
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

        Label accessNote = Theme.muted("Secure access for authorized club administrators.");
        accessNote.setWrapText(true);
        VBox form = new VBox(18,
                Theme.heading("Welcome back", 28),
                Theme.muted("Sign in to manage your club."),
                user, pass, signIn, error, accessNote);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(34));
        form.setPrefWidth(430);
        form.setMinWidth(360);
        form.setMaxWidth(430);
        form.setStyle(Theme.box(Theme.WHITE, "#eeebf2", 20));

        HBox content = new HBox(58, introduction, form);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(48, 56, 56, 56));
        VBox.setVgrow(content, Priority.ALWAYS);
        getChildren().addAll(header, content);
    }
}
