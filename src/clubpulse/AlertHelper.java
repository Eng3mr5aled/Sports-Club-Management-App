package clubpulse;

import clubhub.*;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/** [S5] The one central place that turns exceptions into friendly alerts. */
public final class AlertHelper {
    private AlertHelper() {}

    /** Code that may throw ClubException (or an IllegalArgumentException from Part 1 validation). */
    public interface Action { void run() throws Exception; }

    /** Runs the action. Returns true on success, shows an alert and returns false on failure. */
    public static boolean run(Action a) {
        try { a.run(); return true; }
        catch (Exception e) { handle(e); return false; }
    }

    public static void handle(Throwable t) {
        if (t instanceof ActivityFullException)
            show(Alert.AlertType.WARNING, "This activity is full", t.getMessage());
        else if (t instanceof ScheduleConflictException)
            show(Alert.AlertType.WARNING, "Schedule clash", t.getMessage());
        else if (t instanceof MemberNotFoundException)
            show(Alert.AlertType.ERROR, "Member not found", t.getMessage());
        else if (t instanceof InvalidPaymentException)
            show(Alert.AlertType.ERROR, "Payment problem", t.getMessage());
        else if (t instanceof ClubException)
            show(Alert.AlertType.ERROR, "Club error", t.getMessage());
        else if (t instanceof IllegalArgumentException)
            show(Alert.AlertType.WARNING, "Please check your input", t.getMessage());
        else if (t instanceof IllegalStateException)
            show(Alert.AlertType.WARNING, "Not possible", t.getMessage());
        else
            show(Alert.AlertType.ERROR, "Something went wrong", String.valueOf(t.getMessage()));
    }

    public static void info(String header, String message) { show(Alert.AlertType.INFORMATION, header, message); }
    public static void warn(String header, String message) { show(Alert.AlertType.WARNING, header, message); }

    public static boolean confirm(String header, String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        a.setTitle(Branding.APP_NAME);
        a.setHeaderText(header);
        style(a);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.YES;
    }

    private static void show(Alert.AlertType type, String header, String message) {
        Alert a = new Alert(type);
        a.setTitle(Branding.APP_NAME);
        a.setHeaderText(header);
        a.setContentText(message);
        style(a);
        a.showAndWait();
    }

    private static void style(Alert a) {
        java.net.URL css = AlertHelper.class.getResource("/clubpulse-full.css");
        if (css != null) a.getDialogPane().getStylesheets().add(css.toExternalForm());
    }
}
