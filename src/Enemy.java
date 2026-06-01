import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import algorithms.BresenhamLine;
import algorithms.BezierCurve;

/**
 * Kelas Enemy - Musuh dalam game
 * Mendukung sprite PNG dari folder assets/ (fallback ke gambar manual)
 */
public class Enemy {

    public enum EnemyType {
        FIGHTER,    // Musuh biasa, gerak lurus
        ZIGZAG,     // Gerak zig-zag
        DIVER,      // Menukik ke arah player
        BOSS        // Boss besar dengan banyak HP
    }

    private double x, y;
    private int width, height;
    private EnemyType type;
    private boolean active = true;
    private Random random  = new Random();

    // Sprite PNG (null = pakai gambar manual)
    private BufferedImage sprite;

    // Nama file sprite per tipe
    private static final String[] SPRITE_FILES = {
        "enemy_fighter.png",  // FIGHTER
        "enemy_zigzag.png",   // ZIGZAG
        "enemy_diver.png",    // DIVER
        "enemy_boss.png"      // BOSS
    };

    // HP
    private int hp, maxHp;

    // Gerakan
    private double vx, vy;
    private double angle = 0; // rotasi visual
    private double moveTimer = 0;

    // Bezier path untuk DIVER
    private int[] bezierCtrlX = new int[4];
    private int[] bezierCtrlY = new int[4];
    private double bezierT    = 0;
    private boolean useBezier = false;

    // Tembak
    private int shootTimer;
    private int shootInterval;
    private List<EnemyBullet> bullets = new ArrayList<>();

    // Warna berdasarkan tipe
    private Color bodyColor;
    private Color detailColor;
    private Color glowColor;

    // Animasi
    private double animTimer = 0;

    public Enemy(double x, double y, EnemyType type, int screenWidth, int screenHeight) {
        this.x    = x;
        this.y    = y;
        this.type = type;
        initByType(screenWidth, screenHeight);
        loadSprite();
    }

    private void loadSprite() {
        int idx = type.ordinal();
        sprite = SpriteLoader.load(SPRITE_FILES[idx]);
        // Jika sprite berhasil dimuat, sesuaikan ukuran dengan gambar
        if (sprite != null) {
            double ratio = (double) sprite.getWidth() / sprite.getHeight();
            // Boss lebih besar
            int targetH = (type == EnemyType.BOSS) ? 80 : 45;
            height = targetH;
            width  = (int) (height * ratio);
        }
    }

    private void initByType(int sw, int sh) {
        switch (type) {
            case FIGHTER:
                width  = 45; height = 25;
                hp = maxHp = 2;
                vx = -3; vy = 0;
                bodyColor   = new Color(220, 60, 60);
                detailColor = new Color(180, 30, 30);
                glowColor   = new Color(255, 100, 100, 80);
                shootInterval = 90;
                break;

            case ZIGZAG:
                width  = 40; height = 22;
                hp = maxHp = 3;
                vx = -2.5; vy = 2;
                bodyColor   = new Color(180, 60, 220);
                detailColor = new Color(130, 30, 180);
                glowColor   = new Color(200, 100, 255, 80);
                shootInterval = 70;
                break;

            case DIVER:
                width  = 38; height = 28;
                hp = maxHp = 4;
                vx = -1.5; vy = 0;
                bodyColor   = new Color(60, 200, 100);
                detailColor = new Color(30, 150, 70);
                glowColor   = new Color(100, 255, 150, 80);
                shootInterval = 60;
                // Setup Bezier path
                useBezier = true;
                bezierCtrlX[0] = (int) x;
                bezierCtrlY[0] = (int) y;
                bezierCtrlX[1] = (int) x - 100;
                bezierCtrlY[1] = (int) y + random.nextInt(200) - 100;
                bezierCtrlX[2] = (int) x - 200;
                bezierCtrlY[2] = (int) y + random.nextInt(200) - 100;
                bezierCtrlX[3] = -50;
                bezierCtrlY[3] = (int) y;
                break;

            case BOSS:
                width  = 100; height = 70;
                hp = maxHp = 30;
                vx = -1; vy = 0;
                bodyColor   = new Color(200, 100, 30);
                detailColor = new Color(150, 60, 10);
                glowColor   = new Color(255, 150, 50, 100);
                shootInterval = 40;
                break;
        }
        shootTimer = random.nextInt(shootInterval);
    }

