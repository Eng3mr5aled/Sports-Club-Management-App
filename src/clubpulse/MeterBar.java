package clubpulse;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * A horizontal bar made of coloured parts, for example places taken, or members per type.
 * Each part is a share between 0 and 1; its position and width are bound to the width of the pane
 * and animate smoothly when rendered.
 */
public class MeterBar extends Pane {
    private static final double HEIGHT = 10;
    private double used = 0;

    public MeterBar() {
        Rectangle track = part(Color.web("#e6ddf8"));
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
        double clamped = Math.min(share, 1.0);
        double start = used;
        DoubleProperty progress = new SimpleDoubleProperty(0);
        Rectangle bar = part(Color.web(color));
        bar.xProperty().bind(widthProperty().multiply(start));
        bar.widthProperty().bind(widthProperty().multiply(clamped).multiply(progress));
        used += share;

        Timeline anim = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progress, 0)),
                new KeyFrame(Duration.millis(320), new KeyValue(progress, 1, Interpolator.EASE_OUT)));
        anim.play();
    }

    /** Installs a hover tooltip showing exact counts or percentages. */
    public void setTooltipText(String text) {
        Tooltip tip = new Tooltip(text);
        tip.setShowDelay(Duration.millis(120));
        Tooltip.install(this, tip);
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
