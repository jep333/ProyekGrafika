import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import algorithms.BezierCurve;

/**
 * Efek ledakan animasi
 * Menggunakan Bezier Curve untuk partikel dan transformasi scaling untuk efek expand
 */
public class Explosion {

    private double x, y;
    private int frame    = 0;
    private int maxFrame = 30;
    private boolean active = true;
    private Random random  = new Random();

    // Partikel ledakan
    private List<double[]> particles; // [x, y, vx, vy, size, r, g, b, alpha]

    // Tipe ledakan
    public enum ExplosionType { SMALL, MEDIUM, LARGE }
    private ExplosionType type;

    public Explosion(double x, double y, ExplosionType type) {
        this.x    = x;
        this.y    = y;
        this.type = type;
        initParticles();
    }

    private void initParticles() {
        particles = new ArrayList<>();
        int count = (type == ExplosionType.LARGE) ? 20
                  : (type == ExplosionType.MEDIUM) ? 12 : 6;

        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = random.nextDouble() * 4 + 1;
            double vx    = Math.cos(angle) * speed;
            double vy    = Math.sin(angle) * speed;
            double size  = random.nextDouble() * 6 + 2;

            // Warna: merah-oranye-kuning
            int r = 200 + random.nextInt(55);
            int g = random.nextInt(150);
            int b = 0;

            particles.add(new double[]{x, y, vx, vy, size, r, g, b, 255});
        }
    }

    /**
     * Update animasi ledakan (Transformasi Scaling - expand lalu fade)
     */
    public void update() {
        frame++;
        if (frame >= maxFrame) {
            active = false;
            return;
        }

        for (double[] p : particles) {
            p[0] += p[2]; // translasi x
            p[1] += p[3]; // translasi y
            p[2] *= 0.92; // perlambatan
            p[3] *= 0.92;
            p[4] *= 0.95; // scaling mengecil
            p[8] = Math.max(0, p[8] - 255.0 / maxFrame); // fade out
        }
    }

    /**
     * Render ledakan
     */
    public void draw(Graphics g) {
        if (!active) return;

        double progress = (double) frame / maxFrame;

        // Lingkaran utama ledakan (scaling)
        int baseRadius = (type == ExplosionType.LARGE) ? 40
                       : (type == ExplosionType.MEDIUM) ? 25 : 15;
        int radius = (int) (baseRadius * Math.sin(progress * Math.PI));
        int alpha  = (int) (255 * (1 - progress));

        if (radius > 0 && alpha > 0) {
            // Outer glow
            g.setColor(new Color(255, 150, 0, Math.min(alpha / 2, 255)));
            g.fillOval((int) x - radius, (int) y - radius, radius * 2, radius * 2);

            // Inner core
            g.setColor(new Color(255, 255, 200, Math.min(alpha, 255)));
            g.fillOval((int) x - radius / 2, (int) y - radius / 2, radius, radius);
        }

        // Gambar partikel
        for (double[] p : particles) {
            int a = (int) p[8];
            if (a <= 0) continue;
            int r = (int) p[5];
            int gr = (int) p[6];
            int b = (int) p[7];
            int sz = (int) p[4];
            if (sz < 1) sz = 1;

            g.setColor(new Color(r, gr, b, Math.min(a, 255)));
            g.fillOval((int) p[0] - sz / 2, (int) p[1] - sz / 2, sz, sz);
        }

        // Efek ring menggunakan Bezier (kurva melingkar approx)
        if (frame < maxFrame / 2) {
            int ringR = (int) (baseRadius * 1.5 * progress * 2);
            g.setColor(new Color(255, 200, 50, Math.max(0, alpha - 50)));
            g.drawOval((int) x - ringR, (int) y - ringR, ringR * 2, ringR * 2);
        }
    }

    public boolean isActive() { return active; }
    public double getX() { return x; }
    public double getY() { return y; }
}
