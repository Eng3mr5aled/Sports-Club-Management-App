package clubpulse;

import clubhub.ClubManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** [S5] Application entry point: login scene, then the main shell. Pass --empty to start with no demo data. */
public class ClubPulseApp extends Application {
    private Stage stage;
    private ClubManager club;

    @Override public void start(Stage stage) throws Exception {
        this.stage = stage;
        club = new ClubManager();
        if (!getParameters().getRaw().contains("--empty")) SeedData.load(club);
        stage.setTitle(Branding.WINDOW_TITLE);
        if (Branding.logoImage() != null) stage.getIcons().add(Branding.logoImage());
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        showLogin();
        stage.show();
    }

    private void showLogin() {
        Scene s = new Scene(new LoginView(this::showShell).getView(), 1180, 740);
        applyCss(s);
        stage.setScene(s);
    }

    private void showShell() {
        Scene s = new Scene(new Shell(club, this::showLogin).getView(), 1180, 740);
        applyCss(s);
        stage.setScene(s);
    }

    private void applyCss(Scene s) {
        java.net.URL css = getClass().getResource("/clubpulse-full.css");
        if (css != null) s.getStylesheets().add(css.toExternalForm());
        Fx.install(s);
    }

    public static void main(String[] args) { launch(args); }
}
