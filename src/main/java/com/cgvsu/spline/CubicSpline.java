package com.cgvsu.spline;

public class CubicSpline {
    private final double[] x;
    private final double[] y;
    private final double[] a;
    private final double[] b;
    private final double[] c;
    private final double[] d;
    private final int nx;

    public CubicSpline(double[] x, double[] y) {
        this.x = x.clone();
        this.y = y.clone();
        this.nx = x.length;
        this.a = this.y.clone();
        this.b = new double[nx - 1];
        this.d = new double[nx - 1];
        double[] h = new double[nx - 1];
        for (int i = 0; i < nx - 1; i++) {
            h[i] = this.x[i + 1] - this.x[i];
        }
        double[][] matrix = calculateA(h);
        double[] right = calculateB(h);
        this.c = TridiagonalSolver.solve(
                matrix[0], matrix[1], matrix[2], right);
        for (int i = 0; i < nx - 1; i++) {
            this.d[i] = (c[i + 1] - c[i]) / (3.0 * h[i]);

            this.b[i] = (a[i + 1] - a[i]) / h[i]
                    - h[i] * (c[i + 1] + 2.0 * c[i]) / 3.0;
        }
    }

    public double point(double param) {
        if (param < x[0] || param > x[nx - 1]) {
            throw new IllegalArgumentException("Параметр вышел за границу");
        }
        int i = searchIndex(param);
        double dx = param - x[i];
        return a[i] + b[i] * dx
                + c[i] * dx * dx
                + d[i] * dx * dx * dx;
    }

    private int searchIndex(double param) {
        int lo = 0;
        int hi = nx;
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (param < x[mid]) {
                hi = mid;
            } else {
                lo = mid + 1;
            }
        }
        return Math.min(lo - 1, nx - 2);
    }

    private double[][] calculateA(double[] h) {
        double[] main = new double[nx];
        double[] upper = new double[nx];
        double[] lower = new double[nx];
        main[0] = 1.0;
        main[nx - 1] = 1.0;
        for (int i = 1; i < nx - 1; i++) {
            main[i] = 2.0 * (h[i - 1] + h[i]);
            upper[i] = h[i];
            lower[i] = h[i - 1];
        }
        return new double[][] {main, upper, lower};
    }

    private double[] calculateB(double[] h) {
        double[] result = new double[nx];
        for (int i = 0; i < nx - 2; i++) {
            result[i + 1] = 3.0 * (
                    (a[i + 2] - a[i + 1]) / h[i + 1]
                            - (a[i + 1] - a[i]) / h[i]);
        }
        return result;
    }
}
