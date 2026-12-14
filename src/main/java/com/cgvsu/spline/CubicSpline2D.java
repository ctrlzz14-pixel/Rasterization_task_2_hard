package com.cgvsu.spline;

import javafx.geometry.Point2D;

public class CubicSpline2D {
    private final double[] params;
    private final double[] ds;
    private final CubicSpline sx;
    private final CubicSpline sy;

    public CubicSpline2D(double[] x, double[] y) {
        this.ds = new double[x.length - 1];
        this.params = calculateParams(x, y);
        this.sx = new CubicSpline(this.params, x);
        this.sy = new CubicSpline(this.params, y);
    }

    public Point2D point(double param) {
        double x = this.sx.point(param);
        double y = this.sy.point(param);
        return new Point2D(x, y);
    }

    private double[] calculateParams(double[] x, double[] y) {
        double[] s = new double[x.length];
        s[0] = 0.0;
        for (int i = 0; i < x.length - 1; i++) {
            double dx = x[i + 1] - x[i];
            double dy = y[i + 1] - y[i];
            this.ds[i] = Math.sqrt(dx * dx + dy * dy);
            s[i + 1] = s[i] + this.ds[i];
        }
        return s;
    }

    public double getMaxParam() {
        return params[params.length - 1];
    }

}
