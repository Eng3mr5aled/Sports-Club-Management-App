package clubpulse;

import clubhub.ClubManager;
import clubhub.Member;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/** [S2] A search box and the matching members. The list changes while you type. */
public class MemberList extends VBox {
    private final ClubManager club;
    private final Field search = new Field("", "Search members by name");
    private final VBox rows = new VBox(8);
    private String selectedId; // null while nobody is chosen
    private Runnable onSelect;

    public MemberList(ClubManager club) {
        super(10);
        this.club = club;
        // a listener on the text property runs on every change of the text
        search.getInput().textProperty().addListener((observable, oldText, newText) -> refresh());
        getChildren().addAll(search, rows);
    }

    public void refresh() {
        rows.getChildren().clear();
        List<Member> found = club.searchMembers(search.getText());
        for (Member member : found) {
            VBox words = new VBox(1, Theme.strong(member.getName()), Theme.muted(member.getId() + ", " + member.getPhone()));
            HBox content = Page.row(10, new Avatar(member.getName(), 17), Page.grow(words),
                    Theme.tag(member.getMembershipType(), Theme.colorOfPlan(member.getMembershipType())));
            content.setAlignment(Pos.CENTER_LEFT);
            ClickableBox box = new ClickableBox(content);
            box.setSelected(member.getId().equals(selectedId));
            box.setOnChoose(() -> {
                selectedId = member.getId();
                for (Node row : rows.getChildren()) {
                    ((ClickableBox) row).setSelected(row == box);
                }
                if (onSelect != null) onSelect.run();
            });
            rows.getChildren().add(box);
        }
        if (found.isEmpty()) {
            rows.getChildren().add(Theme.muted(club.getMembers().isEmpty()
                    ? "No members yet. Use Register member to add the first one."
                    : "No member has \"" + search.getText() + "\" in their name."));
        }
    }

    /** The chosen member, or null. */
    public Member getSelected() {
        for (Member member : club.getMembers()) {
            if (member.getId().equals(selectedId)) return member;
        }
        return null;
    }

    public void select(String memberId) {
        search.clear();
        selectedId = memberId;
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }
}
