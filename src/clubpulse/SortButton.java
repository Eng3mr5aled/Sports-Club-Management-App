package clubpulse;

import clubhub.Payment;
import clubhub.Person;
import clubhub.Sorter;
import clubhub.SportsActivity;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

import java.util.Comparator;

/**
 * Reusable "Sort" button that opens a dropdown menu to sort data by Name or Date modified.
 * Used across all list/card screens in ClubPulse.
 */
public class SortButton extends HBox {
    private final StyledButton button = StyledButton.secondary("Sort");
    private final ContextMenu menu = new ContextMenu();
    private final ToggleGroup group = new ToggleGroup();
    private SortMode mode = SortMode.NAME_ASC;
    private Runnable onChange;

    public SortButton() {
        this(false);
    }

    public SortButton(boolean includeActivityExtras) {
        setAlignment(Pos.CENTER_LEFT);
        addOption(SortMode.NAME_ASC);
        addOption(SortMode.NAME_DESC);
        addOption(SortMode.MODIFIED_NEWEST);
        addOption(SortMode.MODIFIED_OLDEST);
        if (includeActivityExtras) {
            menu.getItems().add(new SeparatorMenuItem());
            addOption(SortMode.TIME_ASC);
            addOption(SortMode.FEE_ASC);
        }

        button.setTooltip(new Tooltip("Sorted by: " + mode.getLabel()));
        button.setOnAction(e -> {
            if (menu.isShowing()) {
                menu.hide();
            } else {
                menu.show(button, Side.BOTTOM, 0, 4);
            }
        });
        getChildren().add(button);
    }

    private void addOption(SortMode option) {
        RadioMenuItem item = new RadioMenuItem(option.getLabel());
        item.setUserData(option);
        item.setToggleGroup(group);
        item.setSelected(option == mode);
        item.setOnAction(e -> select(option));
        menu.getItems().add(item);
    }

    public void select(SortMode newMode) {
        if (newMode == null) return;
        this.mode = newMode;
        for (MenuItem mi : menu.getItems()) {
            if (mi instanceof RadioMenuItem && mi.getUserData() == newMode) {
                ((RadioMenuItem) mi).setSelected(true);
            }
        }
        button.setTooltip(new Tooltip("Sorted by: " + mode.getLabel()));
        if (onChange != null) onChange.run();
    }

    public SortMode getMode() {
        return mode;
    }

    public SortButton compact() {
        button.compact(new Insets(6, 12, 6, 12), 10);
        return this;
    }

    public void setOnChange(Runnable onChange) {
        this.onChange = onChange;
    }

    public Comparator<SportsActivity> activityComparator() {
        switch (mode) {
            case NAME_DESC:
                return Sorter.BY_NAME_DESC;
            case MODIFIED_NEWEST:
                return Sorter.BY_DATE_MODIFIED;
            case MODIFIED_OLDEST:
                return Sorter.BY_DATE_MODIFIED_ASC;
            case TIME_ASC:
                return Comparator.naturalOrder();
            case FEE_ASC:
                return Sorter.BY_FEE;
            case NAME_ASC:
            default:
                return Sorter.BY_NAME;
        }
    }

    public Comparator<Person> personComparator() {
        switch (mode) {
            case NAME_DESC:
                return Sorter.PERSON_BY_NAME_DESC;
            case MODIFIED_NEWEST:
                return Sorter.PERSON_BY_DATE_MODIFIED;
            case MODIFIED_OLDEST:
                return Sorter.PERSON_BY_DATE_MODIFIED_ASC;
            case NAME_ASC:
            default:
                return Sorter.PERSON_BY_NAME;
        }
    }

    public Comparator<Payment> paymentComparator() {
        switch (mode) {
            case NAME_DESC:
                return Sorter.PAYMENT_BY_NAME_DESC;
            case MODIFIED_OLDEST:
                return Sorter.PAYMENT_BY_DATE_MODIFIED_ASC;
            case NAME_ASC:
                return Sorter.PAYMENT_BY_NAME;
            case MODIFIED_NEWEST:
            default:
                return Sorter.PAYMENT_BY_DATE_MODIFIED;
        }
    }
}
