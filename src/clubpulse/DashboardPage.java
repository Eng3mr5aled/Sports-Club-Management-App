package clubpulse;

import clubhub.*;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/** [S5] The first screen: clickable totals, members per type, places per activity, next sessions, payments. */
public class DashboardPage extends Page {
    private final SortButton activitySortBtn = new SortButton(true).compact();

    public DashboardPage(MainPane app) {
        super(app);
        activitySortBtn.select(SortMode.TIME_ASC);
        activitySortBtn.setOnChange(this::refresh);
    }

    @Override
    public void refresh() {
        DayOfWeek today = LocalDate.now().getDayOfWeek();
        int sessionsToday = 0;
        for (SportsActivity a : club.getActivities()) {
            if (a.getSchedule().getDay() == today) sessionsToday++;
        }
        String line = "Today is " + Fmt.day(today) + ". "
                + (sessionsToday == 0 ? "No sessions on the timetable."
                : sessionsToday == 1 ? "1 session on the timetable." : sessionsToday + " sessions on the timetable.");
        StyledButton register = StyledButton.primary("Register member");
        register.setOnAction(e -> app.show(MainPane.REGISTER));

        int enrolled = 0;
        for (Enrollment e : club.getEnrollments()) {
            if (e.isActive()) enrolled++;
        }
        HBox totals = new HBox(14,
                total("Members", String.valueOf(club.getMembers().size()), Theme.PITCH,
                        () -> app.show(MainPane.MEMBERS)),
                total("Activities", String.valueOf(club.getActivities().size()), Theme.BLUE,
                        () -> app.show(MainPane.ACTIVITIES)),
                total("Active enrollments", String.valueOf(enrolled), Theme.PLUM,
                        () -> app.show(MainPane.ENROLL)),
                total("Total revenue", Fmt.money(club.totalRevenue()), Theme.ORANGE,
                        () -> app.show(MainPane.HISTORY)));

        VBox left = new VBox(18, membersByType(), nextSessions());
        VBox right = new VBox(18, placesTaken(), latestPayments());
        HBox columns = new HBox(18, grow(left), grow(right));
        left.setPrefWidth(400);
        right.setPrefWidth(400);

        getChildren().setAll(new Banner("Dashboard", line, register), totals, columns);
    }

    private ClickableBox total(String caption, String value, String color, Runnable onClick) {
        Label number = Theme.heading(value, 25);
        number.setMinWidth(Region.USE_PREF_SIZE); // money is never cut short
        Label arrow = Theme.colored("->", Theme.bold(12), Theme.MUTED);
        HBox top = row(8, new Rectangle(28, 4, Color.web(color)), space(), arrow);
        VBox content = new VBox(4, top, number, Theme.muted(caption));
        ClickableBox card = new ClickableBox(content);
        card.setInnerPadding(16);
        card.setPrefWidth(200);
        card.setOnChoose(onClick);
        return grow(card);
    }

    private Card membersByType() {
        Card card = new Card("Members by type");
        Map<String, Integer> counts = club.membersPerType();
        if (counts.isEmpty()) {
            card.getChildren().add(Theme.muted("No members yet."));
            return card;
        }
        int totalMembers = club.getMembers().size();
        MeterBar bar = new MeterBar();
        StringBuilder tip = new StringBuilder();
        VBox legend = new VBox(6);
        for (String plan : counts.keySet()) {
            int count = counts.get(plan);
            double share = (double) count / totalMembers;
            bar.addPart(share, Theme.colorOfPlan(plan));
            if (tip.length() > 0) tip.append("  |  ");
            tip.append(plan).append(": ").append(count).append(" (").append(Math.round(share * 100)).append("%)");

            ClickableBox planRow = new ClickableBox(row(9,
                    new Circle(5, Color.web(Theme.colorOfPlan(plan))),
                    Theme.text(plan), space(), Theme.strong(String.valueOf(count)),
                    Theme.colored("->", Theme.bold(11), Theme.MUTED)));
            planRow.setInnerPadding(8);
            planRow.setOnChoose(() -> app.openMembersWithPlan(plan));
            legend.getChildren().add(planRow);
        }
        bar.setTooltipText(tip.toString());
        card.getChildren().addAll(bar, legend);
        return card;
    }

