import java.awt.*;
import algorithms.BresenhamLine;

/**
 * Peluru yang ditembakkan oleh player
 * Menggunakan Bresenham untuk rendering dan transformasi translasi untuk gerak
 */
public class Bullet {

    private double x, y;
    private int width  = 12;
    private int height = 5;
    private int speed  = 14;
    private boolean active = true;

    // Atribut visual
    private Color colorCore  = new Color(255, 255, 100);
    private Color colorGlow  = new Color(255, 200, 50, 150);
    private Color colorTrail = new Color(255, 100, 50, 100);

    // Power-up: tipe peluru
    public enum BulletType { NORMAL, SPREAD, LASER }
    private BulletType type;
    private double angle; // untuk spread shot

    public Bullet(double x, double y) {
        this.x    = x;
        this.y    = y;
        this.type = BulletType.NORMAL;
        this.angle = 0;
    }

    public Bullet(double x, double y, BulletType type, double angle) {
        this.x     = x;
        this.y     = y;
        this.type  = type;
        this.angle = angle;
    }

    /**
     * Update posisi peluru (Transformasi Translasi)
     */
    public void update() {
        if (type == BulletType.SPREAD) {
            x += speed * Math.cos(angle);
            y += speed * Math.sin(angle);
        } else {
            x += speed; // translasi ke kanan
        }
    }

    /**
     * Render peluru menggunakan Bresenham Line
     */
    public void draw(Graphics g) {
        if (!active) return;

        if (type == BulletType.LASER) {
            // Laser: garis panjang tebal
            g.setColor(new Color(0, 255, 255, 200));
            BresenhamLine.drawThickLine(g, (int) x, (int) y, (int) x + 40, (int) y, 4);
            g.setColor(new Color(255, 255, 255));
            BresenhamLine.drawLine(g, (int) x, (int) y, (int) x + 40, (int) y);
        } else {
            // Trail efek
            g.setColor(colorTrail);
            BresenhamLine.drawThickLine(g, (int) x - 10, (int) y, (int) x, (int) y, 3);

            // Glow
            g.setColor(colorGlow);
            g.fillOval((int) x - 2, (int) y - 4, width + 4, height + 4);

            // Core peluru
            g.setColor(colorCore);
            g.fillOval((int) x, (int) y - 2, width, height);

            // Highlight putih
            g.setColor(Color.WHITE);
            g.fillOval((int) x + 2, (int) y - 1, 4, 2);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y - height / 2, width, height);
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public double getX() { return x; }
    public double getY() { return y; }
}
