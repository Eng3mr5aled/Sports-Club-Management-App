package clubpulse;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** The green strip at the top of every page: title, one line of information and the main button. */
public class Banner extends StackPane {
    public Banner(String title, String information, Node action) {
        VBox words = new VBox(2,
                Theme.colored(title, Theme.heavy(26), Theme.WHITE),
                Theme.colored(information, Theme.regular(13), "#d5efe4"));
        words.setAlignment(Pos.CENTER_LEFT);

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox front = new HBox(words, space);
        front.setAlignment(Pos.CENTER_LEFT);
        front.setPadding(new Insets(0, 34, 0, 36));
        if (action != null) front.getChildren().add(action);

        getChildren().addAll(new PitchPane(18, false, 0.22), front);
        setMinHeight(112);
        setPrefHeight(112);
        setMaxHeight(112);
    }
}
