package pulsearena;

import javafx.animation.*;
import javafx.event.EventTarget;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;

import java.util.function.DoubleFunction;

/** Small animation helpers that make the Clubix UI feel alive: hover lift, press squeeze, page fade-in, count-up. */
public final class Fx {
    private Fx() {}

    private static final String KEY = "fx.anim";

    /** One scene-wide listener: any node with these style classes gets hover and press animation, even if created later. */
    public static void install(Scene scene) {
        scene.addEventFilter(MouseEvent.MOUSE_ENTERED_TARGET, e -> {
            Node n = pick(e.getTarget());
            if (n == null) return;
            if (n.getStyleClass().contains("stat-card")) to(n, 1.04, -4, 160);
            else if (n.getStyleClass().contains("nav-button")) to(n, 1.0, 0, 160, 5);
            else if (n.getStyleClass().contains("button")) to(n, 1.05, 0, 120);
            else if (isCell(n)) to(n, 1.06, 0, 120);
        });
        scene.addEventFilter(MouseEvent.MOUSE_EXITED_TARGET, e -> {
            Node n = pick(e.getTarget());
            if (n != null) to(n, 1.0, 0, 160, 0);
        });
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            Node n = pick(e.getTarget());
            if (n != null && (n.getStyleClass().contains("button") || n.getStyleClass().contains("stat-card"))) to(n, 0.95, 0, 70);
        });
        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            Node n = pick(e.getTarget());
            if (n != null && (n.getStyleClass().contains("button") || n.getStyleClass().contains("stat-card"))) to(n, n.getStyleClass().contains("stat-card") ? 1.04 : 1.05, n.getStyleClass().contains("stat-card") ? -4 : 0, 120);
        });
    }

    private static boolean isCell(Node n) {
        return n.getStyleClass().contains("cell-group") || n.getStyleClass().contains("cell-personal")
                || n.getStyleClass().contains("cell-tournament");
    }

    private static Node pick(EventTarget t) {
        if (!(t instanceof Node)) return null;
        Node n = (Node) t;
        // walk up a few levels so hovering a button's text still finds the button
        for (int i = 0; i < 4 && n != null; i++, n = n.getParent()) {
            var sc = n.getStyleClass();
            if (sc.contains("stat-card") || sc.contains("button") || sc.contains("nav-button") || isCell(n)) return n;
        }
        return null;
    }

    private static void to(Node n, double scale, double lift, int ms) { to(n, scale, lift, ms, n.getTranslateX()); }

    private static void to(Node n, double scale, double lift, int ms, double shiftX) {
        Object old = n.getProperties().get(KEY);
        if (old instanceof Animation) ((Animation) old).stop();
        Timeline t = new Timeline(new KeyFrame(Duration.millis(ms),
                new KeyValue(n.scaleXProperty(), scale, Interpolator.EASE_BOTH),
                new KeyValue(n.scaleYProperty(), scale, Interpolator.EASE_BOTH),
                new KeyValue(n.translateYProperty(), lift, Interpolator.EASE_BOTH),
                new KeyValue(n.translateXProperty(), shiftX, Interpolator.EASE_BOTH)));
        n.getProperties().put(KEY, t);
        t.play();
    }

    /** Fade and slide a page in when you switch screens. */
    public static void pageIn(Node n) {
        n.setOpacity(0);
        n.setTranslateY(16);
        ParallelTransition p = new ParallelTransition(
                new Timeline(new KeyFrame(Duration.millis(320), new KeyValue(n.opacityProperty(), 1, Interpolator.EASE_OUT))),
                new Timeline(new KeyFrame(Duration.millis(320), new KeyValue(n.translateYProperty(), 0, Interpolator.EASE_OUT))));
        p.play();
    }

    /** Pop a node in with a small scale-up. */
    public static void popIn(Node n, int delayMs) {
        n.setOpacity(0);
        n.setScaleX(0.9);
        n.setScaleY(0.9);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(380),
                new KeyValue(n.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(n.scaleXProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(n.scaleYProperty(), 1, Interpolator.EASE_OUT)));
        t.setDelay(Duration.millis(delayMs));
        t.play();
    }

    /** Count a number up from zero to its value. */
    public static void countUp(Label label, double target, DoubleFunction<String> format) {
        label.setText(format.apply(0));
        Timeline t = new Timeline();
        int steps = 24;
        for (int i = 1; i <= steps; i++) {
            double v = target * (1 - Math.pow(1 - (double) i / steps, 3));
            t.getKeyFrames().add(new KeyFrame(Duration.millis(i * 30), e -> label.setText(format.apply(v))));
        }
        t.getKeyFrames().add(new KeyFrame(Duration.millis((steps + 1) * 30), e -> label.setText(format.apply(target))));
        t.play();
    }

    /** Gentle endless pulse, used on the login logo. */
    public static void pulse(Node n) {
        ScaleTransition s = new ScaleTransition(Duration.seconds(1.6), n);
        s.setFromX(1); s.setFromY(1); s.setToX(1.07); s.setToY(1.07);
        s.setAutoReverse(true);
        s.setCycleCount(Animation.INDEFINITE);
        s.setInterpolator(Interpolator.EASE_BOTH);
        s.play();
    }
}
