package algorithms;

import java.awt.Graphics;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi Kurva Bezier (Quadratic & Cubic)
 * Digunakan untuk jalur gerakan musuh dan efek visual
 */
public class BezierCurve {

    /**
     * Quadratic Bezier Curve - 3 titik kontrol
     * Digunakan untuk jalur peluru melengkung dan gerakan musuh
     */
    public static void drawQuadratic(Graphics g, int x0, int y0,
                                      int x1, int y1,
                                      int x2, int y2,
                                      int steps) {
        int prevX = x0, prevY = y0;
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            double mt = 1 - t;
            int x = (int) (mt * mt * x0 + 2 * mt * t * x1 + t * t * x2);
            int y = (int) (mt * mt * y0 + 2 * mt * t * y1 + t * t * y2);
            BresenhamLine.drawLine(g, prevX, prevY, x, y);
            prevX = x;
            prevY = y;
        }
    }

    /**
     * Cubic Bezier Curve - 4 titik kontrol
     * Digunakan untuk jalur gerakan musuh yang lebih kompleks
     */
    public static void drawCubic(Graphics g, int x0, int y0,
                                  int x1, int y1,
                                  int x2, int y2,
                                  int x3, int y3,
                                  int steps) {
        int prevX = x0, prevY = y0;
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            double mt = 1 - t;
            int x = (int) (mt * mt * mt * x0
                    + 3 * mt * mt * t * x1
                    + 3 * mt * t * t * x2
                    + t * t * t * x3);
            int y = (int) (mt * mt * mt * y0
                    + 3 * mt * mt * t * y1
                    + 3 * mt * t * t * y2
                    + t * t * t * y3);
            BresenhamLine.drawLine(g, prevX, prevY, x, y);
            prevX = x;
            prevY = y;
        }
    }

    /**
     * Mendapatkan titik pada Quadratic Bezier berdasarkan parameter t (0.0 - 1.0)
     * Digunakan untuk menghitung posisi objek yang bergerak mengikuti kurva
     */
    public static int[] getQuadraticPoint(double t,
                                           int x0, int y0,
                                           int x1, int y1,
                                           int x2, int y2) {
        double mt = 1 - t;
        int x = (int) (mt * mt * x0 + 2 * mt * t * x1 + t * t * x2);
        int y = (int) (mt * mt * y0 + 2 * mt * t * y1 + t * t * y2);
        return new int[]{x, y};
    }

    /**
     * Mendapatkan titik pada Cubic Bezier berdasarkan parameter t (0.0 - 1.0)
     */
    public static int[] getCubicPoint(double t,
                                       int x0, int y0,
                                       int x1, int y1,
                                       int x2, int y2,
                                       int x3, int y3) {
        double mt = 1 - t;
        int x = (int) (mt * mt * mt * x0
                + 3 * mt * mt * t * x1
                + 3 * mt * t * t * x2
                + t * t * t * x3);
        int y = (int) (mt * mt * mt * y0
                + 3 * mt * mt * t * y1
                + 3 * mt * t * t * y2
                + t * t * t * y3);
        return new int[]{x, y};
    }

    /**
     * Menggambar kurva Bezier tebal (dengan atribut ketebalan)
     */
    public static void drawThickQuadratic(Graphics g, int x0, int y0,
                                           int x1, int y1,
                                           int x2, int y2,
                                           int steps, int thickness) {
        int prevX = x0, prevY = y0;
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            int[] pt = getQuadraticPoint(t, x0, y0, x1, y1, x2, y2);
            BresenhamLine.drawThickLine(g, prevX, prevY, pt[0], pt[1], thickness);
            prevX = pt[0];
            prevY = pt[1];
        }
    }
}