    /**
     * Update posisi dan logika musuh
     */
    public void update(double playerX, double playerY, int screenWidth, int screenHeight) {
        animTimer += 0.1;
        moveTimer += 0.05;

        switch (type) {
            case FIGHTER:
                // Translasi lurus ke kiri
                x += vx;
                // Sedikit gerak naik-turun sinusoidal
                y += Math.sin(moveTimer) * 0.5;
                break;

            case ZIGZAG:
                // Translasi zig-zag
                x += vx;
                y += vy;
                if (y < 20 || y > screenHeight - height - 20) vy = -vy;
                break;

            case DIVER:
                if (useBezier && bezierT < 1.0) {
                    // Gerak mengikuti Cubic Bezier
                    bezierT += 0.008;
                    int[] pt = BezierCurve.getCubicPoint(bezierT,
                            bezierCtrlX[0], bezierCtrlY[0],
                            bezierCtrlX[1], bezierCtrlY[1],
                            bezierCtrlX[2], bezierCtrlY[2],
                            bezierCtrlX[3], bezierCtrlY[3]);
                    x = pt[0];
                    y = pt[1];
                } else {
                    x += vx;
                }
                break;

            case BOSS:
                // Boss bergerak ke kiri lalu bolak-balik vertikal
                if (x > screenWidth - width - 50) {
                    x += vx;
                } else {
                    // Sudah di posisi, gerak naik-turun
                    y += Math.sin(moveTimer * 0.8) * 1.5;
                }
                break;
        }

        // Rotasi visual
        angle = Math.sin(animTimer) * 0.1;

        // Tembak
        shootTimer++;
        if (shootTimer >= shootInterval) {
            shoot(playerX, playerY);
            shootTimer = 0;
        }

        // Update peluru musuh
        for (EnemyBullet b : bullets) {
            b.update();
            if (b.getX() < -20 || b.getX() > screenWidth + 20
                    || b.getY() < -20 || b.getY() > screenHeight + 20) {
                b.setActive(false);
            }
        }
        bullets.removeIf(b -> !b.isActive());

        // Nonaktif jika keluar layar
        if (x + width < -50) active = false;
    }

    /**
     * Logika tembak musuh ke arah player
     */
    private void shoot(double playerX, double playerY) {
        double cx = x;
        double cy = y + height / 2.0;
        double dx = playerX - cx;
        double dy = playerY - cy;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist == 0) return;

        double speed = (type == EnemyType.BOSS) ? 4.5 : 3.5;
        double bvx = (dx / dist) * speed;
        double bvy = (dy / dist) * speed;

        bullets.add(new EnemyBullet(cx, cy, bvx, bvy));

