package clubpulse;

import clubhub.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/** [S2] Search on the left, the chosen member's interactive profile on the right. */
public class MembersPage extends Page {
    private final MemberList list;
    private final VBox profile = new VBox();

    public MembersPage(MainPane app) {
        super(app);
        list = new MemberList(club);
        list.setOnSelect(this::showProfile);
    }

    public void select(String memberId) {
        list.select(memberId);
    }

    public void filterByPlan(String plan) {
        list.filterByPlan(plan);
    }

    @Override
    public void refresh() {
        StyledButton register = StyledButton.primary("Register member");
        register.setOnAction(e -> app.show(MainPane.REGISTER));
        String count = club.getMembers().size() == 1 ? "1 member" : club.getMembers().size() + " members";

        list.refresh();
        showProfile();
        getChildren().setAll(new Banner("Members", count + " registered.", register),
                new HBox(18, width(list, 340), grow(profile)));
    }

    private void showProfile() {
        Member member = list.getSelected();
        Card card = new Card();
        if (member == null) {
            card.setAlignment(Pos.CENTER);
            card.setMinHeight(300);
            card.getChildren().addAll(new LogoMark(54), Theme.heading("No member chosen", 17),
                    Theme.muted("Choose a member from the list to see their profile."));
            profile.getChildren().setAll(card);
            return;
        }

        VBox who = new VBox(5, Theme.heading(member.getName(), 22), row(8,
                Theme.tag(member.getMembershipType() + " member", Theme.colorOfPlan(member.getMembershipType())),
                Theme.muted(member.getId())));

        LocalDate born = MemberExtras.getBirthDate(member.getId());
        VBox contact = new VBox(9, fact("Phone", member.getPhone()), fact("E-mail", member.getEmail()),
                fact("Joined", member.getJoinDate().toString()),
                fact("Birth date", born == null ? "Not given" : born.toString()));
        VBox plan = new VBox(9, fact("Monthly fee", Fmt.money(member.getMonthlyFee())),
                fact("Discount", Fmt.discount(member)));
        if (member instanceof PremiumMember) {
            PremiumMember premium = (PremiumMember) member;
            plan.getChildren().addAll(fact("Locker", premium.getLockerNumber()),
                    fact("Guest passes", String.valueOf(premium.getGuestPasses())));
        } else if (member instanceof StudentMember) {
            plan.getChildren().add(fact("Student ID", ((StudentMember) member).getStudentId()));
        }
        GridPane facts = new GridPane();
        facts.setHgap(20);
        facts.add(contact, 0, 0);
        facts.add(plan, 1, 0);
        grow(contact).setPrefWidth(300);
        grow(plan).setPrefWidth(300);
        GridPane.setHgrow(contact, Priority.ALWAYS);
        GridPane.setHgrow(plan, Priority.ALWAYS);

        StyledButton enroll = StyledButton.primary("Enroll in activity");
        enroll.setOnAction(e -> app.openEnroll(member.getId(), null));
        StyledButton pay = StyledButton.secondary("Pay membership");
        pay.setOnAction(e -> payMembership(member));
        StyledButton edit = StyledButton.secondary("Edit details");
        edit.setOnAction(e -> openEditForm(member));
        StyledButton history = StyledButton.secondary("Payment history");
        history.setOnAction(e -> app.openHistory(member.getId()));
        FlowPane buttons = new FlowPane(9, 9, enroll, pay, edit, history);

        VBox activities = new VBox(8);
        for (SportsActivity a : club.getActivitiesSorted()) {
            if (!a.getParticipants().contains(member)) continue;
            VBox words = new VBox(1, Theme.strong(a.getName()),
                    Theme.muted(Fmt.slot(a.getSchedule()) + ", " + a.getSchedule().getVenue()));
            ClickableBox actBox = new ClickableBox(row(10, grow(words),
                    Theme.tag(a.getActivityType(), Theme.colorOf(a))));
            actBox.setInnerPadding(9);
            actBox.setOnChoose(() -> ActivityDetails.open(app, a));

            StyledButton drop = StyledButton.danger("Cancel");
            drop.compact(new Insets(6, 11, 6, 11), 10);
            drop.setOnAction(e -> app.confirm("Cancel enrollment",
                    "Remove " + member.getName() + " from " + a.getName() + "? The place becomes free.",
                    "Cancel enrollment", () -> {
                        try {
                            club.cancelEnrollment(member.getId(), a.getId());
                            refresh();
                            app.toast("Removed " + member.getName() + " from " + a.getName());
                        } catch (MemberNotFoundException ex) {
                            app.showError(ex);
                        }
                    }));

            activities.getChildren().add(row(8, grow(actBox), drop));
        }
        if (activities.getChildren().isEmpty()) {
            activities.getChildren().add(Theme.muted("Not enrolled in any activity."));
        }

        card.setSpacing(18);
        card.getChildren().addAll(row(15, new Avatar(member.getName(), 34), who), facts, buttons,
                Theme.heading("Activities", 14), activities);
        profile.getChildren().setAll(card);
    }

    private void payMembership(Member member) {
        app.confirm("Take membership payment",
                member.getName() + " pays " + Fmt.money(member.getMonthlyFee()) + " for one month.",
                "Take payment", () -> {
                    try {
                        Payment payment = club.payMembership(member.getId());
                        StyledButton done = StyledButton.primary("Done");
                        done.setOnAction(e -> app.closePopup());
                        app.showDialog("Payment taken", new ReceiptBox(payment), done);
                    } catch (ClubException e) {
                        app.showError(e);
                    }
                });
    }

    private void openEditForm(Member member) {
        Field name = new Field("Full name", "Name");
        Field phone = new Field("Phone", "01012345678");
        Field email = new Field("E-mail", "name@mail.com");
        name.setText(member.getName());
        phone.setText(member.getPhone());
        email.setText(member.getEmail());

        StyledButton cancel = StyledButton.secondary("Cancel");
        cancel.setOnAction(e -> app.closePopup());
        StyledButton save = StyledButton.primary("Save changes");
        save.setDefaultButton(true);
        save.setOnAction(e -> {
            // keep the old values so that a rejected change leaves the member as before
            String oldName = member.getName();
            String oldPhone = member.getPhone();
            String oldEmail = member.getEmail();
            try {
                member.setName(name.getText());
                member.setPhone(phone.getText());
                member.setEmail(email.getText());
                app.closePopup();
                refresh();
                app.toast("Changes saved");
            } catch (IllegalArgumentException ex) {
                member.setName(oldName);
                member.setPhone(oldPhone);
                member.setEmail(oldEmail);
                app.showError(ex);
            }
        });
        HBox buttons = new HBox(10, cancel, save);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Card form = new Card("Edit " + member.getName());
        form.getChildren().addAll(name, phone, email, buttons);
        app.openPopup(form, 440);
    }
}
