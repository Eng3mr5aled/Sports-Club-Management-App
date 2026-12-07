package clubpulse;

import clubhub.*;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;

/**
 * [S5] The main window. It is a StackPane: the BorderPane (header, menu, page) is at the bottom,
 * and popups, global search results, and short messages are placed on top of it.
 */
public class MainPane extends StackPane {
    public static final int DASHBOARD = 0, ACTIVITIES = 1, TIMETABLE = 2, COACHES = 3, MEMBERS = 4,
            REGISTER = 5, ENROLL = 6, PAYMENTS = 7, HISTORY = 8;
    private static final String[] NAMES = {"Dashboard", "Activities", "Timetable", "Coaches", "Members",
            "Register member", "Enroll member", "Payments", "Payment history"};

    private final ClubManager club;
    private final BorderPane frame = new BorderPane();
    private final ScrollPane scroll = new ScrollPane();
    private final Page[] pages;
    private final StyledButton[] menuButtons = new StyledButton[NAMES.length];
    private final ArrayList<StackPane> popups = new ArrayList<>();
    private final TextField globalSearch = new TextField();
    private final VBox searchDropdown = new VBox(6);
    private final Thread clockThread;
    private Thread messageThread;
    private Label message;
    private int current = -1;

    public MainPane(ClubManager club, Runnable onSignOut) {
        this.club = club;
        pages = new Page[]{
                new DashboardPage(this), new ActivitiesPage(this), new TimetablePage(this), new CoachesPage(this),
                new MembersPage(this), new RegisterPage(this), new EnrollPage(this), new PaymentsPage(this),
                new HistoryPage(this)};

        Label clock = Theme.colored("", Theme.bold(12.5), "#d8ccef");
        clockThread = new Thread(new ClockTask(clock));
        clockThread.start();

        frame.setTop(header(clock, onSignOut));
        frame.setLeft(menu());
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setBackground(Theme.fill(Theme.BACKGROUND, 0));
        scroll.setPadding(Insets.EMPTY);
        frame.setCenter(scroll);
        frame.setBackground(Theme.fill(Theme.BACKGROUND, 0));

        setupSearchDropdown();
        getChildren().addAll(frame, searchDropdown);

        // Keyboard shortcuts: Escape closes search/popup, Ctrl+K focuses search, Ctrl+1..9 switches pages
        setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent e) {
                if (e.getCode() == KeyCode.ESCAPE) {
                    if (searchDropdown.isVisible()) {
                        hideSearch();
                    } else {
                        closePopup();
                    }
                    e.consume();
                } else if (e.isShortcutDown() && e.getCode() == KeyCode.K) {
                    if (popups.isEmpty()) {
                        globalSearch.requestFocus();
                        globalSearch.selectAll();
                    }
                    e.consume();
                } else if (e.isShortcutDown() && popups.isEmpty()) {
                    int idx = digitKeyToIndex(e.getCode());
                    if (idx >= 0 && idx < pages.length) {
                        hideSearch();
                        show(idx);
                        e.consume();
                    }
                }
            }
        });
        show(DASHBOARD);
    }

    private int digitKeyToIndex(KeyCode code) {
        if (code == KeyCode.DIGIT1) return 0;
        if (code == KeyCode.DIGIT2) return 1;
        if (code == KeyCode.DIGIT3) return 2;
        if (code == KeyCode.DIGIT4) return 3;
        if (code == KeyCode.DIGIT5) return 4;
        if (code == KeyCode.DIGIT6) return 5;
        if (code == KeyCode.DIGIT7) return 6;
        if (code == KeyCode.DIGIT8) return 7;
        if (code == KeyCode.DIGIT9) return 8;
        return -1;
    }

    private HBox header(Label clock, Runnable onSignOut) {
        globalSearch.setPromptText("Search members or activities... (Ctrl+K)");
        globalSearch.setFont(Theme.regular(12.5));
        globalSearch.setPrefWidth(320);
        globalSearch.setMaxWidth(360);
        globalSearch.setPadding(new Insets(7, 14, 7, 14));
        Theme.styleBox(globalSearch, Theme.CREAM, "#4b3a7a", 18, 1.2);
        globalSearch.textProperty().addListener((obs, oldText, newText) -> updateSearchResults(newText));
        globalSearch.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (isFocused && !globalSearch.getText().trim().isEmpty()) {
                updateSearchResults(globalSearch.getText());
            } else if (!isFocused) {
                Platform.runLater(() -> {
                    if (!searchDropdown.isHover()) hideSearch();
                });
            }
        });

        Region leftSpace = new Region();
        HBox.setHgrow(leftSpace, Priority.ALWAYS);
        Region rightSpace = new Region();
        HBox.setHgrow(rightSpace, Priority.ALWAYS);

        StyledButton signOut = StyledButton.onDark("Sign out");
        signOut.setOnAction(e -> onSignOut.run());
        HBox bar = new HBox(12, new LogoMark(42), Theme.colored("ClubPulse", Theme.heavy(20), Theme.WHITE),
                leftSpace, globalSearch, rightSpace,
                clock, new Rectangle(1, 24, Color.web("#4b3a7a")), new Avatar("Admin", 15),
                Theme.colored(LoginPane.USER, Theme.bold(12.5), Theme.WHITE), signOut);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 20, 12, 20));
        bar.setBackground(Theme.fill(Theme.NAVY, 0));
        return bar;
    }

    private void setupSearchDropdown() {
        searchDropdown.setVisible(false);
        searchDropdown.setManaged(false);
        searchDropdown.setMaxWidth(420);
        searchDropdown.setMaxHeight(Region.USE_PREF_SIZE);
        searchDropdown.setPadding(new Insets(10));
        Theme.styleBox(searchDropdown, Theme.CREAM, Theme.LINE, 14);
        searchDropdown.setEffect(Theme.popupShadow());
        StackPane.setAlignment(searchDropdown, Pos.TOP_CENTER);
        StackPane.setMargin(searchDropdown, new Insets(62, 0, 0, 0));
    }

    private void updateSearchResults(String raw) {
        String q = raw == null ? "" : raw.trim().toLowerCase();
        if (q.isEmpty()) {
            hideSearch();
            return;
        }
        searchDropdown.getChildren().clear();
        int count = 0;

        for (Member m : club.getMembers()) {
            if (count >= 4) break;
            if (m.getName().toLowerCase().contains(q)
                    || m.getId().toLowerCase().contains(q)
                    || m.getPhone().toLowerCase().contains(q)) {
                VBox words = new VBox(1, Theme.strong(m.getName()),
                        Theme.muted("Member - " + m.getId() + " - " + m.getMembershipType()));
                ClickableBox item = new ClickableBox(Page.row(10, new Avatar(m.getName(), 14), Page.grow(words),
                        Theme.tag(m.getMembershipType(), Theme.colorOfPlan(m.getMembershipType()))));
                item.setInnerPadding(8);
                item.setOnChoose(() -> {
                    hideSearch();
                    globalSearch.clear();
                    openMembers(m.getId());
                });
                searchDropdown.getChildren().add(item);
                count++;
            }
        }

        int actCount = 0;
        for (SportsActivity a : club.getActivitiesSorted()) {
            if (actCount >= 4) break;
            if (a.getName().toLowerCase().contains(q)
                    || a.getCoach().getName().toLowerCase().contains(q)
                    || a.getSchedule().getVenue().toLowerCase().contains(q)) {
                VBox words = new VBox(1, Theme.strong(a.getName()),
                        Theme.muted("Activity - " + Fmt.slot(a.getSchedule()) + " - " + a.getSchedule().getVenue()));
                ClickableBox item = new ClickableBox(Page.row(10,
                        new Circle(5, Color.web(Theme.colorOf(a))), Page.grow(words),
                        Theme.tag(a.getActivityType(), Theme.colorOf(a))));
                item.setInnerPadding(8);
                item.setOnChoose(() -> {
                    hideSearch();
                    globalSearch.clear();
                    ActivityDetails.open(this, a);
                });
                searchDropdown.getChildren().add(item);
                actCount++;
            }
        }

        if (searchDropdown.getChildren().isEmpty()) {
            Label empty = Theme.muted("No members or activities match \"" + raw.trim() + "\".");
            empty.setPadding(new Insets(6));
            searchDropdown.getChildren().add(empty);
        }
        searchDropdown.setVisible(true);
        searchDropdown.setManaged(true);
    }

    private void hideSearch() {
        searchDropdown.setVisible(false);
        searchDropdown.setManaged(false);
    }

    private VBox menu() {
        VBox box = new VBox(5);
        box.setPadding(new Insets(18, 12, 18, 12));
        box.setPrefWidth(204);
        box.setMinWidth(204);
        box.setBackground(Theme.fill(Theme.CREAM, 0));
        box.setBorder(new Border(new BorderStroke(
                Color.TRANSPARENT, Color.web(Theme.LINE), Color.TRANSPARENT, Color.TRANSPARENT,
                BorderStrokeStyle.NONE, BorderStrokeStyle.SOLID, BorderStrokeStyle.NONE, BorderStrokeStyle.NONE,
                CornerRadii.EMPTY, new BorderWidths(0, 1, 0, 0), Insets.EMPTY)));
        String[] dots = {Theme.ORANGE, Theme.BLUE, Theme.BLUE, Theme.BLUE, Theme.PITCH, Theme.PITCH,
                Theme.PLUM, Theme.PLUM, Theme.PLUM};
        for (int i = 0; i < NAMES.length; i++) {
            StyledButton button = StyledButton.secondary(NAMES[i]);
            button.setGraphic(new Circle(4, Color.web(dots[i])));
            button.setGraphicTextGap(12);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(new MenuHandler(i));
            menuButtons[i] = button;
            if (i == ACTIVITIES || i == MEMBERS || i == ENROLL) VBox.setMargin(button, new Insets(14, 0, 0, 0));
            box.getChildren().add(button);
        }
        return box;
    }

    /** Inner class: one handler object for each menu button, remembering which page it opens. */
    private class MenuHandler implements EventHandler<ActionEvent> {
        private final int page;

        MenuHandler(int page) {
            this.page = page;
        }

        @Override
        public void handle(ActionEvent e) {
            hideSearch();
            show(page);
        }
    }

    public void show(int page) {
        current = page;
        for (int i = 0; i < menuButtons.length; i++) {
            if (i == page) menuButtons[i].setColors(Theme.NAVY, Theme.NAVY, Theme.WHITE, Theme.NAVY);
            else menuButtons[i].setColors("transparent", Theme.BACKGROUND, Theme.INK, "transparent");
        }
        pages[page].refresh();
        pages[page].setBackground(Theme.fill(Theme.BACKGROUND, 0));
        scroll.setContent(pages[page]);
        scroll.setVvalue(0);

        pages[page].setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(160), pages[page]);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }

    /** Shows the Members page with this member chosen. */
    public void openMembers(String memberId) {
        ((MembersPage) pages[MEMBERS]).select(memberId);
        show(MEMBERS);
    }

    /** Shows the Members page filtered to a specific membership plan. */
    public void openMembersWithPlan(String plan) {
        ((MembersPage) pages[MEMBERS]).filterByPlan(plan);
        show(MEMBERS);
    }

    /** Shows the Timetable page pre-filtered to a specific coach. */
    public void openTimetableForCoach(String coachId) {
        ((TimetablePage) pages[TIMETABLE]).filterByCoach(coachId);
        show(TIMETABLE);
    }

    /** Shows the Enroll page. A null id means that nothing is chosen. */
    public void openEnroll(String memberId, String activityId) {
        ((EnrollPage) pages[ENROLL]).select(memberId, activityId);
        show(ENROLL);
    }

    public void openHistory(String memberId) {
        ((HistoryPage) pages[HISTORY]).select(memberId);
        show(HISTORY);
    }

    /** Redraws the page on screen after the data has changed. */
    public void refresh() {
        pages[current].refresh();
    }

    public ClubManager getClub() {
        return club;
    }

    // ---------------- popups ----------------

    /** Dims the window and shows a box in the middle. Click outside or press Esc to close. */
    public void openPopup(Region box, double width) {
        hideSearch();
        Rectangle dim = new Rectangle();
        dim.setFill(Color.web(Theme.NAVY, 0.55));
        dim.widthProperty().bind(widthProperty());
        dim.heightProperty().bind(heightProperty());
        dim.setManaged(false);
        dim.setOnMouseClicked(e -> closePopup());

        box.setMaxWidth(width);
        box.setMaxHeight(Region.USE_PREF_SIZE);
        box.setEffect(Theme.popupShadow());
        StackPane layer = new StackPane(dim, box);

        // nothing under the new popup can be clicked or reached with Tab
        if (popups.isEmpty()) frame.setDisable(true);
        else popups.get(popups.size() - 1).setDisable(true);
        popups.add(layer);
        getChildren().add(layer);

        layer.setOpacity(0);
        box.setScaleX(0.96);
        box.setScaleY(0.96);
        FadeTransition fade = new FadeTransition(Duration.millis(150), layer);
        fade.setFromValue(0);
        fade.setToValue(1);
        ScaleTransition scale = new ScaleTransition(Duration.millis(160), box);
        scale.setFromX(0.96);
        scale.setFromY(0.96);
        scale.setToX(1.0);
        scale.setToY(1.0);
        new ParallelTransition(fade, scale).play();

        box.requestFocus();
    }

    public void closePopup() {
        if (popups.isEmpty()) return;
        getChildren().remove(popups.remove(popups.size() - 1));
        if (popups.isEmpty()) frame.setDisable(false);
        else popups.get(popups.size() - 1).setDisable(false);
    }

    public void showMessage(String title, String text) {
        StyledButton ok = StyledButton.primary("OK");
        ok.setDefaultButton(true);
        ok.setOnAction(e -> closePopup());
        showDialog(title, Theme.muted(text), ok);
        ok.requestFocus();
    }

    /** Asks before doing something; the action runs only if the user presses the yes button. */
    public void confirm(String title, String text, String yesText, Runnable action) {
        StyledButton no = StyledButton.secondary("Cancel");
        no.setOnAction(e -> closePopup());
        StyledButton yes = StyledButton.primary(yesText);
        yes.setDefaultButton(true);
        yes.setOnAction(e -> {
            closePopup();
            action.run();
        });
        showDialog(title, Theme.muted(text), no, yes);
        yes.requestFocus();
    }

    /** A popup with a title, any content and buttons on the right. */
    public void showDialog(String title, Region content, StyledButton... buttons) {
        HBox row = new HBox(10, buttons);
        row.setAlignment(Pos.CENTER_RIGHT);
        Label hint = Theme.muted("Click outside or press Esc to close");
        HBox footer = Page.row(12, hint, Page.space(), row);
        Card card = new Card();
        card.setSpacing(16);
        card.getChildren().addAll(Theme.heading(title, 18), content, footer);
        openPopup(card, 460);
    }

    /** [S5] The one central place that turns exceptions into friendly messages. */
    public void showError(Exception e) {
        String title = "Something went wrong";
        if (e instanceof ActivityFullException) title = "This activity is full";
        else if (e instanceof ScheduleConflictException) title = "Schedule clash";
        else if (e instanceof MemberNotFoundException) title = "Member not found";
        else if (e instanceof InvalidPaymentException) title = "Payment problem";
        else if (e instanceof ClubException) title = "Club error";
        else if (e instanceof IllegalArgumentException) title = "Please check your input";
        else if (e instanceof IllegalStateException) title = "Not possible";
        showMessage(title, e.getMessage());
    }

    // ---------------- short messages ----------------

    /** Shows a message at the bottom for three seconds with slide/fade motion. */
    public void toast(String text) {
        if (messageThread != null) messageThread.interrupt();
        getChildren().remove(message);
        Label label = Theme.colored(text, Theme.bold(13), Theme.WHITE);
        label.setBackground(Theme.fill(Theme.NAVY, 24));
        label.setPadding(new Insets(12, 22, 12, 22));
        label.setEffect(Theme.popupShadow());
        label.setMouseTransparent(true);
        StackPane.setAlignment(label, Pos.BOTTOM_CENTER);
        StackPane.setMargin(label, new Insets(0, 0, 24, 0));
        message = label;
        getChildren().add(label);

        label.setOpacity(0);
        label.setTranslateY(12);
        FadeTransition inFade = new FadeTransition(Duration.millis(180), label);
        inFade.setToValue(1);
        TranslateTransition inSlide = new TranslateTransition(Duration.millis(180), label);
        inSlide.setToY(0);
        new ParallelTransition(inFade, inSlide).play();

        messageThread = new Thread(() -> {
            try {
                Thread.sleep(3000);
                Platform.runLater(() -> {
                    FadeTransition outFade = new FadeTransition(Duration.millis(200), label);
                    outFade.setToValue(0);
                    outFade.setOnFinished(e -> getChildren().remove(label));
                    outFade.play();
                });
            } catch (InterruptedException e) {
                // a newer message replaced this one
            }
        });
        messageThread.start();
    }

    /** Stops the background threads. */
    public void close() {
        clockThread.interrupt();
        if (messageThread != null) messageThread.interrupt();
    }
}
