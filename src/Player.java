import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import algorithms.BresenhamLine;
import algorithms.BezierCurve;

/**
 * Kelas Player - Pesawat yang dikendalikan user
 * Mengimplementasikan transformasi 2D: Translasi, Rotasi, Scaling
 * Mendukung sprite PNG dari folder assets/ (fallback ke gambar manual)
 */
public class Player {

    private double x, y;
    private int width  = 60;
    private int height = 30;

    // Sprite PNG (null = pakai gambar manual)
    private BufferedImage sprite;
    private static final String SPRITE_FILE = "player.png";
    private int speed  = 5;

    // Status
    private int hp        = 3;
    private int maxHp     = 3;
    private int score     = 0;
    private boolean alive = true;

    // Power-up state
    private Bullet.BulletType bulletType = Bullet.BulletType.NORMAL;
    private int powerUpTimer = 0;
    private boolean hasShield = false;
    private int shieldTimer   = 0;

    // Animasi
    private double thrusterAnim = 0;
    private double tiltAngle    = 0; // rotasi saat naik/turun
    private double targetTilt   = 0;

    // Invincibility setelah kena
    private int invincibleTimer = 0;
    private boolean invincible  = false;

    // Peluru
    private List<Bullet> bullets = new ArrayList<>();
    private int shootCooldown    = 0;
    private int shootDelay       = 12;

