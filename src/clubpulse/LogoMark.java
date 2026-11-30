package clubpulse;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polyline;

/** The ClubPulse sign: a ball with a pulse line, drawn with shapes. */
public class LogoMark extends StackPane {
    public LogoMark(double size) {
        Circle ball = new Circle(size / 2, Color.web(Theme.ORANGE));
        Polyline pulse = new Polyline(
                0, 0, size * 0.16, 0, size * 0.26, -size * 0.22, size * 0.42, size * 0.22,
                size * 0.52, 0, size * 0.68, 0);
        pulse.setStroke(Color.WHITE);
        pulse.setStrokeWidth(Math.max(2, size * 0.07));
        getChildren().addAll(ball, pulse);
        setMinSize(size, size);
        setMaxSize(size, size);
    }
}