    private Card placesTaken() {
        Card card = new Card();
        card.getChildren().add(row(10, Theme.heading("Enrolled per activity", 16), space(), activitySortBtn));
        for (SportsActivity a : club.getActivitiesSorted(activitySortBtn.activityComparator())) {
            double ratio = (double) a.getEnrolledCount() / a.getCapacity();
            MeterBar bar = new MeterBar(ratio, Theme.colorOf(a));
            bar.setTooltipText(a.getName() + ": " + a.getEnrolledCount() + " / " + a.getCapacity()
                    + " places (" + Math.round(ratio * 100) + "%)");
            HBox count = row(6, Theme.strong(Fmt.places(a)));
            count.setAlignment(Pos.CENTER_RIGHT);
            ClickableBox item = new ClickableBox(row(12, width(Theme.text(a.getName()), 118), grow(bar), width(count, 56)));
            item.setInnerPadding(8);
            item.setOnChoose(() -> ActivityDetails.open(app, a));
            card.getChildren().add(item);
        }
        if (club.getActivities().isEmpty()) card.getChildren().add(Theme.muted("No activities yet."));
        return card;
    }

    /** Days from now until the next time this activity takes place. */
    private int daysAway(SportsActivity a) {
        int days = (a.getSchedule().getDay().getValue() - LocalDate.now().getDayOfWeek().getValue() + 7) % 7;
        if (days == 0 && a.getSchedule().getEnd().isBefore(LocalTime.now())) days = 7;
        return days;
    }

    private Card nextSessions() {
        Card card = new Card("Next sessions");
        List<SportsActivity> sessions = club.getActivitiesSorted((a, b) -> {
            int result = daysAway(a) - daysAway(b);
            return result != 0 ? result : a.getSchedule().getStart().compareTo(b.getSchedule().getStart());
        });
        for (int i = 0; i < sessions.size() && i < 4; i++) {
            SportsActivity a = sessions.get(i);
            String when = daysAway(a) == 0 ? "Today" : Fmt.day(a.getSchedule().getDay());
            VBox time = new VBox(1, Theme.strong(a.getSchedule().getStart().toString()), Theme.muted(when));
            VBox words = new VBox(1, Theme.strong(a.getName()),
                    Theme.muted(a.getSchedule().getVenue() + " with " + a.getCoach().getName()));
            ClickableBox box = new ClickableBox(row(12, width(time, 74),
                    new Rectangle(4, 32, Color.web(Theme.colorOf(a))), grow(words)));
            box.setOnChoose(() -> ActivityDetails.open(app, a));
            card.getChildren().add(box);
        }
        if (sessions.isEmpty()) card.getChildren().add(Theme.muted("The timetable is empty."));
        return card;
    }

    private Card latestPayments() {
        Card card = new Card("Latest payments");
        List<Payment> payments = club.getPayments();
        for (int i = payments.size() - 1; i >= 0 && i >= payments.size() - 4; i--) {
            Payment p = payments.get(i);
            VBox words = new VBox(1, Theme.strong(p.getMember().getName()), Theme.muted(p.getDescription()));
            VBox amountBox = new VBox(1, Theme.strong(Fmt.money(p.getAmount())),
                    Theme.colored("View receipt", Theme.bold(10.5), Theme.ORANGE));
            amountBox.setAlignment(Pos.CENTER_RIGHT);
            ClickableBox item = new ClickableBox(row(10, new Avatar(p.getMember().getName(), 15),
                    grow(words), amountBox));
            item.setInnerPadding(9);
            item.setOnChoose(() -> {
                StyledButton close = StyledButton.primary("Close");
                close.setOnAction(e -> app.closePopup());
                app.showDialog("Payment receipt", new ReceiptBox(p), close);
            });
            card.getChildren().add(item);
        }
        if (payments.isEmpty()) card.getChildren().add(Theme.muted("No payments yet."));
        return card;
    }
}