        // Boss tembak 3 arah
        if (type == EnemyType.BOSS) {
            bullets.add(new EnemyBullet(cx, cy, bvx - 0.5, bvy - 1.0));
            bullets.add(new EnemyBullet(cx, cy, bvx - 0.5, bvy + 1.0));
        }
    }

    /**
     * Render musuh - pakai sprite PNG jika tersedia, fallback ke gambar manual
     */
    public void draw(Graphics g) {
        if (!active) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        AffineTransform old = g2d.getTransform();

        // Terapkan rotasi (Transformasi Rotasi)
        g2d.translate(x + width / 2.0, y + height / 2.0);

        if (sprite != null) {
            // Sprite: flip horizontal (musuh menghadap kiri) + rotasi bob
            g2d.rotate(Math.sin(animTimer) * 0.08);
            g2d.scale(-1, 1); // flip supaya hadap kiri
            g2d.drawImage(sprite, -width / 2, -height / 2, width, height, null);
        } else {
            g2d.rotate(angle + Math.PI);
            g2d.translate(-width / 2.0, -height / 2.0);
            switch (type) {
                case FIGHTER: drawFighter(g2d); break;
                case ZIGZAG:  drawZigzag(g2d);  break;
                case DIVER:   drawDiver(g2d);   break;
                case BOSS:    drawBoss(g2d);    break;
            }
        }

        g2d.setTransform(old);

        // HP bar (hanya jika HP > 1)
        if (maxHp > 1) drawHpBar(g);

        // Gambar peluru
        for (EnemyBullet b : bullets) b.draw(g);
    }

    private void drawFighter(Graphics2D g) {
        // Glow
        g.setColor(glowColor);
        g.fillOval(-5, -5, width + 10, height + 10);

        // Sayap
        int[] wx = {10, 35, 25, 5};
        int[] wyT = {height / 2, height / 2, -6, -3};
        int[] wyB = {height / 2, height / 2, height + 6, height + 3};
        g.setColor(detailColor);
        g.fillPolygon(wx, wyT, 4);
        g.fillPolygon(wx, wyB, 4);

        // Badan
        int[] bx = {0, width - 8, width, width - 8, 0};
        int[] by = {4, 0, height / 2, height, height - 4};
        g.setColor(bodyColor);
        g.fillPolygon(bx, by, 5);

        // Detail Bresenham
        g.setColor(detailColor.brighter());
        BresenhamLine.drawLine(g, 5, height / 2, width - 12, height / 2);

        // Cockpit
        g.setColor(new Color(255, 200, 200));
        g.fillOval(width - 22, height / 2 - 7, 15, 14);
    }

    private void drawZigzag(Graphics2D g) {
        g.setColor(glowColor);
        g.fillOval(-5, -5, width + 10, height + 10);

        // Badan hexagonal
        int[] bx = {0, 10, width - 5, width, width - 5, 10};
        int[] by = {height / 2, 0, 0, height / 2, height, height};
        g.setColor(bodyColor);
        g.fillPolygon(bx, by, 6);
        g.setColor(detailColor);
        g.drawPolygon(bx, by, 6);

        // Detail
        g.setColor(new Color(220, 150, 255));
        BresenhamLine.drawLine(g, 10, height / 2, width - 10, height / 2);
        g.fillOval(width - 18, height / 2 - 6, 12, 12);
    }

    private void drawDiver(Graphics2D g) {
        g.setColor(glowColor);
        g.fillOval(-5, -5, width + 10, height + 10);

        // Badan segitiga
        int[] bx = {0, width, width / 2};
        int[] by = {height / 2, 0, height};
        g.setColor(bodyColor);
        g.fillPolygon(bx, by, 3);
        g.setColor(detailColor);
        g.drawPolygon(bx, by, 3);

        g.setColor(new Color(150, 255, 180));
        g.fillOval(width / 2 - 6, height / 2 - 6, 12, 12);
    }

    private void drawBoss(Graphics2D g) {
        // Glow besar
        g.setColor(new Color(255, 150, 50, 60));
        g.fillOval(-15, -15, width + 30, height + 30);

        // Sayap besar
        int[] wx = {15, 60, 50, 10};
        int[] wyT = {height / 2, height / 2, -20, -10};
        int[] wyB = {height / 2, height / 2, height + 20, height + 10};
        g.setColor(detailColor);
        g.fillPolygon(wx, wyT, 4);
        g.fillPolygon(wx, wyB, 4);

        // Badan utama
        int[] bx = {0, width - 15, width, width - 15, 0};
        int[] by = {10, 0, height / 2, height, height - 10};
        g.setColor(bodyColor);
        g.fillPolygon(bx, by, 5);

        // Detail Bresenham
        g.setColor(new Color(255, 200, 100));
        BresenhamLine.drawThickLine(g, 10, height / 2, width - 20, height / 2, 3);
        BresenhamLine.drawLine(g, 20, height / 2 - 10, width - 25, height / 2 - 10);
        BresenhamLine.drawLine(g, 20, height / 2 + 10, width - 25, height / 2 + 10);

        // Cockpit besar
        g.setColor(new Color(255, 150, 50));
        g.fillOval(width - 35, height / 2 - 15, 28, 30);
        g.setColor(new Color(255, 220, 150));
        g.fillOval(width - 30, height / 2 - 10, 16, 18);

        // Cannon
        g.setColor(new Color(80, 80, 100));
        g.fillRect(width - 5, height / 2 - 4, 18, 8);

        // Animasi pulse
        double pulse = Math.sin(animTimer * 2) * 0.5 + 0.5;
        g.setColor(new Color(255, 100, 0, (int)(100 * pulse)));
        g.fillOval(width / 2 - 10, height / 2 - 10, 20, 20);
    }

    private void drawHpBar(Graphics g) {
        int barW = width;
        int barH = 5;
        int bx   = (int) x;
        int by   = (int) y - 10;

        g.setColor(new Color(60, 0, 0));
        g.fillRect(bx, by, barW, barH);

        double ratio = (double) hp / maxHp;
        Color barColor = ratio > 0.5 ? new Color(50, 200, 50)
                       : ratio > 0.25 ? new Color(220, 180, 0)
                       : new Color(220, 50, 50);
        g.setColor(barColor);
        g.fillRect(bx, by, (int)(barW * ratio), barH);

        g.setColor(Color.DARK_GRAY);
        g.drawRect(bx, by, barW, barH);
    }

    /**
     * Terima damage
     */
    public void takeDamage(int dmg) {
        hp -= dmg;
        if (hp <= 0) active = false;
    }

    public int getScoreValue() {
        switch (type) {
            case FIGHTER: return 100;
            case ZIGZAG:  return 150;
            case DIVER:   return 200;
            case BOSS:    return 1000;
            default:      return 100;
        }
    }

    // Getters
    public Rectangle getBounds() { return new Rectangle((int) x + 5, (int) y + 5, width - 10, height - 10); }
    public List<EnemyBullet> getBullets() { return bullets; }
    public boolean isActive() { return active; }
    public EnemyType getType() { return type; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isBoss() { return type == EnemyType.BOSS; }
}
