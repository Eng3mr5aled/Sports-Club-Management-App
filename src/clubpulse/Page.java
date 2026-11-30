package clubpulse;

import clubhub.ClubManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Parent class of every screen. Each one decides how to draw itself in refresh(). */
public abstract class Page extends VBox {
    protected final MainPane app;
    protected final ClubManager club;

    protected Page(MainPane app) {
        super(18);
        this.app = app;
        this.club = app.getClub();
        setPadding(new Insets(22, 24, 28, 24));
    }

    /** Draws the page again from the current data. */
    public abstract void refresh();

    protected static HBox row(double gap, Node... nodes) {
        HBox box = new HBox(gap, nodes);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    /** An empty region that pushes the following nodes to the right. */
    protected static Region space() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

    /** Lets a node take the free width of its HBox. */
    protected static <T extends Region> T grow(T node) {
        HBox.setHgrow(node, Priority.ALWAYS);
        node.setMaxWidth(Double.MAX_VALUE);
        return node;
    }

    /** Makes three cards fill one line of a FlowPane, whatever the width of the window (binding). */
    protected static <T extends Region> T third(T card, FlowPane line) {
        card.prefWidthProperty().bind(line.widthProperty().subtract(2 * line.getHgap() + 4).divide(3));
        card.setMinWidth(Region.USE_PREF_SIZE);
        card.setMaxWidth(Region.USE_PREF_SIZE);
        return card;
    }

    /** A column with a fixed width. */
    protected static <T extends Region> T width(T node, double width) {
        node.setMinWidth(width);
        node.setPrefWidth(width);
        node.setMaxWidth(width);
        return node;
    }

    /** "Name .......... value" line used in detail boxes and receipts. */
    protected static HBox fact(String name, String value) {
        Label right = Theme.strong(value);
        right.setWrapText(true);
        HBox line = new HBox(12, width(Theme.muted(name), 92), grow(right));
        line.setAlignment(Pos.TOP_LEFT);
        return line;
    }
}
