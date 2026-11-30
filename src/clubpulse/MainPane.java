package clubpulse;

import clubhub.*;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;

/**
 * [S5] The main window. It is a StackPane: the BorderPane (header, menu, page) is at the bottom,
 * and popups and short messages are placed on top of it.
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
        scroll.setStyle("-fx-background: " + Theme.BACKGROUND + "; -fx-background-color: " + Theme.BACKGROUND
                + "; -fx-padding: 0;");
        frame.setCenter(scroll);
        getChildren().add(frame);

        // Escape closes the popup on top (anonymous inner class handler)
        setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent e) {
                if (e.getCode() == KeyCode.ESCAPE) closePopup();
            }
        });
        show(DASHBOARD);
    }

    private HBox header(Label clock, Runnable onSignOut) {
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        StyledButton signOut = StyledButton.onDark("Sign out");
        signOut.setOnAction(e -> onSignOut.run());
        HBox bar = new HBox(12, new LogoMark(36), Theme.colored("ClubPulse", Theme.heavy(20), Theme.WHITE), space,
                clock, new Rectangle(1, 24, Color.web("#4b3a7a")), new Avatar("Admin", 15),
                Theme.colored(LoginPane.USER, Theme.bold(12.5), Theme.WHITE), signOut);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 20, 12, 20));
        bar.setStyle("-fx-background-color: " + Theme.NAVY + ";");
        return bar;
    }

    private VBox menu() {
        VBox box = new VBox(5);
        box.setPadding(new Insets(18, 12, 18, 12));
        box.setPrefWidth(204);
        box.setMinWidth(204);
        box.setStyle("-fx-background-color: " + Theme.CREAM + "; -fx-border-color: transparent " + Theme.LINE
                + " transparent transparent;");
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
        scroll.setContent(pages[page]);
        scroll.setVvalue(0);
    }

    /** Shows the Members page with this member chosen. */
    public void openMembers(String memberId) {
        ((MembersPage) pages[MEMBERS]).select(memberId);
        show(MEMBERS);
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

    /** Dims the window and shows a box in the middle. Popups can be stacked. */
    public void openPopup(Region box, double width) {
        Rectangle dim = new Rectangle();
        dim.setFill(Color.web(Theme.NAVY, 0.55));
        dim.widthProperty().bind(widthProperty());
        dim.heightProperty().bind(heightProperty());
        dim.setManaged(false);

        box.setMaxWidth(width);
        box.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane layer = new StackPane(dim, box);

        // nothing under the new popup can be clicked or reached with Tab
        if (popups.isEmpty()) frame.setDisable(true);
        else popups.get(popups.size() - 1).setDisable(true);
        popups.add(layer);
        getChildren().add(layer);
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
        Card card = new Card();
        card.setSpacing(16);
        card.getChildren().addAll(Theme.heading(title, 18), content, row);
        openPopup(card, 440);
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

    /** Shows a message at the bottom for three seconds. A second thread does the waiting. */
    public void toast(String text) {
        if (messageThread != null) messageThread.interrupt();
        getChildren().remove(message);
        Label label = Theme.colored(text, Theme.bold(13), Theme.WHITE);
        label.setStyle("-fx-background-color: " + Theme.NAVY + "; -fx-background-radius: 24; -fx-padding: 12 22 12 22;");
        label.setMouseTransparent(true);
        StackPane.setAlignment(label, Pos.BOTTOM_CENTER);
        StackPane.setMargin(label, new Insets(0, 0, 24, 0));
        message = label;
        getChildren().add(label);

        messageThread = new Thread(() -> {
            try {
                Thread.sleep(3000);
                Platform.runLater(() -> getChildren().remove(label));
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
