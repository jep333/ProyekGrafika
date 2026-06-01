package algorithms;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Implementasi Algoritma Flood Fill (Scan-line Fill)
 * Digunakan untuk mengisi area pada objek game (warna badan pesawat, dll)
 */
public class FloodFill {

    /**
     * Flood Fill berbasis queue (4-connected)
     * Mengisi area pada BufferedImage dari titik seed
     */
    public static void floodFill(BufferedImage img, int x, int y,
                                  Color targetColor, Color fillColor) {
        int target = targetColor.getRGB();
        int fill = fillColor.getRGB();

        if (target == fill) return;
        if (img.getRGB(x, y) != target) return;

        Queue<int[]> queue = new LinkedList<>();
        queue.add(new int[]{x, y});

        while (!queue.isEmpty()) {
            int[] point = queue.poll();
            int px = point[0];
            int py = point[1];

            if (px < 0 || px >= img.getWidth() || py < 0 || py >= img.getHeight()) continue;
            if (img.getRGB(px, py) != target) continue;

            img.setRGB(px, py, fill);

            queue.add(new int[]{px + 1, py});
            queue.add(new int[]{px - 1, py});
            queue.add(new int[]{px, py + 1});
            queue.add(new int[]{px, py - 1});
        }
    }

    /**
     * Scan-line Fill untuk polygon
     * Mengisi polygon berdasarkan array titik vertices
     */
    public static void scanLineFill(java.awt.Graphics g, int[] xPoints, int[] yPoints,
                                     int nPoints, Color fillColor) {
        if (nPoints < 3) return;

        // Cari batas Y
        int yMin = yPoints[0], yMax = yPoints[0];
        for (int i = 1; i < nPoints; i++) {
            if (yPoints[i] < yMin) yMin = yPoints[i];
            if (yPoints[i] > yMax) yMax = yPoints[i];
        }

        g.setColor(fillColor);

        // Scan setiap baris horizontal
        for (int y = yMin; y <= yMax; y++) {
            java.util.List<Integer> intersections = new java.util.ArrayList<>();

            for (int i = 0; i < nPoints; i++) {
                int j = (i + 1) % nPoints;
                int y1 = yPoints[i], y2 = yPoints[j];
                int x1 = xPoints[i], x2 = xPoints[j];

                if ((y1 <= y && y < y2) || (y2 <= y && y < y1)) {
                    int xIntersect = x1 + (y - y1) * (x2 - x1) / (y2 - y1);
                    intersections.add(xIntersect);
                }
            }

            // Urutkan titik perpotongan
            java.util.Collections.sort(intersections);

            // Isi antara pasangan titik perpotongan
            for (int i = 0; i + 1 < intersections.size(); i += 2) {
                int xStart = intersections.get(i);
                int xEnd = intersections.get(i + 1);
                g.drawLine(xStart, y, xEnd, y);
            }
        }
    }

    /**
     * Mengisi ellipse menggunakan scan-line
     */
    public static void fillEllipse(java.awt.Graphics g, int cx, int cy,
                                    int rx, int ry, Color color) {
        g.setColor(color);
        for (int y = cy - ry; y <= cy + ry; y++) {
            double dy = y - cy;
            double dx = rx * Math.sqrt(1 - (dy * dy) / (ry * ry));
            int xStart = (int) (cx - dx);
            int xEnd = (int) (cx + dx);
            g.drawLine(xStart, y, xEnd, y);
        }
    }
}
