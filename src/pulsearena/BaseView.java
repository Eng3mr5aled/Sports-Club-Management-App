package pulsearena;

import clubhub.ClubManager;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Common parts of every screen: the facade, a "data changed" callback and the page layout. */
public abstract class BaseView implements Refreshable {
    protected final ClubManager club;
    protected final Runnable onChange;

    protected BaseView(ClubManager club, Runnable onChange) {
        this.club = club;
        this.onChange = onChange;
    }

    protected VBox page(String title, String subtitle, Node... content) {
        Label t = new Label(title);
        t.getStyleClass().add("page-title");
        Label s = new Label(subtitle);
        s.getStyleClass().add("page-subtitle");
        VBox box = new VBox(12, t, s);
        box.getChildren().addAll(content);
        box.setPadding(new Insets(24));
        box.getStyleClass().add("page");
        return box;
    }

    protected Label errorLabel() {
        Label l = new Label();
        l.getStyleClass().add("field-error");
        l.setManaged(false);
        l.visibleProperty().addListener((o, a, b) -> l.setManaged(b));
        l.setVisible(false);
        return l;
    }

    protected static void setError(Label l, String msg) {
        l.setText(msg == null ? "" : msg);
        l.setVisible(msg != null);
    }
}
