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
    private final int SELECTION_RADIUS = 10;
    private final double STEP = 0.01;
    private int selectedPointIndex = -1;
    private boolean dragging = false;

    @FXML
    private void initialize() {
        anchorPane.widthProperty().addListener((ov, oldValue, newValue) ->
                canvas.setWidth(newValue.doubleValue()));
        anchorPane.heightProperty().addListener((ov, oldValue, newValue) ->
                canvas.setHeight(Math.max(0, newValue.doubleValue() - 30)));
        canvas.widthProperty().addListener((ov, oldValue, newValue) ->
                redraw(canvas.getGraphicsContext2D()));
        canvas.heightProperty().addListener((ov, oldValue, newValue) ->
                redraw(canvas.getGraphicsContext2D()));
        canvas.setOnMouseClicked(event -> {
            switch (event.getButton()) {
                case PRIMARY -> {
                    if (!dragging && selectedPointIndex == -1) {
                        handlePrimaryClick(canvas.getGraphicsContext2D(), event);
                    }
                }
            }
        });
        canvas.setOnMousePressed(event -> {
            switch (event.getButton()) {
                case PRIMARY -> handleMousePressed(event);
            }
        });
        canvas.setOnMouseDragged(event -> {
            if (event.isPrimaryButtonDown()) {
                handleMouseDragged(canvas.getGraphicsContext2D(), event);
            }
        });
        canvas.setOnMouseReleased(event -> {
            switch (event.getButton()) {
                case PRIMARY -> handleMouseReleased();
            }
        });
    }

    private void handlePrimaryClick(GraphicsContext graphicsContext, MouseEvent event) {
        final Point2D clickPoint = new Point2D(event.getX(), event.getY());
        if (findPoint(clickPoint) != -1) {
            return;
        }
        points.add(clickPoint);
        redraw(graphicsContext);
    }

    private void handleMousePressed(MouseEvent event) {
        dragging = false;
        final Point2D clickPoint = new Point2D(event.getX(), event.getY());
        selectedPointIndex = findPoint(clickPoint);
    }

    private void handleMouseDragged(GraphicsContext graphicsContext, MouseEvent event) {
        if (selectedPointIndex == -1) {
            return;
        }
        dragging = true;
        final Point2D newPoint = new Point2D(event.getX(), event.getY());
        if (selectedPointIndex > 0
                && newPoint.equals(points.get(selectedPointIndex - 1))) {
            return;
        }
        if (selectedPointIndex < points.size() - 1
                && newPoint.equals(points.get(selectedPointIndex + 1))) {
            return;
        }
        points.set(selectedPointIndex, newPoint);
        redraw(graphicsContext);
    }

    private void handleMouseReleased() {
        selectedPointIndex = -1;
    }

    private int findPoint(Point2D clickPoint) {
        int index = -1;
        double minDistance = SELECTION_RADIUS;
        for (int i = 0; i < points.size(); i++) {
            double distance = points.get(i).distance(clickPoint);
            if (distance <= minDistance) {
                minDistance = distance;
                index = i;
            }
        }
        return index;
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
        double maxParam = spline.getMaxParam();
        Point2D firstPoint = spline.point(0);
        graphicsContext.beginPath();
        graphicsContext.moveTo(firstPoint.getX(), firstPoint.getY());
        for (double param = STEP; param < maxParam; param += STEP) {
            Point2D currentPoint = spline.point(param);

            graphicsContext.lineTo(
                    currentPoint.getX(),
                    currentPoint.getY());
        }
        Point2D lastPoint = spline.point(maxParam);
        graphicsContext.lineTo(lastPoint.getX(), lastPoint.getY());
        graphicsContext.stroke();
    }

}
