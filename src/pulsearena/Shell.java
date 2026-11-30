package pulsearena;

import clubhub.ClubManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

/** [S5] Main window: BorderPane with sidebar navigation. Wires ClubManager into every screen. */
public class Shell {
    private final BorderPane root = new BorderPane();
    private final StackPane content = new StackPane();
    private final Label pageTitle = new Label();
    private final ToggleGroup nav = new ToggleGroup();
    private final VBox sidebar = new VBox(4);
    private final List<Refreshable> views = new ArrayList<>();

    public Shell(ClubManager club, Runnable onLogout) {
        Runnable changed = this::refreshAll;
        Refreshable dashboard = new DashboardView(club, changed);
        Refreshable activities = new ActivitiesView(club, changed);
        Refreshable members = new MembersView(club, changed);
        Refreshable register = new RegisterMemberView(club, changed);
        Refreshable coaches = new CoachesView(club, changed);
        Refreshable timetable = new TimetableView(club, changed);
        Refreshable enroll = new EnrollView(club, changed);
        Refreshable payment = new PaymentView(club, changed);
        Refreshable history = new HistoryView(club, changed);

        Label name = new Label(Branding.APP_NAME);
        name.getStyleClass().add("sidebar-name");
        Label tag = new Label(Branding.TAGLINE);
        tag.getStyleClass().add("sidebar-tag");
        VBox brand = new VBox(4, Branding.logoView(72), name, tag);
        brand.setAlignment(Pos.CENTER);
        brand.setPadding(new Insets(10, 0, 14, 0));
        sidebar.getChildren().add(brand);

        group("OVERVIEW");
        add("Dashboard", dashboard);
        group("ACTIVITIES");
        add("Activities", activities);
        add("Weekly Timetable", timetable);
        add("Coaches", coaches);
        group("MEMBERS");
        add("Members", members);
        add("Register Member", register);
        group("MONEY");
        add("Enroll", enroll);
        add("Payments", payment);
        add("Payment History", history);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Button logout = new Button("Log out");
        logout.getStyleClass().add("nav-button");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> onLogout.run());
        sidebar.getChildren().addAll(spacer, logout);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(16, 12, 16, 12));
        sidebar.setPrefWidth(220);

        pageTitle.getStyleClass().add("section-title");
        Label who = new Label("Signed in as " + LoginView.USER);
        who.getStyleClass().add("stat-label");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox top = new HBox(pageTitle, sp, who);
        top.getStyleClass().add("topbar");
        top.setPadding(new Insets(12, 20, 12, 20));

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("page");
        root.setLeft(sidebar);
        root.setTop(top);
        root.setCenter(scroll);

        ((ToggleButton) nav.getToggles().get(0)).setSelected(true);
    }

    private void group(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("nav-group");
        sidebar.getChildren().add(l);
    }

    private void add(String text, Refreshable view) {
        views.add(view);
        ToggleButton b = new ToggleButton(text);
        b.getStyleClass().add("nav-button");
        b.setToggleGroup(nav);
        b.setMaxWidth(Double.MAX_VALUE);
        b.selectedProperty().addListener((o, was, is) -> {
            if (is) {
                view.refresh();
                content.getChildren().setAll(view.getView());
                Fx.pageIn(view.getView());
                pageTitle.setText(text);
            }
        });
        // keep one button always selected
        b.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, e -> { if (b.isSelected()) e.consume(); });
        sidebar.getChildren().add(b);
    }

    private void refreshAll() { for (Refreshable v : views) v.refresh(); }

    public javafx.scene.Parent getView() { return root; }
}
