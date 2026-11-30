package pulsearena;

import javafx.scene.Node;

/** Every screen exposes its root node and can reload its data from ClubManager. */
public interface Refreshable {
    Node getView();
    void refresh();
}
