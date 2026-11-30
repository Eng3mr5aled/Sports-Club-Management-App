package clubpulse;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * A horizontal bar made of coloured parts, for example places taken, or members per type.
 * Each part is a share between 0 and 1; its position and width are bound to the width of the pane.
 */
public class MeterBar extends Pane {
    private static final double HEIGHT = 10;
    private double used = 0;

    public MeterBar() {
        Rectangle track = part(Color.web("#e6eaf2"));
        track.widthProperty().bind(widthProperty());
        setMinSize(0, HEIGHT);
        setPrefSize(100, HEIGHT);
        setMaxHeight(HEIGHT);
    }

    public MeterBar(double share, String color) {
        this();
        addPart(share, color);
    }

    public void addPart(double share, String color) {
        if (share <= 0) return;
        Rectangle bar = part(Color.web(color));
        bar.xProperty().bind(widthProperty().multiply(used));
        bar.widthProperty().bind(widthProperty().multiply(Math.min(share, 1)));
        used += share;
    }

    private Rectangle part(Color color) {
        Rectangle r = new Rectangle(0, HEIGHT);
        r.setArcWidth(HEIGHT);
        r.setArcHeight(HEIGHT);
        r.setFill(color);
        getChildren().add(r);
        return r;
    }
}
