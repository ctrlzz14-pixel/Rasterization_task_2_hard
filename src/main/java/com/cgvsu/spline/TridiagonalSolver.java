package com.cgvsu.spline;

public class TridiagonalSolver {
    public static double[] solve(
            double[] a, double[] b,
            double[] c, double[] d) {
        int n = d.length;
        double[] v = new double[n];
        double[] u = new double[n];
        double[] y = new double[n];
        v[0] = -b[0] / a[0];
        u[0] = d[0] / a[0];
        for (int i = 1; i < n; i++) {
            double denominator = c[i] * v[i - 1] + a[i];
            v[i] = -b[i] / denominator;
            u[i] = (d[i] - c[i] * u[i - 1]) / denominator;
        }
        y[n - 1] = u[n - 1];
        for (int i = n - 2; i >= 0; i--) {
            y[i] = v[i] * y[i + 1] + u[i];
        }
        return y;
    }
}
