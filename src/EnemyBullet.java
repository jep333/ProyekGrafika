import java.awt.*;
import algorithms.BresenhamLine;

/**
 * Peluru yang ditembakkan oleh musuh
 * Menggunakan Bresenham untuk rendering
 */
public class EnemyBullet {

    private double x, y;
    private double vx, vy;
    private int size   = 7;
    private boolean active = true;

    private Color colorCore = new Color(255, 80, 80);
    private Color colorGlow = new Color(255, 50, 50, 120);

    public EnemyBullet(double x, double y, double vx, double vy) {
        this.x  = x;
        this.y  = y;
        this.vx = vx;
        this.vy = vy;
    }

    /**
     * Update posisi (Transformasi Translasi)
     */
    public void update() {
        x += vx;
        y += vy;
    }

    /**
     * Render peluru musuh
     */
    public void draw(Graphics g) {
        if (!active) return;

        // Glow
        g.setColor(colorGlow);
        g.fillOval((int) x - 3, (int) y - 3, size + 6, size + 6);

        // Core
        g.setColor(colorCore);
        g.fillOval((int) x, (int) y, size, size);

        // Highlight
        g.setColor(new Color(255, 180, 180));
        g.fillOval((int) x + 1, (int) y + 1, 3, 3);

        // Trail menggunakan Bresenham
        g.setColor(new Color(255, 100, 50, 80));
        BresenhamLine.drawLine(g, (int) x + size / 2, (int) y + size / 2,
                (int) (x - vx * 4), (int) (y - vy * 4));
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public double getX() { return x; }
    public double getY() { return y; }
}
