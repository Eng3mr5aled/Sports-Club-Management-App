package clubpulse;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/** A coloured circle with a person's initials. */
public class Avatar extends StackPane {
    private static final String[] COLORS = {Theme.BLUE, Theme.PITCH, Theme.PLUM, Theme.TEAL, Theme.GOLD};

    public Avatar(String name, double radius) {
        Circle circle = new Circle(radius);
        circle.setFill(Color.web(COLORS[Math.abs(name.hashCode()) % COLORS.length]));

        String initials = "";
        for (String word : name.trim().split("\\s+")) {
            if (initials.length() < 2 && !word.isEmpty()) initials += word.substring(0, 1).toUpperCase();
        }
        // a StackPane puts the text on top of the circle, in the centre
        getChildren().addAll(circle, Theme.colored(initials, Theme.bold(radius * 0.75), Theme.WHITE));
        setMinSize(radius * 2, radius * 2);
        setMaxSize(radius * 2, radius * 2);
    }
}
