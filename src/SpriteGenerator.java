import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * SpriteGenerator - Generate sprite PNG otomatis ke folder assets/
 * Dijalankan sekali saat game start jika file PNG belum ada.
 * Kamu bisa ganti file PNG hasil generate dengan gambar sendiri kapan saja.
 */
public class SpriteGenerator {

    private static final int W_SHIP  = 128;
    private static final int H_SHIP  = 64;
    private static final int W_BOSS  = 192;
    private static final int H_BOSS  = 96;
    private static final String DIR  = "assets/";

    /** Generate semua sprite yang belum ada */
    public static void generateIfMissing() {
        new File(DIR).mkdirs();
        generateIfMissing("player.png",        () -> generatePlayer());
        generateIfMissing("enemy_fighter.png",  () -> generateFighter());
        generateIfMissing("enemy_zigzag.png",   () -> generateZigzag());
        generateIfMissing("enemy_diver.png",    () -> generateDiver());
        generateIfMissing("enemy_boss.png",     () -> generateBoss());
    }

    private static void generateIfMissing(String filename, java.util.function.Supplier<BufferedImage> gen) {
        File f = new File(DIR + filename);
        if (!f.exists()) {
            try {
                BufferedImage img = gen.get();
                ImageIO.write(img, "PNG", f);
                System.out.println("[SpriteGenerator] Generated: " + filename);
            } catch (IOException e) {
                System.out.println("[SpriteGenerator] Gagal generate: " + filename);
            }
        }
    }

    // ── PLAYER ──────────────────────────────────────────────────────────────
    private static BufferedImage generatePlayer() {
        BufferedImage img = newImg(W_SHIP, H_SHIP);
        Graphics2D g = setup(img);
        int cx = W_SHIP / 2, cy = H_SHIP / 2;

        // Thruster glow
        drawGlow(g, 8, cy, 22, 14, new Color(255, 140, 0, 120));

        // Sayap bawah
        int[] wxB = {20, 70, 55, 12};
        int[] wyB = {cy, cy + 4, cy + 22, cy + 18};
        fillPoly(g, wxB, wyB, new Color(30, 100, 200), new Color(20, 70, 160));

        // Sayap atas
        int[] wxT = {20, 70, 55, 12};
        int[] wyT = {cy, cy - 4, cy - 22, cy - 18};
        fillPoly(g, wxT, wyT, new Color(30, 100, 200), new Color(20, 70, 160));

        // Badan utama
        int[] bx = {10, W_SHIP - 20, W_SHIP - 5, W_SHIP - 20, 10};
        int[] by = {cy - 10, cy - 14, cy, cy + 14, cy + 10};
        fillPoly(g, bx, by, new Color(60, 160, 255), new Color(40, 120, 210));

        // Stripe detail
        g.setColor(new Color(120, 210, 255));
        g.setStroke(new BasicStroke(2));
        g.drawLine(18, cy - 5, W_SHIP - 28, cy - 5);
        g.drawLine(18, cy + 5, W_SHIP - 28, cy + 5);

        // Cockpit
        g.setColor(new Color(180, 230, 255));
        g.fillOval(W_SHIP - 38, cy - 11, 24, 22);
        g.setColor(new Color(220, 245, 255, 200));
        g.fillOval(W_SHIP - 35, cy - 8, 14, 12);

        // Cannon
        g.setColor(new Color(50, 55, 80));
        g.fillRoundRect(W_SHIP - 10, cy - 4, 18, 8, 4, 4);
        g.setColor(new Color(180, 190, 220));
        g.fillRect(W_SHIP - 4, cy - 2, 8, 4);

        // Engine glow
        g.setColor(new Color(255, 180, 50, 200));
        g.fillOval(4, cy - 7, 14, 14);
        g.setColor(new Color(255, 240, 180, 255));
        g.fillOval(7, cy - 4, 8, 8);

        g.dispose();
        return img;
    }

