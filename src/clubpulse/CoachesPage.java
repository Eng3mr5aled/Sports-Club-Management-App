package clubpulse;

import clubhub.*;

import javafx.geometry.Pos;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** [S3] The coaches, what they teach (clickable), timetable link, Sort button, and a form to add one. */
public class CoachesPage extends Page {
    private final SortButton sortBtn = new SortButton();

    public CoachesPage(MainPane app) {
        super(app);
        sortBtn.setOnChange(this::refresh);
    }

    @Override
    public void refresh() {
        StyledButton add = StyledButton.primary("Add coach");
        add.setOnAction(e -> openForm());

        FlowPane cards = new FlowPane(14, 14);
        for (Coach coach : club.getCoachesSorted(sortBtn.personComparator())) {
            cards.getChildren().add(third(card(coach), cards));
        }
        if (club.getCoaches().isEmpty()) {
            cards.getChildren().add(Theme.muted("No coaches yet. Use Add coach to create the first one."));
        }
        String count = club.getCoaches().size() == 1 ? "1 coach" : club.getCoaches().size() + " coaches";
        getChildren().setAll(new Banner("Coaches", count + " work at the club.", add),
                row(10, space(), sortBtn),
                cards);
    }

    private Card card(Coach coach) {
        VBox who = new VBox(4, Theme.heading(coach.getName(), 17), row(0, Theme.tag(coach.getSpecialty(), Theme.PITCH)));
        VBox sessions = new VBox(7);
        for (SportsActivity a : club.getActivitiesSorted()) {
            if (a.getCoach().equals(coach)) {
                VBox info = new VBox(1, Theme.strong(a.getName()), Theme.muted(Fmt.slot(a.getSchedule())));
                ClickableBox item = new ClickableBox(row(8, grow(info),
                        Theme.colored("->", Theme.bold(11), Theme.MUTED)));
                item.setInnerPadding(8);
                item.setOnChoose(() -> ActivityDetails.open(app, a));
                sessions.getChildren().add(item);
            }
        }
        if (sessions.getChildren().isEmpty()) sessions.getChildren().add(Theme.muted("No activities yet."));

        StyledButton viewTimetable = StyledButton.secondary("View in timetable");
        viewTimetable.setMaxWidth(Double.MAX_VALUE);
        viewTimetable.setOnAction(e -> app.openTimetableForCoach(coach.getId()));

        Card card = new Card();
        card.getChildren().addAll(row(13, new Avatar(coach.getName(), 26), who),
                fact("Hourly rate", Fmt.money(coach.getHourlyRate())),
                new VBox(2, Theme.text(coach.getPhone()), Theme.text(coach.getEmail())),
                Theme.heading("Teaches", 13.5), sessions, viewTimetable);
        return card;
    }

    private void openForm() {
        Field name = new Field("Full name", "Mona Fathy");
        Field specialty = new Field("Specialty", "Tennis");
        Field phone = new Field("Phone", "01012345678");
        Field email = new Field("E-mail", "mona@clubpulse.com");
        Field rate = new Field("Hourly rate (EGP)", "150");

        StyledButton cancel = StyledButton.secondary("Cancel");
        cancel.setOnAction(e -> app.closePopup());
        StyledButton save = StyledButton.primary("Add coach");
        save.setDefaultButton(true);
        save.setOnAction(e -> {
            if (name.getText().isEmpty()) {
                name.setError("Enter the coach's name.");
            } else if (specialty.getText().isEmpty()) {
                specialty.setError("Enter what the coach teaches.");
            } else {
                try {
                    double hourly = Input.amount(rate.getText(), "The hourly rate");
                    String id = Ids.next("C", club.getCoaches(), c -> c.getId());
                    club.addCoach(new Coach(id, name.getText(), phone.getText(), email.getText(),
                            specialty.getText(), hourly));
                    app.closePopup();
                    refresh();
                    app.toast("Added coach " + name.getText());
                } catch (IllegalArgumentException ex) {
                    app.showError(ex);
                }
            }
        });
        HBox buttons = new HBox(10, cancel, save);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Card form = new Card("Add coach");
        form.getChildren().addAll(name, specialty, phone, email, rate, buttons);
        app.openPopup(form, 440);
    }
}
