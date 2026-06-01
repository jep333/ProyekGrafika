import java.awt.*;
import algorithms.BezierCurve;

/**
 * Item Power-Up yang bisa diambil player
 * Menggunakan transformasi rotasi untuk animasi berputar
 */
public class PowerUp {

    public enum Type {
        SPREAD_SHOT,  // Tembakan menyebar
        LASER,        // Laser beam
        SHIELD,       // Pelindung
        EXTRA_LIFE    // Nyawa tambahan
    }

    private double x, y;
    private int size   = 24;
    private boolean active = true;
    private Type type;

    // Animasi rotasi
    private double angle    = 0;
    private double rotSpeed = 0.05;

    // Animasi mengambang (bob)
    private double bobOffset = 0;
    private double bobSpeed  = 0.08;
    private double bobAmp    = 5;

    // Warna berdasarkan tipe
    private Color color;

    public PowerUp(double x, double y, Type type) {
        this.x    = x;
        this.y    = y;
        this.type = type;
        this.color = getColorForType(type);
    }

    private Color getColorForType(Type t) {
        switch (t) {
            case SPREAD_SHOT: return new Color(255, 200, 0);
            case LASER:       return new Color(0, 255, 255);
            case SHIELD:      return new Color(0, 200, 255);
            case EXTRA_LIFE:  return new Color(255, 100, 150);
            default:          return Color.WHITE;
        }
    }

    /**
     * Update animasi power-up (Rotasi + Translasi bob)
     */
    public void update() {
        x -= 2; // bergerak ke kiri
        angle     += rotSpeed;  // rotasi
        bobOffset += bobSpeed;  // bob naik-turun
    }

    /**
     * Render power-up dengan efek rotasi
     */
    public void draw(Graphics g) {
        if (!active) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double drawY = y + Math.sin(bobOffset) * bobAmp;

        // Simpan transformasi
        java.awt.geom.AffineTransform old = g2d.getTransform();

        // Terapkan rotasi (Transformasi Rotasi)
        g2d.translate(x + size / 2, drawY + size / 2);
        g2d.rotate(angle);
        g2d.translate(-(size / 2), -(size / 2));

        // Glow
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 80));
        g2d.fillOval(-6, -6, size + 12, size + 12);

        // Body
        g2d.setColor(color);
        g2d.fillRect(0, 0, size, size);

        // Border
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(0, 0, size, size);

        // Ikon tipe
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        String icon = getIcon();
        FontMetrics fm = g2d.getFontMetrics();
        int tx = (size - fm.stringWidth(icon)) / 2;
        int ty = (size + fm.getAscent()) / 2 - 2;
        g2d.drawString(icon, tx, ty);

        // Restore transformasi
        g2d.setTransform(old);
    }

    private String getIcon() {
        switch (type) {
            case SPREAD_SHOT: return "S";
            case LASER:       return "L";
            case SHIELD:      return "SH";
            case EXTRA_LIFE:  return "+";
            default:          return "?";
        }
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Type getType() { return type; }
    public double getX() { return x; }
    public double getY() { return y; }
}
