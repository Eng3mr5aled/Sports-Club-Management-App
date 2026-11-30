package clubpulse;

import javafx.application.Platform;
import javafx.scene.control.Label;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Updates the clock in the header once a second, on its own thread. Only the JavaFX application
 * thread may change the screen, so the new text is sent to it with Platform.runLater().
 */
public class ClockTask implements Runnable {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("EEE d MMM,  HH:mm:ss", Locale.ENGLISH);
    private final Label label;

    public ClockTask(Label label) {
        this.label = label;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String now = LocalDateTime.now().format(FORMAT);
                Platform.runLater(() -> label.setText(now));
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            // interrupted while sleeping: the screen is closing, so the thread ends
        }
    }
}
