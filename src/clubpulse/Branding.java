package clubpulse;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.io.InputStream;

/** The app name, tagline and logo in one place. The logo is read from resources/logo.png. */
public final class Branding {
    public static final String APP_NAME = "ClubPulse";
    public static final String TAGLINE = "Move. Train. Belong.";
    public static final String WINDOW_TITLE = APP_NAME + " - Sports Club Management";

    private static Image logo;
    private Branding() {}

    public static Image logoImage() {
        if (logo == null) {
            InputStream in = Branding.class.getResourceAsStream("/clubpulse-logo.png");
            if (in != null) logo = new Image(in);
        }
        return logo;
    }

    /** Logo as a node of the given size. Falls back to a drawn badge if logo.png is missing. */
    public static Node logoView(double size) {
        Image img = logoImage();
        if (img != null) {
            ImageView v = new ImageView(img);
            v.setFitWidth(size);
            v.setFitHeight(size);
            v.setPreserveRatio(true);
            v.setSmooth(true);
            return v;
        }
        Circle c = new Circle(size / 2, Color.web("#ff8a1f"));
        Text t = new Text("C");
        t.setFont(Font.font("System", FontWeight.BOLD, size * 0.55));
        t.setFill(Color.WHITE);
        StackPane p = new StackPane(c, t);
        p.setAlignment(Pos.CENTER);
        return p;
    }
}
