package clubpulse;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

/**
 * A football pitch drawn with lines. Every shape is bound to the width and height of the pane,
 * so the drawing follows the window when it is resized (property binding).
 */
public class PitchPane extends Pane {
    private static final double GAP = 16; // between the edge of the pane and the outer line

    /**
     * @param corner      how round the corners of the green background are
     * @param goalAreas   true to draw the boxes in front of the two goals
     * @param circleShare radius of the centre circle as a share of the height
     */
    public PitchPane(int corner, boolean goalAreas, double circleShare) {
        this(corner, goalAreas, circleShare, Theme.DEEP);
    }

    public PitchPane(int corner, boolean goalAreas, double circleShare, String background) {
        setStyle("-fx-background-color: " + background + "; -fx-background-radius: " + corner + ";");
        setMinSize(0, 0);
        setPrefSize(0, 0); // the parent decides the size, not the shapes

        Rectangle border = new Rectangle();
        border.setX(GAP);
        border.setY(GAP);
        border.widthProperty().bind(widthProperty().subtract(2 * GAP));
        border.heightProperty().bind(heightProperty().subtract(2 * GAP));

        Circle centre = new Circle();
        centre.centerXProperty().bind(widthProperty().divide(2));
        centre.centerYProperty().bind(heightProperty().divide(2));
        centre.radiusProperty().bind(heightProperty().multiply(circleShare));

        // the middle line is in two parts, so that the inside of the circle stays free
        Line top = middleLine();
        top.setStartY(GAP);
        top.endYProperty().bind(centre.centerYProperty().subtract(centre.radiusProperty()));
        Line bottom = middleLine();
        bottom.startYProperty().bind(centre.centerYProperty().add(centre.radiusProperty()));
        bottom.endYProperty().bind(heightProperty().subtract(GAP));

        add(border);
        add(centre);
        add(top);
        add(bottom);

        if (goalAreas) {
            Rectangle left = goalArea();
            left.setX(GAP);
            Rectangle right = goalArea();
            right.xProperty().bind(widthProperty().subtract(GAP).subtract(right.widthProperty()));
            add(left);
            add(right);
        }
    }

    private Line middleLine() {
        Line line = new Line();
        line.startXProperty().bind(widthProperty().divide(2));
        line.endXProperty().bind(widthProperty().divide(2));
        return line;
    }

    private Rectangle goalArea() {
        Rectangle area = new Rectangle();
        area.widthProperty().bind(widthProperty().multiply(0.11));
        area.heightProperty().bind(heightProperty().multiply(0.46));
        area.yProperty().bind(heightProperty().multiply(0.27));
        return area;
    }

    private void add(Shape shape) {
        shape.setFill(Color.TRANSPARENT);
        shape.setStroke(Color.web("#ffffff", 0.2));
        shape.setStrokeWidth(2);
        getChildren().add(shape);
    }
}
