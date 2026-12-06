package clubpulse;

import clubhub.Member;
import clubhub.MemberNotFoundException;
import clubhub.SportsActivity;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** [S1] The popup with everything about one activity and interactive participant pills. */
public final class ActivityDetails {
    private ActivityDetails() {
    }

    public static void open(MainPane app, SportsActivity activity) {
        FlowPane people = new FlowPane(8, 8);
        for (Member member : activity.getParticipants()) {
            HBox memberLink = Page.row(7, new Avatar(member.getName(), 13), Theme.text(member.getName()));
            memberLink.setCursor(Cursor.HAND);
            Tooltip.install(memberLink, new Tooltip("Open " + member.getName() + "'s profile"));
            memberLink.setOnMouseClicked(e -> {
                app.closePopup();
                app.openMembers(member.getId());
            });

            StyledButton remove = StyledButton.danger("x");
            remove.compact(new Insets(1, 6, 1, 6), 12);
            remove.setTooltip(new Tooltip("Remove " + member.getName() + " from " + activity.getName()));
            remove.setOnAction(e -> app.confirm("Remove participant",
                    "Remove " + member.getName() + " from " + activity.getName() + "? Their place will open up.",
                    "Remove", () -> {
                        try {
                            app.getClub().cancelEnrollment(member.getId(), activity.getId());
                            app.closePopup();
                            app.refresh();
                            app.toast("Removed " + member.getName() + " from " + activity.getName());
                            open(app, activity);
                        } catch (MemberNotFoundException ex) {
                            app.showError(ex);
                        }
                    }));

            HBox pill = Page.row(6, memberLink, remove);
            pill.setAlignment(Pos.CENTER_LEFT);
            pill.setPadding(new Insets(4, 6, 4, 5));
            Theme.styleBox(pill, Theme.CREAM, Theme.LINE, 20);
            people.getChildren().add(pill);
        }
        if (activity.getParticipants().isEmpty()) {
            people.getChildren().add(Theme.muted("Nobody is enrolled yet."));
        }

        // Clickable coach link that opens the timetable filtered to that coach
        Label coachLink = Theme.colored(activity.getCoach().getName() + " ->", Theme.bold(13.5), Theme.ORANGE);
        coachLink.setCursor(Cursor.HAND);
        Tooltip.install(coachLink, new Tooltip("View " + activity.getCoach().getName() + "'s schedule"));
        coachLink.setOnMouseClicked(e -> {
            app.closePopup();
            app.openTimetableForCoach(activity.getCoach().getId());
        });
        HBox coachRow = new HBox(12, Page.width(Theme.muted("Coach"), 92), coachLink);
        coachRow.setAlignment(Pos.CENTER_LEFT);

        double ratio = (double) activity.getEnrolledCount() / activity.getCapacity();
        MeterBar meter = new MeterBar(ratio, Theme.colorOf(activity));
        meter.setTooltipText(activity.getEnrolledCount() + " of " + activity.getCapacity()
                + " places taken (" + Math.round(ratio * 100) + "%)");

        VBox content = new VBox(9,
                Page.row(8, Theme.tag(activity.getActivityType(), Theme.colorOf(activity))),
                Page.fact("When", Fmt.day(activity.getSchedule().getDay()) + ", " + Fmt.time(activity.getSchedule())),
                Page.fact("Venue", activity.getSchedule().getVenue()),
                coachRow,
                Page.fact("Base fee", Fmt.money(activity.getBaseFee())),
                Page.fact("Places", Fmt.places(activity) + " taken"),
                meter,
                Theme.heading("Participants", 13.5),
                people);

        StyledButton close = StyledButton.secondary("Close");
        close.setOnAction(e -> app.closePopup());
        StyledButton enroll = StyledButton.primary("Enroll a member");
        enroll.setDisable(activity.isFull());
        enroll.setOnAction(e -> {
            app.closePopup();
            app.openEnroll(null, activity.getId());
        });
        app.showDialog(activity.getName(), content, close, enroll);
    }
}
