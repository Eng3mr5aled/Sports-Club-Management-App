package pulsearena;

import clubhub.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** [S2] Profile card with the fee summary of one member. */
public class MemberProfileCard extends VBox {
    private final ClubManager club;

    public MemberProfileCard(ClubManager club) {
        super(8);
        this.club = club;
        getStyleClass().add("card");
        setPrefWidth(300);
        setMinWidth(300);
        setPadding(new Insets(18));
        show(null);
    }

    public void show(Member m) {
        getChildren().clear();
        if (m == null) {
            Label h = new Label("Member profile");
            h.getStyleClass().add("section-title");
            getChildren().addAll(h, new Label("Select a member to see the profile card."));
            return;
        }
        Label ini = new Label(Fmt.initials(m.getName()));
        ini.getStyleClass().add("profile-initials");
        StackPane av = new StackPane(ini);
        av.getStyleClass().add("profile-avatar");
        av.setMinSize(80, 80);
        av.setMaxSize(80, 80);
        Label name = new Label(m.getName());
        name.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label badge = new Label(m.getMembershipType());
        badge.getStyleClass().addAll("badge", "badge-" + m.getMembershipType().toLowerCase());
        VBox top = new VBox(6, av, name, badge);
        top.setAlignment(Pos.CENTER);
        getChildren().add(top);
        add("Member ID", m.getId());
        add("Phone", m.getPhone());
        add("E-mail", m.getEmail());
        add("Joined", String.valueOf(m.getJoinDate()));
        if (MemberExtras.getBirthDate(m.getId()) != null) add("Born", String.valueOf(MemberExtras.getBirthDate(m.getId())));
        if (m instanceof PremiumMember) {
            PremiumMember p = (PremiumMember) m;
            add("Locker", p.getLockerNumber());
            add("Guest passes", String.valueOf(p.getGuestPasses()));
        } else if (m instanceof StudentMember) {
            add("Student ID", ((StudentMember) m).getStudentId());
        }
        Label f = new Label("Fee summary");
        f.getStyleClass().add("section-title");
        getChildren().add(f);
        add("Monthly fee", Fmt.money(m.getMonthlyFee()));
        add("Activity discount", (int) Math.round(m.getDiscountRate() * 100) + "%");
        double paid = 0;
        try {
            for (Payment p : club.getPaymentHistory(m.getId())) if (p.isPaid()) paid += p.getAmount();
        } catch (MemberNotFoundException e) {
            AlertHelper.handle(e);
        }
        add("Total paid", Fmt.money(paid));
        Label en = new Label("Active enrollments");
        en.getStyleClass().add("section-title");
        getChildren().add(en);
        boolean any = false;
        for (Enrollment e : club.getEnrollments()) {
            if (e.isActive() && e.getMember().equals(m)) {
                any = true;
                getChildren().add(new Label("- " + e.getActivity().getName() + "  " + Fmt.money(e.getActivity().calculateFee(m))));
            }
        }
        if (!any) getChildren().add(new Label("None"));
    }

    private void add(String k, String v) {
        Label l = new Label(k + ": " + v);
        l.setWrapText(true);
        getChildren().add(l);
    }
}
