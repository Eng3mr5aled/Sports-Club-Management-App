package clubpulse;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polyline;

import java.io.InputStream;

/** The ClubPulse emblem: loads /logo.png with a vector pulse fallback. */
public class LogoMark extends StackPane {
    private static Image cachedLogo;
    private static boolean loaded;

    private static Image loadLogo() {
        if (!loaded) {
            loaded = true;
            InputStream stream = LogoMark.class.getResourceAsStream("/logo.png");
            if (stream != null) {
                cachedLogo = new Image(stream);
            }
        }
        return cachedLogo;
    }

    public LogoMark(double size) {
        Image img = loadLogo();
        if (img != null && !img.isError()) {
            ImageView view = new ImageView(img);
            view.setFitWidth(size);
            view.setFitHeight(size);
            view.setPreserveRatio(true);
            view.setSmooth(true);
            getChildren().add(view);
        } else {
            Circle ball = new Circle(size / 2, Color.web(Theme.ORANGE));
            Polyline pulse = new Polyline(
                    0, 0, size * 0.16, 0, size * 0.26, -size * 0.22, size * 0.42, size * 0.22,
                    size * 0.52, 0, size * 0.68, 0);
            pulse.setStroke(Color.WHITE);
            pulse.setStrokeWidth(Math.max(2, size * 0.07));
            getChildren().addAll(ball, pulse);
        }
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
    }
}