    // Warna pesawat
    private Color bodyColor   = new Color(80, 180, 255);
    private Color wingColor   = new Color(50, 130, 200);
    private Color cockpitColor = new Color(200, 240, 255);
    private Color thrusterColor = new Color(255, 150, 50);

    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        loadSprite();
    }

    private void loadSprite() {
        sprite = SpriteLoader.load(SPRITE_FILE);
        // Jika sprite berhasil dimuat, sesuaikan ukuran hitbox dengan gambar
        if (sprite != null) {
            // Pertahankan aspect ratio, scale ke tinggi 50px
            double ratio = (double) sprite.getWidth() / sprite.getHeight();
            height = 50;
            width  = (int) (height * ratio);
        }
    }

    /**
     * Update state player - support keyboard dan mouse
     */
    public void update(boolean up, boolean down, boolean left, boolean right, boolean shooting,
                       int mouseX, int mouseY, boolean useMouse,
                       int screenWidth, int screenHeight) {

        if (useMouse) {
            // Mode mouse: player bergerak smooth menuju posisi cursor
            double targetX = mouseX - width / 2.0;
            double targetY = mouseY - height / 2.0;
            double dx = targetX - x;
            double dy = targetY - y;
            double dist = Math.sqrt(dx * dx + dy * dy);
            if (dist > 2) {
                double moveSpeed = Math.min(speed * 1.5, dist * 0.18);
                x += (dx / dist) * moveSpeed;
                y += (dy / dist) * moveSpeed;
            }
            // Clamp ke layar
            x = Math.max(10, Math.min(screenWidth / 2.0, x));
            y = Math.max(10, Math.min(screenHeight - height - 10, y));

            // Tilt berdasarkan arah gerak vertikal
            double prevY = y;
            if (dy < -5)       targetTilt = -0.25;
            else if (dy > 5)   targetTilt =  0.25;
            else               targetTilt =  0;
        } else {
            // Mode keyboard
            if (up    && y > 10)                         y -= speed;
            if (down  && y < screenHeight - height - 10) y += speed;
            if (left  && x > 10)                         x -= speed;
            if (right && x < screenWidth / 2.0)          x += speed;

            if (up)        targetTilt = -0.25;
            else if (down) targetTilt =  0.25;
            else           targetTilt =  0;
        }

        tiltAngle += (targetTilt - tiltAngle) * 0.15;
        thrusterAnim += 0.2;

        if (shootCooldown > 0) shootCooldown--;
        if (shooting && shootCooldown == 0) {
            shoot();
            SoundManager.playShoot();
            shootCooldown = shootDelay;
        }

        for (Bullet b : bullets) {
            b.update();
            if (b.getX() > screenWidth + 50) b.setActive(false);
        }
        bullets.removeIf(b -> !b.isActive());

        if (powerUpTimer > 0) {
            powerUpTimer--;
            if (powerUpTimer == 0) { bulletType = Bullet.BulletType.NORMAL; shootDelay = 12; }
        }
        if (shieldTimer > 0) {
            shieldTimer--;
            if (shieldTimer == 0) hasShield = false;
        }
        if (invincibleTimer > 0) {
            invincibleTimer--;
            if (invincibleTimer == 0) invincible = false;
        }
    }

    /**
     * Tembak peluru berdasarkan tipe senjata
     */
    private void shoot() {
        double bx = x + width;
        double by = y + height / 2.0;

        switch (bulletType) {
            case NORMAL:
                bullets.add(new Bullet(bx, by));
                break;
            case SPREAD:
                bullets.add(new Bullet(bx, by, Bullet.BulletType.SPREAD, 0));
                bullets.add(new Bullet(bx, by, Bullet.BulletType.SPREAD, -0.25));
                bullets.add(new Bullet(bx, by, Bullet.BulletType.SPREAD,  0.25));
                break;
            case LASER:
                bullets.add(new Bullet(bx, by, Bullet.BulletType.LASER, 0));
                break;
        }
    }

    /**
     * Render player dengan transformasi 2D
     * Jika sprite PNG tersedia, gunakan sprite. Jika tidak, gambar manual.
     */
    public void draw(Graphics g) {
        if (!alive) return;

        // Efek kedip saat invincible
        if (invincible && (invincibleTimer / 4) % 2 == 0) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        AffineTransform old = g2d.getTransform();

        // Terapkan rotasi (tilt) - Transformasi Rotasi
        g2d.translate(x + width / 2.0, y + height / 2.0);
        g2d.rotate(tiltAngle);
        g2d.translate(-width / 2.0, -height / 2.0);

        if (sprite != null) {
            drawSprite(g2d);
        } else {
            drawShip(g2d);
        }

        g2d.setTransform(old);

        // Gambar peluru
        for (Bullet b : bullets) b.draw(g);

        // Shield
        if (hasShield) drawShield(g);
    }

    /**
     * Render menggunakan sprite PNG dengan transformasi scaling
     */
    private void drawSprite(Graphics2D g2d) {
        // Thruster tetap digambar di belakang sprite
        double thrusterSize = 8 + Math.sin(thrusterAnim) * 4;
        int tx = -5, ty = height / 2;
        g2d.setColor(new Color(255, 100, 0, 200));
        BezierCurve.drawThickQuadratic(g2d,
                tx, ty - (int) thrusterSize,
                tx - (int) (thrusterSize * 2), ty,
                tx, ty + (int) thrusterSize,
                10, 3);
        g2d.setColor(new Color(255, 200, 50, 150));
        BezierCurve.drawThickQuadratic(g2d,
                tx, ty - (int) (thrusterSize * 0.6),
                tx - (int) thrusterSize, ty,
                tx, ty + (int) (thrusterSize * 0.6),
                10, 2);

        // Gambar sprite PNG (Transformasi Scaling otomatis ke width x height)
        g2d.drawImage(sprite, 0, 0, width, height, null);
    }

    /**
     * Menggambar badan pesawat menggunakan polygon + Bresenham + FloodFill
     */
    private void drawShip(Graphics2D g2d) {
        // === THRUSTER (api) ===
        double thrusterSize = 8 + Math.sin(thrusterAnim) * 4;
        // Kurva Bezier untuk api thruster
        int tx = -5, ty = height / 2;
        g2d.setColor(new Color(255, 100, 0, 200));
        BezierCurve.drawThickQuadratic(g2d,
                tx, ty - (int) thrusterSize,
                tx - (int) (thrusterSize * 2), ty,
                tx, ty + (int) thrusterSize,
                10, 3);
        g2d.setColor(new Color(255, 200, 50, 150));
        BezierCurve.drawThickQuadratic(g2d,
                tx, ty - (int) (thrusterSize * 0.6),
                tx - (int) thrusterSize, ty,
                tx, ty + (int) (thrusterSize * 0.6),
                10, 2);

        // === SAYAP BAWAH ===
        int[] wingXBot = {10, 30, 20, 5};
        int[] wingYBot = {height / 2, height / 2, height + 8, height + 5};
        g2d.setColor(wingColor);
        g2d.fillPolygon(wingXBot, wingYBot, 4);
        g2d.setColor(wingColor.darker());
        g2d.drawPolygon(wingXBot, wingYBot, 4);

        // === SAYAP ATAS ===
        int[] wingXTop = {10, 30, 20, 5};
        int[] wingYTop = {height / 2, height / 2, -8, -5};
        g2d.setColor(wingColor);
        g2d.fillPolygon(wingXTop, wingYTop, 4);
        g2d.setColor(wingColor.darker());
        g2d.drawPolygon(wingXTop, wingYTop, 4);

        // === BADAN UTAMA (polygon) ===
        int[] bodyX = {0, width - 10, width, width - 10, 0};
        int[] bodyY = {5, 0, height / 2, height, height - 5};
        g2d.setColor(bodyColor);
        g2d.fillPolygon(bodyX, bodyY, 5);

        // Garis detail badan menggunakan Bresenham
        g2d.setColor(bodyColor.brighter());
        BresenhamLine.drawLine(g2d, 5, height / 2, width - 15, height / 2);
        BresenhamLine.drawLine(g2d, 10, height / 2 - 5, width - 20, height / 2 - 5);
        BresenhamLine.drawLine(g2d, 10, height / 2 + 5, width - 20, height / 2 + 5);

        // Border badan
        g2d.setColor(bodyColor.darker());
        g2d.drawPolygon(bodyX, bodyY, 5);

        // === COCKPIT ===
        g2d.setColor(cockpitColor);
        g2d.fillOval(width - 25, height / 2 - 8, 18, 16);
        g2d.setColor(new Color(150, 220, 255));
        g2d.fillOval(width - 23, height / 2 - 6, 10, 8);

        // === CANNON ===
        g2d.setColor(new Color(60, 60, 80));
        g2d.fillRect(width - 5, height / 2 - 2, 12, 4);
        g2d.setColor(new Color(100, 100, 120));
        g2d.fillRect(width + 2, height / 2 - 1, 6, 2);
    }

    private void drawShield(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        int alpha = (int) (150 * ((double) shieldTimer / 300));
        g2d.setColor(new Color(0, 200, 255, Math.min(alpha, 150)));
        g2d.fillOval((int) x - 10, (int) y - 10, width + 20, height + 20);
        g2d.setColor(new Color(100, 220, 255, Math.min(alpha + 50, 200)));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval((int) x - 10, (int) y - 10, width + 20, height + 20);
    }

    /**
     * Player terkena damage
     */
    public void takeDamage() {
        if (invincible || hasShield) {
            if (hasShield) {
                hasShield   = false;
                shieldTimer = 0;
            }
            return;
        }
        hp--;
        if (hp <= 0) {
            alive = false;
        } else {
            invincible      = true;
            invincibleTimer = 120;
        }
    }

    /**
     * Aktifkan power-up
     */
    public void activatePowerUp(PowerUp.Type type) {
        switch (type) {
            case SPREAD_SHOT:
                bulletType   = Bullet.BulletType.SPREAD;
                powerUpTimer = 300;
                shootDelay   = 15;
                break;
            case LASER:
                bulletType   = Bullet.BulletType.LASER;
                powerUpTimer = 200;
                shootDelay   = 8;
                break;
            case SHIELD:
                hasShield   = true;
                shieldTimer = 300;
                break;
            case EXTRA_LIFE:
                if (hp < maxHp) hp++;
                break;
        }
    }

    public void addScore(int points) { score += points; }

    // Getters
    public Rectangle getBounds() { return new Rectangle((int) x + 5, (int) y + 5, width - 10, height - 10); }
    public List<Bullet> getBullets() { return bullets; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getHp() { return hp; }
    public int getScore() { return score; }
    public boolean isAlive() { return alive; }
    public boolean hasShield() { return hasShield; }
}
