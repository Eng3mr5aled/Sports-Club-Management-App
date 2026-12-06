package clubpulse;

import clubhub.ClubManager;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.InputStream;

/** The application: one Stage, one Scene. Pass --empty to start without demo data. */
public class ClubPulseApp extends Application {
    private Scene scene;
    private ClubManager club;
    private MainPane mainPane; // null while the login screen is showing

    @Override
    public void start(Stage primaryStage) throws Exception {
        loadFonts();
        club = new ClubManager();
        if (!getParameters().getRaw().contains("--empty")) {
            SeedData.load(club);
        }
        scene = new Scene(new LoginPane(this::showMain), 1200, 720);
        primaryStage.setTitle("ClubPulse - Sports Club Management");
        InputStream iconStream = getClass().getResourceAsStream("/logo.png");
        if (iconStream != null) {
            primaryStage.getIcons().add(new Image(iconStream));
        }
        primaryStage.setMinWidth(1080);
        primaryStage.setMinHeight(620);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /** Called by JavaFX when the window closes: the background threads must stop too. */
    @Override
    public void stop() {
        if (mainPane != null) mainPane.close();
    }

    private void showMain() {
        mainPane = new MainPane(club, this::showLogin);
        scene.setRoot(mainPane);
        mainPane.requestFocus();
    }

    private void showLogin() {
        mainPane.close();
        mainPane = null;
        Parent login = new LoginPane(this::showMain);
        scene.setRoot(login);
    }

    /** The font files ship with the app, so it looks the same on every computer. */
    private void loadFonts() {
        String[] weights = {"Regular", "Bold", "ExtraBold"};
        for (String weight : weights) {
            Font.loadFont(getClass().getResourceAsStream("/fonts/Manrope-" + weight + ".ttf"), 13);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
