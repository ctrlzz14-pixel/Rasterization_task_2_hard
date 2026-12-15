
package com.cgvsu.rasterizationfxapp;

import com.cgvsu.spline.CubicSpline2D;

import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

import java.util.ArrayList;

public class RasterizationController {

    @FXML
    AnchorPane anchorPane;
    @FXML
    private Canvas canvas;

    ArrayList<Point2D> points = new ArrayList<Point2D>();

    private final int POINT_RADIUS = 3;
    private final double STEP = 1.0;

    @FXML
    private void initialize() {
        anchorPane.prefWidthProperty().addListener((ov, oldValue, newValue) -> canvas.setWidth(newValue.doubleValue()));
        anchorPane.prefHeightProperty().addListener((ov, oldValue, newValue) -> canvas.setHeight(newValue.doubleValue()));

        canvas.setOnMouseClicked(event -> {
            switch (event.getButton()) {
                case PRIMARY -> handlePrimaryClick(canvas.getGraphicsContext2D(), event);
            }
        });
    }

    private void handlePrimaryClick(GraphicsContext graphicsContext, MouseEvent event) {
        final Point2D clickPoint = new Point2D(event.getX(), event.getY());

        if (points.size() > 0) {
            final Point2D lastPoint = points.get(points.size() - 1);

            if (lastPoint.equals(clickPoint)) {
                return;
            }
        }

        points.add(clickPoint);

        redraw(graphicsContext);
    }

    private void redraw(GraphicsContext graphicsContext) {
        graphicsContext.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (points.size() > 1) {
            drawSpline(graphicsContext);
        }

        for (Point2D point : points) {
            graphicsContext.fillOval(
                    point.getX() - POINT_RADIUS,
                    point.getY() - POINT_RADIUS,
                    2 * POINT_RADIUS,
                    2 * POINT_RADIUS);
        }
    }

    private void drawSpline(GraphicsContext graphicsContext) {
        double[] x = new double[points.size()];
        double[] y = new double[points.size()];

        for (int i = 0; i < points.size(); i++) {
            x[i] = points.get(i).getX();
            y[i] = points.get(i).getY();
        }

        CubicSpline2D spline = new CubicSpline2D(x, y);

        Point2D lastPoint = spline.point(0);
        double maxParam = spline.getMaxParam();

        for (double param = STEP; param < maxParam; param += STEP) {
            Point2D currentPoint = spline.point(param);

            graphicsContext.strokeLine(
                    lastPoint.getX(), lastPoint.getY(),
                    currentPoint.getX(), currentPoint.getY());

            lastPoint = currentPoint;
        }

        Point2D lastSplinePoint = spline.point(maxParam);

        graphicsContext.strokeLine(
                lastPoint.getX(), lastPoint.getY(),
                lastSplinePoint.getX(), lastSplinePoint.getY());
    }
}
