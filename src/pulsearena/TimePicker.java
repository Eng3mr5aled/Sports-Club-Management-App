package pulsearena;

import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;

import java.time.LocalTime;

/** Hour and minute Spinners used for start / end times. */
public class TimePicker extends HBox {
    private final Spinner<Integer> hour = new Spinner<>(0, 23, 9);
    private final Spinner<Integer> minute = new Spinner<>(0, 55, 0, 5);

    public TimePicker(LocalTime initial) {
        super(6);
        hour.setEditable(true);
        minute.setEditable(true);
        hour.setPrefWidth(75);
        minute.setPrefWidth(75);
        setTime(initial);
        getChildren().addAll(hour, new Label(":"), minute);
    }

    public LocalTime getTime() {
        hour.increment(0);
        minute.increment(0); // commits typed text
        return LocalTime.of(hour.getValue(), minute.getValue());
    }

    public void setTime(LocalTime t) {
        hour.getValueFactory().setValue(t.getHour());
        minute.getValueFactory().setValue(t.getMinute() - t.getMinute() % 5);
    }
}
