package clubpulse;

import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/** A Button with our colours. It changes colour when the mouse is over it and shows keyboard focus. */
public class StyledButton extends Button {
    private String background;
    private String hoverBackground;
    private String textColor;
    private String borderColor;
    private boolean mouseOver;
    private boolean pressedByMouse; // then the keyboard focus ring is not needed
    private Insets buttonPadding = new Insets(8, 16, 8, 16);
    private double radius = 10;

    private StyledButton(String text, String background, String hoverBackground, String textColor, String borderColor) {
        super(text);
        setFont(Theme.bold(12.5));
        setMinWidth(USE_PREF_SIZE);
        setCursor(Cursor.HAND);
        setColors(background, hoverBackground, textColor, borderColor);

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
            animateScale(0.97);
            updateStyle();
        });
        setOnMouseReleased(e -> animateScale(1.0));
        focusedProperty().addListener((observable, hadFocus, hasFocus) -> {
            if (!hasFocus) pressedByMouse = false;
            updateStyle();
        });
    }

    private void animateScale(double target) {
        ScaleTransition st = new ScaleTransition(Duration.millis(80), this);
        st.setToX(target);
        st.setToY(target);
        st.play();
    }

    /** The main action of a screen. */
    public static StyledButton primary(String text) {
        return new StyledButton(text, Theme.ORANGE, Theme.ORANGE_DARK, Theme.WHITE, Theme.ORANGE);
    }

    public static StyledButton secondary(String text) {
        return new StyledButton(text, Theme.CREAM, Theme.BACKGROUND, Theme.INK, "#cfc3ea");
    }

    /** Compact danger action (e.g. inline remove / cancel). */
    public static StyledButton danger(String text) {
        return new StyledButton(text, "#fdecec", "#f8d4d4", Theme.RED, "#e8a5a5");
    }

    /** For the dark header bar. */
    public static StyledButton onDark(String text) {
        return new StyledButton(text, "transparent", "#29194c", Theme.WHITE, "#4b3a7a");
    }

    public StyledButton compact(Insets padding, double cornerRadius) {
        this.buttonPadding = padding;
        this.radius = cornerRadius;
        updateStyle();
        return this;
    }

    public final void setColors(String background, String hoverBackground, String textColor, String borderColor) {
        this.background = background;
        this.hoverBackground = hoverBackground;
        this.textColor = textColor;
        this.borderColor = borderColor;
        updateStyle();
    }

    private void updateStyle() {
        String border = isFocused() && !pressedByMouse ? "#a978ff" : borderColor;
        String bg = mouseOver ? hoverBackground : background;
        Theme.styleBox(this, bg, border, radius);
        setTextFill(Color.web(textColor));
        setPadding(buttonPadding);
        boolean solid = !"transparent".equalsIgnoreCase(bg);
        setEffect(mouseOver && solid && !isDisabled() ? Theme.hoverShadow() : null);
    }
}
