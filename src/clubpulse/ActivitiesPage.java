package clubpulse;

import clubhub.*;

import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/** [S1] All activities as cards, with a filter by type and a choice of order. */
public class ActivitiesPage extends Page {
    private final Chips filter = new Chips("All", "Group class", "Personal training", "Tournament");
    private final Chips order = new Chips("Time", "Fee", "Name");

    public ActivitiesPage(MainPane app) {
        super(app);
        filter.select(0);
        order.select(0);
        filter.setOnChange(this::refresh);
        order.setOnChange(this::refresh);
    }

    @Override
    public void refresh() {
        StyledButton add = StyledButton.primary("Add activity");
        add.setOnAction(e -> ActivityForm.open(app, "Add activity", null));

        List<SportsActivity> activities;
        if (order.getSelected() == 1) activities = club.getActivitiesSorted(Sorter.BY_FEE);
        else if (order.getSelected() == 2) activities = club.getActivitiesSorted(Sorter.BY_NAME);
        else activities = club.getActivitiesSorted();

        FlowPane cards = new FlowPane(14, 14);
        for (SportsActivity a : activities) {
            if (matches(a)) cards.getChildren().add(third(card(a), cards));
        }
        if (cards.getChildren().isEmpty()) {
            cards.getChildren().add(Theme.muted(activities.isEmpty()
                    ? "No activities yet. Use Add activity to create the first one."
                    : "No activity of this type."));
        }

        Label sortLabel = Theme.muted("Sort by");
        sortLabel.setMinWidth(Region.USE_PREF_SIZE);
        String count = activities.size() == 1 ? "1 activity" : activities.size() + " activities";
        filter.setPrefWrapLength(520);
        order.setPrefWrapLength(220);
        getChildren().setAll(new Banner("Activities", count + " in the club. Choose one to see who is in it.", add),
                row(10, filter, space(), sortLabel, order),
                cards);
    }

    private boolean matches(SportsActivity a) {
        int choice = filter.getSelected();
        if (choice == 1) return a instanceof GroupClass;
        if (choice == 2) return a instanceof PersonalTraining;
        if (choice == 3) return a instanceof Tournament;
        return true;
    }

    private ClickableBox card(SportsActivity a) {
        String color = Theme.colorOf(a);
        HBox places = row(8, Theme.muted(Fmt.places(a) + " places taken"), space());
        if (a.isFull()) places.getChildren().add(Theme.tag("Full", Theme.RED));
        places.setMinHeight(22); // every card has the same height, with or without the tag

        VBox content = new VBox(10,
                row(8, Theme.tag(a.getActivityType(), color), space(), Theme.strong(Fmt.money(a.getBaseFee()))),
                Theme.heading(a.getName(), 17),
                row(9, new Avatar(a.getCoach().getName(), 13), Theme.text(a.getCoach().getName())),
                Theme.muted(Fmt.slot(a.getSchedule()) + ", " + a.getSchedule().getVenue()),
                new MeterBar((double) a.getEnrolledCount() / a.getCapacity(), color),
                places);
        ClickableBox box = new ClickableBox(content);
        box.setOnChoose(() -> ActivityDetails.open(app, a));
        return box;
    }
}
