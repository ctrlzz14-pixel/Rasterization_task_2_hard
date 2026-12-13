package com.cgvsu.rasterization;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.paint.Color;

public class Rasterization {

    public static void drawRectangle(
            final PixelDrawer pd,
            final int x, final int y,
            final int width, final int height,
            final int color)
    {

        for (int row = y; row < y + height; ++row)
            for (int col = x; col < x + width; ++col)
                pd.putPixel(col, row, color);
    }
    public static void drawLineDDA(PixelDrawer pd, int x1, int y1,
                                int x2, int y2, int color) {



        if (Math.abs(x2- x1) > Math.abs(y2 - y1)) {
            if (x1 > x2) {
                int t = x1;
                x1 = x2;
                x2 = t;
                t = y1;
                y1 = y2;
                y2 = t;
            }

            int dx = x2 - x1;
            int dy = y2 - y1;

            double stepY = dy / (double) dx;
            double y = y1;
            for (int x = x1; x <= x2; x++) {
                pd.putPixel(x, (int)Math.round(y), color);
                y += stepY;
            }
        } else {
            if (y1 > y2) {
                int t = x1;
                x1 = x2;
                x2 = t;
                t = y1;
                y1 = y2;
                y2 = t;
            }

            int dx = x2 - x1;
            int dy = y2 - y1;

            double stepX = dx / (double) dy;
            double x = x1;
            for (int y = y1; y <= y2; y++) {
                pd.putPixel((int)Math.round(x), y, color);
                x += stepX;
            }

        }
    }

    public static void drawLineBresenham(PixelDrawer pd, int x1, int y1, int x2, int y2, int color){
        boolean isHorizontal = Math.abs(x2 - x1) > Math.abs(y2 - y1);

        int dx = isHorizontal ? x2 - x1 : y2 - y1;
        int dy = isHorizontal ? y2 - y1 : x2 - x1;

        int x = isHorizontal ? x1 : y1;
        int y = isHorizontal ? y1 : x1;
        int stepX = dx >= 0 ? 1: -1;
        int stepY = dy >= 0 ? 1 : -1;
        dx = Math.abs(dx);
        dy = Math.abs(dy);
        int d = dx - 2 * dy;


        for (int i = 0; i <= dx; i++){
            pd.putPixel((isHorizontal ? x : y), (isHorizontal ? y : x), color );
            x += stepX;
            if (d < 0){
                y += stepY;
                d += 2 * dx;
            }
            d -= 2 * dy;

        }
    }
    public static void drawTriangle(PixelDrawer pd,
                                    int x1, int y1, int c1,
                                    int x2, int y2, int c2,
                                    int x3, int y3, int c3) {
        int minX = Math.min(x1, Math.min(x2, x3));
        int maxX = Math.max(x1, Math.max(x2, x3));
        int minY = Math.min(y1, Math.min(y2, y3));
        int maxY = Math.max(y1, Math.max(y2, y3));

        for (int y = minY; y<= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                if (isInsideOfTriangle(x, y, x1, y1, x2, y2, x3, y3)) {
                    int c = baricentricColor(x, y, x1, y1, c1, x2, y2, c2, x3, y3, c3);
                    pd.putPixel(x, y, 0xFF000000);
                }
            }
        }
    }
    private static final double EPS = 1e-8;
    public static boolean isInsideOfTriangle(int x, int y,
                                             int x1, int y1,
                                             int x2, int y2,
                                             int x3, int y3) {
        double s = triangleSquare(x1, y1, x2, y2, x3, y3);
        double s1 = triangleSquare(x, y, x2, y2, x3, y3);
        double s2 = triangleSquare(x1, y1, x, y, x3, y3);
        double s3 = triangleSquare(x1, y1, x2, y2, x, y);
        return Math.abs(s - (s1 + s2 + s3)) < EPS;
    }

    public static double triangleSquare(int x1, int y1, int x2, int y2, int x3, int y3) {
        double a = distanceBetween(x1, y1, x2, y2);
        double b = distanceBetween(x1, y1, x3, y3);
        double c = distanceBetween(x3, y3, x2, y2);
        double p = (a + b + c) * 0.5;
        return Math.sqrt(p * (p - a) * (p - b) * (p - c));

    }

    public static double distanceBetween(int x1, int y1, int x2, int y2) {
        return Math.sqrt((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2));
    }
    private static int baricentricColor(int x, int y,
                                        int x1, int y1, int c1,
                                        int x2, int y2, int c2,
                                        int x3, int y3, int c3)  {
        double  Q = x3 - x1;
        double  P = x1 - x;
        double R = x1 - x2;
        double gamma = (R*(y - y1) - P * (y1 - y2))/(R*(y3 - y1) + Q*(y2 - y1));
        double beta = (gamma * Q + P) / R;
        double alfa = 1 - beta - gamma;

        int r  = computeComponent(2, c1, c2, c3, alfa, beta, gamma);
        int g  = computeComponent(1, c1, c2, c3, alfa, beta, gamma);
        int b  = computeComponent(0, c1, c2, c3, alfa, beta, gamma);

        int color = ((r << 16) + (g << 8) + b) | 0xFF000000;
        return color;
    }

    public static int extractColor(int c, int n) {
        return (c >> (n * 8)) & 0xFF;
    }

    public static int computeComponent(int n, int c1, int c2, int c3,
                                       double a, double b, double c) {
        int z1 = extractColor(c1, n);
        int z2 = extractColor(c2, n);
        int z3 = extractColor(c3, n);

        int result = (int) Math.round(a * z1 + b * z2 + c * z3);
        return Math.max(0, Math.min(255, result));

    }

}

