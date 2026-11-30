package clubpulse;

import clubhub.Member;
import clubhub.SportsActivity;

import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** [S1] The popup with everything about one activity and who is in it. */
public final class ActivityDetails {
    private ActivityDetails() {
    }

    public static void open(MainPane app, SportsActivity activity) {
        FlowPane people = new FlowPane(8, 8);
        for (Member member : activity.getParticipants()) {
            HBox person = Page.row(8, new Avatar(member.getName(), 13), Theme.text(member.getName()));
            person.setStyle(Theme.box(Theme.WHITE, Theme.LINE, 20) + " -fx-padding: 4 12 4 4;");
            people.getChildren().add(person);
        }
        if (activity.getParticipants().isEmpty()) {
            people.getChildren().add(Theme.muted("Nobody is enrolled yet."));
        }

        VBox content = new VBox(9,
                Page.row(8, Theme.tag(activity.getActivityType(), Theme.colorOf(activity))),
                Page.fact("When", Fmt.day(activity.getSchedule().getDay()) + ", " + Fmt.time(activity.getSchedule())),
                Page.fact("Venue", activity.getSchedule().getVenue()),
                Page.fact("Coach", activity.getCoach().getName()),
                Page.fact("Base fee", Fmt.money(activity.getBaseFee())),
                Page.fact("Places", Fmt.places(activity) + " taken"),
                new MeterBar((double) activity.getEnrolledCount() / activity.getCapacity(), Theme.colorOf(activity)),
                Theme.heading("Participants", 13.5),
                people);

        StyledButton close = StyledButton.secondary("Close");
        close.setOnAction(e -> app.closePopup());
        StyledButton enroll = StyledButton.primary("Enroll a member");
        enroll.setOnAction(e -> {
            app.closePopup();
            app.openEnroll(null, activity.getId());
        });
        app.showDialog(activity.getName(), content, close, enroll);
    }
}
