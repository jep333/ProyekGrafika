package algorithms;

import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi Algoritma Garis Bresenham
 * Digunakan untuk menggambar garis pada rendering objek game (laser, trail, dll)
 */
public class BresenhamLine {

    /**
     * Menggambar garis menggunakan algoritma Bresenham
     */
    public static void drawLine(Graphics g, int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = (x1 < x2) ? 1 : -1;
        int sy = (y1 < y2) ? 1 : -1;
        int err = dx - dy;

        while (true) {
            g.fillRect(x1, y1, 1, 1);
            if (x1 == x2 && y1 == y2) break;
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x1 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y1 += sy;
            }
        }
    }

    /**
     * Menggambar garis tebal menggunakan Bresenham (atribut ketebalan)
     */
    public static void drawThickLine(Graphics g, int x1, int y1, int x2, int y2, int thickness) {
        for (int i = -thickness / 2; i <= thickness / 2; i++) {
            drawLine(g, x1, y1 + i, x2, y2 + i);
            drawLine(g, x1 + i, y1, x2 + i, y2);
        }
    }

    /**
     * Mendapatkan titik-titik garis Bresenham sebagai list
     */
    public static List<int[]> getLinePoints(int x1, int y1, int x2, int y2) {
        List<int[]> points = new ArrayList<>();
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = (x1 < x2) ? 1 : -1;
        int sy = (y1 < y2) ? 1 : -1;
        int err = dx - dy;

        while (true) {
            points.add(new int[]{x1, y1});
            if (x1 == x2 && y1 == y2) break;
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x1 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y1 += sy;
            }
        }
        return points;
    }

    /**
     * Menggambar garis putus-putus (dashed line style)
     */
    public static void drawDashedLine(Graphics g, int x1, int y1, int x2, int y2, int dashLen) {
        List<int[]> points = getLinePoints(x1, y1, x2, y2);
        for (int i = 0; i < points.size(); i++) {
            if ((i / dashLen) % 2 == 0) {
                g.fillRect(points.get(i)[0], points.get(i)[1], 2, 2);
            }
        }
    }
}
