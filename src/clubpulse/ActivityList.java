package clubpulse;

import clubhub.ClubManager;
import clubhub.Member;
import clubhub.SportsActivity;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/** [S4] Activities to choose from, with Sort button, free places, and fee for the chosen member. */
public class ActivityList extends VBox {
    private final ClubManager club;
    private final SortButton sortBtn = new SortButton(true).compact();
    private final VBox rows = new VBox(8);
    private String selectedId;
    private Member lastMember;
    private Runnable onSelect;

    public ActivityList(ClubManager club) {
        super(8);
        this.club = club;
        sortBtn.select(SortMode.TIME_ASC);
        sortBtn.setOnChange(() -> refresh(lastMember));
        getChildren().addAll(Page.row(8, Theme.muted("Activities"), Page.space(), sortBtn), rows);
    }

    /** @param member the chosen member, or null if there is none yet */
    public void refresh(Member member) {
        this.lastMember = member;
        // remember which row has the keyboard focus, because all rows are made again
        int focused = -1;
        for (int i = 0; i < rows.getChildren().size(); i++) {
            if (rows.getChildren().get(i).isFocused()) focused = i;
        }
        rows.getChildren().clear();
        for (SportsActivity activity : club.getActivitiesSorted(sortBtn.activityComparator())) {
            VBox words = new VBox(2, Theme.strong(activity.getName()),
                    Theme.muted(Fmt.slot(activity.getSchedule()) + ", " + activity.getSchedule().getVenue()));

            HBox status;
            if (member != null && activity.getParticipants().contains(member)) {
                status = Page.row(0, Theme.tag("Enrolled", Theme.PITCH));
            } else if (activity.isFull()) {
                status = Page.row(0, Theme.tag("Full", Theme.RED));
            } else {
                status = Page.row(0, Theme.muted(Fmt.places(activity)));
            }

            double fee = member == null ? activity.getBaseFee() : activity.calculateFee(member);
            HBox money = Page.row(0, Theme.strong(Fmt.money(fee)));
            money.setAlignment(Pos.CENTER_RIGHT);

            ClickableBox box = new ClickableBox(Page.row(12,
                    new Circle(5, Color.web(Theme.colorOf(activity))), Page.grow(words),
                    Page.width(status, 68), Page.width(money, 94)));
            box.setSelected(activity.getId().equals(selectedId));
            box.setOnChoose(() -> {
                selectedId = activity.getId();
                if (onSelect != null) onSelect.run();
            });
            rows.getChildren().add(box);
        }
        if (club.getActivities().isEmpty()) {
            rows.getChildren().add(Theme.muted("No activities yet. Add one on the Activities screen."));
        }
        if (focused >= 0 && focused < rows.getChildren().size()) rows.getChildren().get(focused).requestFocus();
    }

    public SportsActivity getSelected() {
        for (SportsActivity activity : club.getActivities()) {
            if (activity.getId().equals(selectedId)) return activity;
        }
        return null;
    }

    public void select(String activityId) {
        selectedId = activityId;
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }
}
