package clubpulse;

import javafx.scene.layout.FlowPane;

import java.util.ArrayList;

/** A row of buttons where exactly one can be selected. Used for filters and short choices. */
public class Chips extends FlowPane {
    private final ArrayList<StyledButton> buttons = new ArrayList<>();
    private int selected = -1;
    private Runnable onChange;

    public Chips(String... options) {
        super(8, 8); // horizontal and vertical gaps
        for (String option : options) {
            add(option);
        }
    }

    public void add(String option) {
        StyledButton button = StyledButton.secondary(option);
        int index = buttons.size();
        button.setOnAction(e -> {
            select(index);
            if (onChange != null) onChange.run();
        });
        buttons.add(button);
        getChildren().add(button);
        paint(index);
    }

    /** Selects an option without calling the change handler. Use -1 for no selection. */
    public void select(int index) {
        int old = selected;
        selected = index;
        if (old >= 0) paint(old);
        if (index >= 0) paint(index);
    }

    private void paint(int index) {
        StyledButton button = buttons.get(index);
        if (index == selected) {
            button.setColors(Theme.NAVY, Theme.NAVY, Theme.WHITE, Theme.NAVY);
        } else {
            button.setColors(Theme.CREAM, Theme.BACKGROUND, Theme.INK, "#cfc3ea");
        }
    }

    public int getSelected() {
        return selected;
    }

    public String getValue() {
        return selected < 0 ? null : buttons.get(selected).getText();
    }

    public void setOnChange(Runnable onChange) {
        this.onChange = onChange;
    }
}