    // ── ENEMY FIGHTER ───────────────────────────────────────────────────────
    private static BufferedImage generateFighter() {
        BufferedImage img = newImg(W_SHIP, H_SHIP);
        Graphics2D g = setup(img);
        int cx = W_SHIP / 2, cy = H_SHIP / 2;

        drawGlow(g, W_SHIP - 10, cy, 20, 12, new Color(255, 60, 60, 100));

        // Sayap
        int[] wxB = {W_SHIP - 20, 50, 65, W_SHIP - 12};
        int[] wyB = {cy, cy + 4, cy + 20, cy + 16};
        fillPoly(g, wxB, wyB, new Color(160, 30, 30), new Color(120, 20, 20));

        int[] wxT = {W_SHIP - 20, 50, 65, W_SHIP - 12};
        int[] wyT = {cy, cy - 4, cy - 20, cy - 16};
        fillPoly(g, wxT, wyT, new Color(160, 30, 30), new Color(120, 20, 20));

        // Badan
        int[] bx = {W_SHIP - 10, 18, 5, 18, W_SHIP - 10};
        int[] by = {cy - 10, cy - 13, cy, cy + 13, cy + 10};
        fillPoly(g, bx, by, new Color(220, 60, 60), new Color(180, 40, 40));

        // Detail
        g.setColor(new Color(255, 130, 130));
        g.setStroke(new BasicStroke(2));
        g.drawLine(W_SHIP - 18, cy - 5, 26, cy - 5);
        g.drawLine(W_SHIP - 18, cy + 5, 26, cy + 5);

        // Cockpit
        g.setColor(new Color(255, 180, 180));
        g.fillOval(16, cy - 10, 22, 20);
        g.setColor(new Color(255, 220, 220, 200));
        g.fillOval(19, cy - 7, 12, 12);

        // Cannon kiri
        g.setColor(new Color(60, 40, 40));
        g.fillRoundRect(0, cy - 4, 16, 8, 4, 4);
        g.setColor(new Color(200, 150, 150));
        g.fillRect(0, cy - 2, 6, 4);

        // Engine
        g.setColor(new Color(255, 80, 80, 200));
        g.fillOval(W_SHIP - 16, cy - 7, 14, 14);
        g.setColor(new Color(255, 200, 200, 255));
        g.fillOval(W_SHIP - 13, cy - 4, 8, 8);

        g.dispose();
        return img;
    }

    // ── ENEMY ZIGZAG ────────────────────────────────────────────────────────
    private static BufferedImage generateZigzag() {
        BufferedImage img = newImg(W_SHIP, H_SHIP);
        Graphics2D g = setup(img);
        int cx = W_SHIP / 2, cy = H_SHIP / 2;

        drawGlow(g, W_SHIP - 10, cy, 22, 14, new Color(160, 60, 255, 100));

        // Badan hexagonal
        int[] bx = {W_SHIP - 8, W_SHIP - 25, 20, 8, 20, W_SHIP - 25};
        int[] by = {cy, cy - 14, cy - 14, cy, cy + 14, cy + 14};
        fillPoly(g, bx, by, new Color(170, 60, 220), new Color(130, 40, 180));

        // Sayap tipis
        int[] swxT = {W_SHIP - 30, 30, 40, W_SHIP - 22};
        int[] swyT = {cy - 14, cy - 14, cy - 26, cy - 22};
        fillPoly(g, swxT, swyT, new Color(130, 40, 180), new Color(100, 20, 150));

        int[] swxB = {W_SHIP - 30, 30, 40, W_SHIP - 22};
        int[] swyB = {cy + 14, cy + 14, cy + 26, cy + 22};
        fillPoly(g, swxB, swyB, new Color(130, 40, 180), new Color(100, 20, 150));

        // Detail
        g.setColor(new Color(220, 150, 255));
        g.setStroke(new BasicStroke(2));
        g.drawLine(W_SHIP - 26, cy, 20, cy);

        // Cockpit
        g.setColor(new Color(210, 160, 255));
        g.fillOval(14, cy - 10, 20, 20);
        g.setColor(new Color(240, 210, 255, 200));
        g.fillOval(17, cy - 7, 11, 11);

        // Cannon
        g.setColor(new Color(50, 30, 70));
        g.fillRoundRect(0, cy - 4, 16, 8, 4, 4);

        // Engine
        g.setColor(new Color(180, 80, 255, 200));
        g.fillOval(W_SHIP - 16, cy - 7, 14, 14);
        g.setColor(new Color(230, 200, 255, 255));
        g.fillOval(W_SHIP - 13, cy - 4, 8, 8);

        g.dispose();
        return img;
    }

    // ── ENEMY DIVER ─────────────────────────────────────────────────────────
    private static BufferedImage generateDiver() {
        BufferedImage img = newImg(H_SHIP, W_SHIP); // portrait untuk diver
        Graphics2D g = setup(img);
        int cx = H_SHIP / 2, cy = W_SHIP / 2;

        drawGlow(g, cx, 10, 18, 12, new Color(60, 255, 120, 100));

        // Badan segitiga
        int[] bx = {cx, cx - 22, cx + 22};
        int[] by = {W_SHIP - 8, 10, 10};
        fillPoly(g, bx, by, new Color(60, 200, 100), new Color(40, 160, 70));

        // Detail
        g.setColor(new Color(150, 255, 180));
        g.setStroke(new BasicStroke(2));
        g.drawLine(cx, W_SHIP - 16, cx, 18);

        // Cockpit
        g.setColor(new Color(160, 255, 200));
        g.fillOval(cx - 10, cy - 10, 20, 20);
        g.setColor(new Color(220, 255, 235, 200));
        g.fillOval(cx - 6, cy - 6, 12, 12);

        // Cannon bawah
        g.setColor(new Color(30, 60, 40));
        g.fillRoundRect(cx - 4, W_SHIP - 6, 8, 14, 4, 4);

        // Engine atas
        g.setColor(new Color(80, 255, 140, 200));
        g.fillOval(cx - 7, 4, 14, 14);
        g.setColor(new Color(200, 255, 220, 255));
        g.fillOval(cx - 4, 7, 8, 8);

        g.dispose();
        return img;
    }

