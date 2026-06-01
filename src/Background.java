import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Background scrolling dengan bintang-bintang (parallax effect)
 * Menggunakan transformasi translasi untuk efek scrolling
 */
public class Background {

    private int width, height;
    private List<int[]> stars;   // [x, y, size, speed, brightness]
    private List<int[]> clouds;  // [x, y, w, h, speed]
    private Random random;

    // Warna gradasi langit
    private Color skyTop    = new Color(10, 10, 40);
    private Color skyBottom = new Color(30, 10, 60);

    public Background(int width, int height) {
        this.width  = width;
        this.height = height;
        this.random = new Random();
        initStars();
        initClouds();
    }

    private void initStars() {
        stars = new ArrayList<>();
        for (int i = 0; i < 120; i++) {
            int x          = random.nextInt(width);
            int y          = random.nextInt(height);
            int size       = random.nextInt(3) + 1;
            int speed      = random.nextInt(2) + 1;
            int brightness = random.nextInt(155) + 100;
            stars.add(new int[]{x, y, size, speed, brightness});
        }
    }

    private void initClouds() {
        clouds = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            int x     = random.nextInt(width);
            int y     = random.nextInt(height / 2);
            int w     = random.nextInt(80) + 40;
            int h     = random.nextInt(30) + 15;
            int speed = random.nextInt(2) + 1;
            clouds.add(new int[]{x, y, w, h, speed});
        }
    }

    /**
     * Update posisi bintang dan awan (Translasi - scrolling)
     */
    public void update() {
        // Translasi bintang ke kiri (efek pesawat bergerak ke kanan)
        for (int[] star : stars) {
            star[0] -= star[3]; // translasi X
            if (star[0] < 0) {
                star[0] = width;
                star[1] = random.nextInt(height);
            }
        }

        // Translasi awan ke kiri (lebih lambat - parallax)
        for (int[] cloud : clouds) {
            cloud[0] -= cloud[4];
            if (cloud[0] + cloud[2] < 0) {
                cloud[0] = width + cloud[2];
                cloud[1] = random.nextInt(height / 2);
            }
        }
    }

    /**
     * Render background
     */
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        // Gradasi langit
        GradientPaint gradient = new GradientPaint(
                0, 0, skyTop,
                0, height, skyBottom
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, width, height);

        // Gambar awan (transparan)
        for (int[] cloud : clouds) {
            g2d.setColor(new Color(80, 60, 120, 60));
            g2d.fillOval(cloud[0], cloud[1], cloud[2], cloud[3]);
            g2d.setColor(new Color(100, 80, 150, 40));
            g2d.fillOval(cloud[0] + 10, cloud[1] - 8, cloud[2] - 20, cloud[3] + 5);
        }

        // Gambar bintang
        for (int[] star : stars) {
            int brightness = star[4];
            g.setColor(new Color(brightness, brightness, brightness));
            if (star[2] == 1) {
                g.fillRect(star[0], star[1], 1, 1);
            } else if (star[2] == 2) {
                g.fillRect(star[0], star[1], 2, 2);
            } else {
                // Bintang besar dengan efek cahaya
                g.setColor(new Color(brightness, brightness, Math.min(255, brightness + 50)));
                g.fillOval(star[0] - 1, star[1] - 1, 4, 4);
                g.setColor(new Color(brightness, brightness, brightness, 80));
                g.fillOval(star[0] - 2, star[1] - 2, 6, 6);
            }
        }
    }
}
