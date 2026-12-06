package clubpulse;

import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.util.Duration;

/** A row or card that can be chosen with the mouse, or with Tab then Enter / Space. */
public class ClickableBox extends HBox {
    private boolean selected;
    private boolean mouseOver;
    private boolean warning;
    private boolean pressedByMouse; // then the keyboard focus ring is not needed
    private Insets paddingInsets = new Insets(11, 13, 11, 13);
    private Runnable action;

    public ClickableBox(Node content) {
        getChildren().add(content);
        HBox.setHgrow(content, Priority.ALWAYS);
        if (content instanceof Region) ((Region) content).setMaxWidth(Double.MAX_VALUE);
        setFocusTraversable(true);
        setCursor(Cursor.HAND);
        updateStyle();

        setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) choose();
        });
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                choose();
                e.consume();
            }
        });
        setOnMouseEntered(e -> {
            mouseOver = true;
            updateStyle();
        });
        setOnMouseExited(e -> {
            mouseOver = false;
            animateScale(1.0);
            updateStyle();
        });
        setOnMousePressed(e -> {
            pressedByMouse = true;
            requestFocus();
            animateScale(0.985);
        });
        setOnMouseReleased(e -> animateScale(1.0));
        focusedProperty().addListener((observable, hadFocus, hasFocus) -> {
            if (!hasFocus) pressedByMouse = false;
            updateStyle();
        });
    }

    private void animateScale(double target) {
        ScaleTransition st = new ScaleTransition(Duration.millis(90), this);
        st.setToX(target);
        st.setToY(target);
        st.play();
    }

    public void setOnChoose(Runnable action) {
        this.action = action;
    }

    public void choose() {
        if (action != null) action.run();
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        updateStyle();
    }

    /** Red box, used to point at a problem. */
    public void setWarning(boolean warning) {
        this.warning = warning;
        updateStyle();
    }

    /** Inner space between the border and the content. */
    public void setInnerPadding(int pixels) {
        paddingInsets = new Insets(pixels);
        updateStyle();
    }

    private void updateStyle() {
        String background = selected ? "#f1ebff" : mouseOver ? "#f5ead0" : Theme.CREAM;
        String border = selected ? Theme.ORANGE
                : isFocused() && !pressedByMouse ? "#a978ff"
                : mouseOver ? Theme.ORANGE : Theme.LINE;
        if (warning) {
            background = "#fdecec";
            border = Theme.RED;
        }
        Theme.styleBox(this, background, border, 14);
        setPadding(paddingInsets);
        setEffect(mouseOver || selected ? Theme.hoverShadow() : null);
    }
}