    // ── ENEMY BOSS ──────────────────────────────────────────────────────────
    private static BufferedImage generateBoss() {
        BufferedImage img = newImg(W_BOSS, H_BOSS);
        Graphics2D g = setup(img);
        int cx = W_BOSS / 2, cy = H_BOSS / 2;

        // Outer glow
        drawGlow(g, W_BOSS - 15, cy, 40, 30, new Color(255, 120, 30, 120));

        // Sayap besar
        int[] wxB = {W_BOSS - 30, 50, 70, W_BOSS - 18};
        int[] wyB = {cy, cy + 8, cy + 38, cy + 30};
        fillPoly(g, wxB, wyB, new Color(140, 60, 20), new Color(100, 40, 10));

        int[] wxT = {W_BOSS - 30, 50, 70, W_BOSS - 18};
        int[] wyT = {cy, cy - 8, cy - 38, cy - 30};
        fillPoly(g, wxT, wyT, new Color(140, 60, 20), new Color(100, 40, 10));

        // Sayap kecil tengah
        int[] mwxB = {W_BOSS - 40, 80, 90, W_BOSS - 30};
        int[] mwyB = {cy + 4, cy + 4, cy + 18, cy + 14};
        fillPoly(g, mwxB, mwyB, new Color(180, 80, 30), new Color(140, 60, 20));

        int[] mwxT = {W_BOSS - 40, 80, 90, W_BOSS - 30};
        int[] mwyT = {cy - 4, cy - 4, cy - 18, cy - 14};
        fillPoly(g, mwxT, mwyT, new Color(180, 80, 30), new Color(140, 60, 20));

        // Badan utama
        int[] bx = {W_BOSS - 10, 22, 8, 22, W_BOSS - 10};
        int[] by = {cy - 16, cy - 20, cy, cy + 20, cy + 16};
        fillPoly(g, bx, by, new Color(210, 100, 30), new Color(170, 70, 15));

        // Detail stripe
        g.setColor(new Color(255, 180, 80));
        g.setStroke(new BasicStroke(3));
        g.drawLine(W_BOSS - 20, cy, 30, cy);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(W_BOSS - 25, cy - 8, 35, cy - 8);
        g.drawLine(W_BOSS - 25, cy + 8, 35, cy + 8);

        // Cockpit besar
        g.setColor(new Color(255, 160, 60));
        g.fillOval(20, cy - 16, 32, 32);
        g.setColor(new Color(255, 220, 150, 220));
        g.fillOval(24, cy - 12, 20, 20);

        // Cannon besar
        g.setColor(new Color(50, 45, 60));
        g.fillRoundRect(0, cy - 6, 22, 12, 5, 5);
        g.setColor(new Color(180, 170, 200));
        g.fillRect(0, cy - 3, 10, 6);

        // Cannon kecil atas bawah
        g.setColor(new Color(50, 45, 60));
        g.fillRoundRect(4, cy - 22, 14, 7, 3, 3);
        g.fillRoundRect(4, cy + 15, 14, 7, 3, 3);

        // Engine
        g.setColor(new Color(255, 120, 40, 200));
        g.fillOval(W_BOSS - 22, cy - 10, 20, 20);
        g.setColor(new Color(255, 220, 180, 255));
        g.fillOval(W_BOSS - 18, cy - 6, 12, 12);

        // Armor plates
        g.setColor(new Color(240, 120, 40));
        g.setStroke(new BasicStroke(2));
        g.drawOval(W_BOSS - 22, cy - 10, 20, 20);

        g.dispose();
        return img;
    }

    // ── HELPERS ─────────────────────────────────────────────────────────────

    private static BufferedImage newImg(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    }

    private static Graphics2D setup(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        // Transparan
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.setComposite(AlphaComposite.SrcOver);
        return g;
    }

    private static void fillPoly(Graphics2D g, int[] xs, int[] ys, Color fill, Color border) {
        g.setColor(fill);
        g.fillPolygon(xs, ys, xs.length);
        g.setColor(border);
        g.setStroke(new BasicStroke(1.5f));
        g.drawPolygon(xs, ys, xs.length);
    }

    private static void drawGlow(Graphics2D g, int cx, int cy, int rw, int rh, Color color) {
        g.setColor(color);
        g.fillOval(cx - rw, cy - rh, rw * 2, rh * 2);
    }
}
