package clubpulse;

import clubhub.*;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** All colours, fonts and text styles in one place. Change a colour here and the whole app follows. */
public final class Theme {
    public static final String NAVY = "#23193e";
    public static final String INK = "#2b2439";
    public static final String MUTED = "#777182";
    public static final String LINE = "#ddd9e2";
    public static final String BACKGROUND = "#efeee9";
    public static final String WHITE = "#ffffff";
    public static final String CREAM = "#f8f7f2";
    public static final String PITCH = "#5e8f0a";
    public static final String ORANGE = "#6e49d9";
    public static final String ORANGE_DARK = "#5b38c5";
    public static final String BLUE = "#6e49d9";
    public static final String TEAL = "#0b8f8a";
    public static final String PLUM = "#c2478f";
    public static final String GOLD = "#9a6b08";
    public static final String RED = "#c02a2a";
    public static final String DEEP = "#23193e";
    public static final String LILAC = "#23193e";
    public static final String PALE_LILAC = "#f3ebfb";
    public static final String SUBTITLE_LILAC = "#d8ccef";
    public static final String LIME = "#b8f34a";

    private Theme() {
    }

    public static Font regular(double size) {
        return Font.font("Manrope", size);
    }

    public static Font bold(double size) {
        return Font.font("Manrope", FontWeight.BOLD, size);
    }

    public static Font heavy(double size) {
        return Font.font("Manrope ExtraBold", size);
    }

    public static Color parseColor(String color) {
        if (color == null || color.equalsIgnoreCase("transparent")) {
            return Color.TRANSPARENT;
        }
        return Color.web(color);
    }

    public static Background fill(String color, double radius) {
        return new Background(new BackgroundFill(parseColor(color), new CornerRadii(radius), Insets.EMPTY));
    }

    public static Background fill(Color color, double radius) {
        return new Background(new BackgroundFill(color, new CornerRadii(radius), Insets.EMPTY));
    }

    public static Border stroke(String color, double radius, double width) {
        return new Border(new BorderStroke(
                parseColor(color), BorderStrokeStyle.SOLID, new CornerRadii(radius), new BorderWidths(width)));
    }

    /** Pure JavaFX box styling (Background + Border, no CSS strings). */
    public static void styleBox(Region node, String background, String border, double radius) {
        styleBox(node, background, border, radius, 1.5);
    }

    public static void styleBox(Region node, String background, String border, double radius, double borderWidth) {
        node.setBackground(fill(background, radius));
        node.setBorder(stroke(border, radius, borderWidth));
    }

    public static DropShadow hoverShadow() {
        return new DropShadow(14, 0, 4, Color.web(NAVY, 0.14));
    }

    public static DropShadow popupShadow() {
        return new DropShadow(28, 0, 10, Color.web(NAVY, 0.28));
    }

    private static Label label(String text, Font font, String color) {
        Label label = new Label(text);
        label.setFont(font);
        label.setTextFill(Color.web(color));
        return label;
    }

    public static Label text(String text) {
        return label(text, regular(13), INK);
    }

    /** Secondary text. Wraps to the next line when there is not enough room. */
    public static Label muted(String text) {
        Label label = label(text, regular(12.5), MUTED);
        label.setWrapText(true);
        return label;
    }

    public static Label strong(String text) {
        return label(text, bold(13.5), INK);
    }

    public static Label heading(String text, double size) {
        return label(text, heavy(size), INK);
    }

    public static Label colored(String text, Font font, String color) {
        return label(text, font, color);
    }

    /** A small rounded tag, for example the membership type. */
    public static Label tag(String text, String color) {
        Label label = label(text, bold(11), color);
        label.setBackground(fill(Color.web(color, 0.12), 20));
        label.setPadding(new Insets(3, 9, 3, 9));
        label.setMinWidth(Label.USE_PREF_SIZE);
        return label;
    }

    /** Legacy helper kept for untouched screens. Prefer styleBox() for pure JavaFX styling. */
    public static String box(String background, String border, int radius) {
        return "-fx-background-color: " + background + "; -fx-background-radius: " + radius
                + "; -fx-border-color: " + border + "; -fx-border-radius: " + radius + "; -fx-border-width: 1.5;";
    }

    public static String colorOf(SportsActivity activity) {
        if (activity instanceof Tournament) return PLUM;
        if (activity instanceof PersonalTraining) return TEAL;
        return BLUE;
    }

    public static String colorOfPlan(String membershipType) {
        if (membershipType.equals("Premium")) return GOLD;
        if (membershipType.equals("Student")) return PITCH;
        return BLUE;
    }
}
