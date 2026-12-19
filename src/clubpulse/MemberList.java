package clubpulse;

import clubhub.ClubManager;
import clubhub.Member;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** [S2] A search box, Sort button, plan filter chips, and the matching members. The list updates live. */
public class MemberList extends VBox {
    private final ClubManager club;
    private final Field search = new Field("", "Search by name, ID, phone, or email");
    private final StyledButton clearBtn = StyledButton.secondary("x");
    private final SortButton sortBtn = new SortButton().compact();
    private final Chips planFilter = new Chips("All", "Standard", "Premium", "Student");
    private final VBox rows = new VBox(8);
    private String selectedId; // null while nobody is chosen
    private Runnable onSelect;

    public MemberList(ClubManager club) {
        super(10);
        this.club = club;

        clearBtn.compact(new Insets(7, 11, 7, 11), 10);
        clearBtn.setVisible(false);
        clearBtn.setManaged(false);
        clearBtn.setOnAction(e -> {
            search.clear();
            search.getInput().requestFocus();
        });

        search.getInput().textProperty().addListener((observable, oldText, newText) -> {
            boolean hasText = newText != null && !newText.trim().isEmpty();
            clearBtn.setVisible(hasText);
            clearBtn.setManaged(hasText);
            refresh();
        });

        planFilter.select(0);
        planFilter.setOnChange(this::refresh);
        sortBtn.setOnChange(this::refresh);

        HBox searchRow = Page.row(6, Page.grow(search), clearBtn, sortBtn);
        getChildren().addAll(searchRow, planFilter, rows);
    }

    public void filterByPlan(String plan) {
        search.clear();
        if ("Standard".equalsIgnoreCase(plan)) planFilter.select(1);
        else if ("Premium".equalsIgnoreCase(plan)) planFilter.select(2);
        else if ("Student".equalsIgnoreCase(plan)) planFilter.select(3);
        else planFilter.select(0);
    }

    public void refresh() {
        rows.getChildren().clear();
        String q = search.getText().toLowerCase();
        String chosenPlan = planFilter.getSelected() <= 0 ? null : planFilter.getValue();

        List<Member> found = new ArrayList<>();
        for (Member member : club.getMembersSorted(sortBtn.personComparator())) {
            if (chosenPlan != null && !member.getMembershipType().equalsIgnoreCase(chosenPlan)) continue;
            if (!q.isEmpty()) {
                boolean match = member.getName().toLowerCase().contains(q)
                        || member.getId().toLowerCase().contains(q)
                        || member.getPhone().toLowerCase().contains(q)
                        || member.getEmail().toLowerCase().contains(q);
                if (!match) continue;
            }
            found.add(member);
        }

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
                    : "No matching members found."));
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
        planFilter.select(0);
        selectedId = memberId;
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }
}
