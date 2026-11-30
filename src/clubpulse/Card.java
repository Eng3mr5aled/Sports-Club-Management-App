package clubpulse;

import javafx.geometry.Insets;
import javafx.scene.layout.VBox;

/** A white rounded box with an optional title. */
public class Card extends VBox {
    public Card() {
        super(12);
        setPadding(new Insets(18));
        setStyle(Theme.box(Theme.WHITE, Theme.LINE, 18));
    }

    public Card(String title) {
        this();
        getChildren().add(Theme.heading(title, 15));
    }
}
