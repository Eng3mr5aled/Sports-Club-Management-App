package clubpulse;

import clubhub.*;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** [S4] Choose a member and an activity, then enroll them or cancel their enrollment. */
public class EnrollPage extends Page {
    private final MemberList members;
    private final ActivityList activities;
    private final VBox summary = new VBox();

    public EnrollPage(MainPane app) {
        super(app);
        members = new MemberList(club);
        activities = new ActivityList(club);
        members.setOnSelect(this::update);
        activities.setOnSelect(this::update);
    }

    /** Opens the page with these choices. A null id means that nothing is chosen. */
    public void select(String memberId, String activityId) {
        members.select(memberId);
        activities.select(activityId);
    }

    @Override
    public void refresh() {
        members.refresh();
        update();
        VBox left = new VBox(10, Theme.heading("1. Member", 15), members);
        VBox right = new VBox(10, Theme.heading("2. Activity", 15), activities);
        getChildren().setAll(new Banner("Enroll member", "The activity fee is paid when the member is enrolled.", null),
                summary, new HBox(18, width(left, 340), grow(right)));
    }

    /** Redraws the activity list (fees depend on the member) and the box that holds the button. */
    private void update() {
        Member member = members.getSelected();
        activities.refresh(member);
        SportsActivity activity = activities.getSelected();

        Card card = new Card();
        if (member == null || activity == null) {
            card.getChildren().add(row(0, Theme.muted(member == null && activity == null
                    ? "Choose a member and an activity."
                    : member == null ? "Now choose a member." : "Now choose an activity.")));
        } else {
            boolean enrolled = activity.getParticipants().contains(member);
            String detail;
            StyledButton button;
            if (enrolled) {
                detail = "Already enrolled. " + Fmt.slot(activity.getSchedule()) + ".";
                button = StyledButton.secondary("Cancel enrollment");
                button.setOnAction(e -> cancel(member, activity));
            } else {
                detail = "Fee " + Fmt.money(activity.calculateFee(member)) + " (" + member.getMembershipType()
                        + " member). " + Fmt.places(activity) + " places taken.";
                button = StyledButton.primary("Enroll and pay");
                button.setOnAction(e -> enroll(member, activity));
            }
            VBox words = new VBox(3, Theme.heading(member.getName() + " in " + activity.getName(), 16),
                    Theme.muted(detail));
            card.getChildren().add(row(14, new Avatar(member.getName(), 21), grow(words), button));
        }
        card.setMinHeight(82);
        card.setAlignment(Pos.CENTER_LEFT);
        summary.getChildren().setAll(card);
    }

    private void enroll(Member member, SportsActivity activity) {
        try {
            int before = club.getPayments().size();
            club.enroll(member.getId(), activity.getId());
            update();
            if (club.getPayments().size() > before) {
                StyledButton done = StyledButton.primary("Done");
                done.setOnAction(e -> app.closePopup());
                app.showDialog(member.getName() + " is enrolled",
                        new ReceiptBox(club.getPayments().get(club.getPayments().size() - 1)), done);
            } else {
                app.toast(member.getName() + " is enrolled in " + activity.getName());
            }
        } catch (ClubException | IllegalStateException e) {
            app.showError(e);
        }
    }

    private void cancel(Member member, SportsActivity activity) {
        app.confirm("Cancel enrollment",
                "Remove " + member.getName() + " from " + activity.getName() + "? The place becomes free.",
                "Cancel enrollment", () -> {
                    try {
                        club.cancelEnrollment(member.getId(), activity.getId());
                        update();
                        app.toast("Enrollment cancelled");
                    } catch (MemberNotFoundException e) {
                        app.showError(e);
                    }
                });
    }
}
