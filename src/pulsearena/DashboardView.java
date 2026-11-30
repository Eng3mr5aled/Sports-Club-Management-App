package pulsearena;

import clubhub.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.Map;

/** [S5] Summary cards, PieChart (members per type) and BarChart (enrolled per activity). */
public class DashboardView extends BaseView {
    private final VBox root;
    private final HBox cards = new HBox(16);
    private final PieChart pie = new PieChart();
    private final CategoryAxis xAxis = new CategoryAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final BarChart<String, Number> bars = new BarChart<>(xAxis, yAxis);

    public DashboardView(ClubManager club, Runnable onChange) {
        super(club, onChange);
        pie.setTitle("Members per type");
        pie.setLegendVisible(true);
        bars.setTitle("Enrolled per activity");
        bars.setLegendVisible(false);
        bars.setAnimated(true);
        yAxis.setMinorTickVisible(false);
        yAxis.setTickLabelFormatter(new NumberAxis.DefaultFormatter(yAxis, null, null) {
            @Override public String toString(Number n) { return n.doubleValue() == n.intValue() ? String.valueOf(n.intValue()) : ""; }
        });
        VBox c1 = chartCard(pie), c2 = chartCard(bars);
        HBox charts = new HBox(16, c1, c2);
        HBox.setHgrow(c1, Priority.ALWAYS);
        HBox.setHgrow(c2, Priority.ALWAYS);
        root = page("Dashboard", "Welcome to " + Branding.APP_NAME + ". Here is your club at a glance.", cards, charts);
        refresh();
    }

    private VBox chartCard(Node chart) {
        VBox b = new VBox(chart);
        b.getStyleClass().add("card");
        b.setPrefHeight(340);
        return b;
    }

    private VBox statCard(String label, double number, java.util.function.DoubleFunction<String> fmt, String color) {
        Label v = new Label();
        v.getStyleClass().add("stat-value");
        v.setStyle("-fx-text-fill: " + color + ";");
        Fx.countUp(v, number, fmt);
        Label l = new Label(label);
        l.getStyleClass().add("stat-label");
        VBox b = new VBox(4, v, l);
        b.getStyleClass().addAll("card", "stat-card");
        b.setPadding(new Insets(18));
        b.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(b, Priority.ALWAYS);
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    @Override public void refresh() {
        cards.getChildren().setAll(
                statCard("Members", club.getMembers().size(), v -> String.valueOf((int) Math.round(v)), "#ff3b47"),
                statCard("Activities", club.getActivities().size(), v -> String.valueOf((int) Math.round(v)), "#ffd400"),
                statCard("Coaches", club.getCoaches().size(), v -> String.valueOf((int) Math.round(v)), "#ffffff"),
                statCard("Revenue", club.totalRevenue(), v -> Fmt.money(v), "#ffd400"));
        pie.getData().clear();
        for (Map.Entry<String, Integer> e : club.membersPerType().entrySet())
            pie.getData().add(new PieChart.Data(e.getKey() + " (" + e.getValue() + ")", e.getValue()));
        XYChart.Series<String, Number> s = new XYChart.Series<>();
        for (SportsActivity a : club.getActivitiesSorted())
            s.getData().add(new XYChart.Data<>(a.getName(), a.getEnrolledCount()));
        bars.getData().clear();
        bars.getData().add(s);
        // interactive pie: slices grow when hovered
        for (PieChart.Data d : pie.getData()) {
            d.nodeProperty().addListener((o, a, n) -> { if (n != null) hoverPop(n); });
            if (d.getNode() != null) hoverPop(d.getNode());
        }
    }

    private static void hoverPop(Node n) {
        n.setOnMouseEntered(e -> { n.setScaleX(1.07); n.setScaleY(1.07); n.setCursor(javafx.scene.Cursor.HAND); });
        n.setOnMouseExited(e -> { n.setScaleX(1); n.setScaleY(1); });
    }

    @Override public Node getView() { return root; }
}
