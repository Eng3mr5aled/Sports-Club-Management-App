package clubpulse;

import javafx.scene.control.Button;

/** A Button with our colours. It changes colour when the mouse is over it and shows keyboard focus. */
public class StyledButton extends Button {
    private String background;
    private String hoverBackground;
    private String textColor;
    private String borderColor;
    private boolean mouseOver;
    private boolean pressedByMouse; // then the keyboard focus ring is not needed

    private StyledButton(String text, String background, String hoverBackground, String textColor, String borderColor) {
        super(text);
        setFont(Theme.bold(12.5));
        setMinWidth(USE_PREF_SIZE);
        setColors(background, hoverBackground, textColor, borderColor);

        setOnMouseEntered(e -> {
            mouseOver = true;
            updateStyle();
        });
        setOnMouseExited(e -> {
            mouseOver = false;
            updateStyle();
        });
        setOnMousePressed(e -> {
            pressedByMouse = true;
            updateStyle();
        });
        focusedProperty().addListener((observable, hadFocus, hasFocus) -> {
            if (!hasFocus) pressedByMouse = false;
            updateStyle();
        });
    }

    /** The main action of a screen. */
    public static StyledButton primary(String text) {
        return new StyledButton(text, Theme.ORANGE, Theme.ORANGE_DARK, Theme.WHITE, Theme.ORANGE);
    }

    public static StyledButton secondary(String text) {
        return new StyledButton(text, Theme.WHITE, Theme.BACKGROUND, Theme.INK, "#c9d0df");
    }

    /** For the dark header bar. */
    public static StyledButton onDark(String text) {
        return new StyledButton(text, "transparent", "#26365f", Theme.WHITE, "#41527d");
    }

    public final void setColors(String background, String hoverBackground, String textColor, String borderColor) {
        this.background = background;
        this.hoverBackground = hoverBackground;
        this.textColor = textColor;
        this.borderColor = borderColor;
        updateStyle();
    }

    private void updateStyle() {
        String border = isFocused() && !pressedByMouse ? "#f29a4a" : borderColor;
        setStyle(Theme.box(mouseOver ? hoverBackground : background, border, 10)
                + " -fx-background-insets: 0; -fx-text-fill: " + textColor
                + "; -fx-padding: 8 16 8 16; -fx-cursor: hand;");
    }
}
