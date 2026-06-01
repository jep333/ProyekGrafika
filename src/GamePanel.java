import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * GamePanel - Inti game loop, rendering, dan input handling
 * Mengimplementasikan Runnable untuk game loop berbasis thread
 * Input: Keyboard (WASD/Arrow) + Mouse (gerak/klik/kanan)
 */
public class GamePanel extends JPanel implements Runnable, KeyListener, MouseListener, MouseMotionListener {

    // Dimensi layar
    public static final int WIDTH  = 900;
    public static final int HEIGHT = 600;

    // Game loop
    private Thread gameThread;
    private final int FPS        = 60;
    private final long TARGET_NS = 1_000_000_000L / FPS;
    private boolean running      = false;

    // State
    private GameState state = GameState.MENU;

    // Objek game
    private Player     player;
    private Background background;
    private List<Enemy>     enemies    = new ArrayList<>();
    private List<Explosion> explosions = new ArrayList<>();
    private List<PowerUp>   powerUps   = new ArrayList<>();

    // Wave / level
    private int wave          = 1;
    private int maxWave       = 5;
    private int enemySpawnTimer = 0;
    private int enemySpawnInterval = 80;
    private int enemiesSpawnedThisWave = 0;
    private int enemiesPerWave = 8;
    private boolean bossSpawned = false;
    private boolean waveCleared = false;
    private int waveClearTimer  = 0;

    // Input keyboard
    private boolean keyUp, keyDown, keyLeft, keyRight, keyShooting;

    // Input mouse
    private int  mouseX = 0, mouseY = 0;
    private boolean mouseShoot   = false; // klik kiri tahan = tembak
    private boolean useMouse     = false; // toggle mode kontrol mouse
    private boolean mouseOnScreen = false;

    // UI
    private Font fontBig, fontMed, fontSmall;
    private Random random = new Random();

    // Efek layar
    private int screenShake    = 0;
    private int shakeIntensity = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        initFonts();
    }

    private void initFonts() {
        fontBig   = new Font("Arial", Font.BOLD, 48);
        fontMed   = new Font("Arial", Font.BOLD, 24);
        fontSmall = new Font("Arial", Font.PLAIN, 16);
    }

    /** Mulai game thread */
    public void startGame() {
        running    = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    /** Game loop utama */
    @Override
    public void run() {
        long lastTime = System.nanoTime();
        long lag      = 0;
        while (running) {
            long now   = System.nanoTime();
            long delta = now - lastTime;
            lastTime   = now;
            lag       += delta;
            while (lag >= TARGET_NS) {
                if (state == GameState.PLAYING) update();
                lag -= TARGET_NS;
            }
            repaint();
            long sleepTime = (TARGET_NS - (System.nanoTime() - now)) / 1_000_000;
            if (sleepTime > 0) {
                try { Thread.sleep(sleepTime); } catch (InterruptedException ignored) {}
            }
        }
    }

    /** Inisialisasi / reset game */
    private void initNewGame() {
        player     = new Player(80, HEIGHT / 2 - 15);
        background = new Background(WIDTH, HEIGHT);
        enemies.clear();
        explosions.clear();
        powerUps.clear();
        wave                    = 1;
        enemiesSpawnedThisWave  = 0;
        bossSpawned             = false;
        waveCleared             = false;
        waveClearTimer          = 0;
        enemySpawnTimer         = 0;
        enemySpawnInterval      = 80;
        state                   = GameState.PLAYING;
    }

    /** Update semua logika game */
    private void update() {
        background.update();

        // Screen shake
        if (screenShake > 0) screenShake--;

        // Update player
        player.update(keyUp, keyDown, keyLeft, keyRight,
                      keyShooting || mouseShoot,
                      mouseX, mouseY, useMouse,
                      WIDTH, HEIGHT);

        if (!player.isAlive()) {
            SoundManager.playGameOver();
            state = GameState.GAME_OVER;
            return;
        }

        // Spawn musuh
        spawnEnemies();

        // Update musuh
        for (Enemy e : enemies) {
            e.update(player.getX() + player.getWidth() / 2.0,
                     player.getY() + player.getHeight() / 2.0,
                     WIDTH, HEIGHT);
        }

        // Update power-up
        for (PowerUp p : powerUps) p.update();
        powerUps.removeIf(p -> !p.isActive() || p.getX() < -50);

        // Update ledakan
        for (Explosion ex : explosions) ex.update();
        explosions.removeIf(ex -> !ex.isActive());

        // Cek collision
        checkCollisions();

        // Bersihkan musuh tidak aktif
        enemies.removeIf(e -> !e.isActive());

        // Cek wave selesai
        checkWaveProgress();
    }

    /** Spawn musuh berdasarkan wave */
    private void spawnEnemies() {
        if (waveCleared) return;

        // Boss di akhir setiap wave
        boolean isBossWave = (enemiesSpawnedThisWave >= enemiesPerWave && !bossSpawned && enemies.isEmpty());
        if (isBossWave) {
            spawnEnemy(Enemy.EnemyType.BOSS);
            bossSpawned = true;
            return;
        }
        if (bossSpawned) return;

        enemySpawnTimer++;
        if (enemySpawnTimer < enemySpawnInterval) return;
        if (enemiesSpawnedThisWave >= enemiesPerWave) return;

        enemySpawnTimer = 0;

        // Pilih tipe musuh berdasarkan wave
        Enemy.EnemyType t;
        int r = random.nextInt(100);
        if (wave == 1) {
            t = Enemy.EnemyType.FIGHTER;
        } else if (wave == 2) {
            t = (r < 60) ? Enemy.EnemyType.FIGHTER : Enemy.EnemyType.ZIGZAG;
        } else if (wave == 3) {
            t = (r < 40) ? Enemy.EnemyType.FIGHTER : (r < 70) ? Enemy.EnemyType.ZIGZAG : Enemy.EnemyType.DIVER;
        } else {
            t = (r < 30) ? Enemy.EnemyType.FIGHTER : (r < 60) ? Enemy.EnemyType.ZIGZAG : Enemy.EnemyType.DIVER;
        }
        spawnEnemy(t);
    }

    private void spawnEnemy(Enemy.EnemyType type) {
        int ey = random.nextInt(HEIGHT - 80) + 40;
        enemies.add(new Enemy(WIDTH + 20, ey, type, WIDTH, HEIGHT));
        enemiesSpawnedThisWave++;
    }

    /** Cek semua collision */
    private void checkCollisions() {
        List<Bullet> playerBullets = player.getBullets();

        // Peluru player vs musuh
        for (Bullet b : playerBullets) {
            if (!b.isActive()) continue;
            for (Enemy e : enemies) {
                if (!e.isActive()) continue;
                if (b.getBounds().intersects(e.getBounds())) {
                    b.setActive(false);
                    e.takeDamage(1);
                    if (!e.isActive()) {
                        spawnExplosion(e.getX() + e.getWidth() / 2.0,
                                       e.getY() + e.getHeight() / 2.0,
                                       e.isBoss() ? Explosion.ExplosionType.LARGE
                                                  : Explosion.ExplosionType.MEDIUM);
                        player.addScore(e.getScoreValue());
                        trySpawnPowerUp(e.getX(), e.getY());
                        if (e.isBoss()) {
                            SoundManager.playBigBoom();
                            screenShake = 30; shakeIntensity = 8;
                        } else {
                            SoundManager.playExplosion();
                        }
                    } else {
                        spawnExplosion(b.getX(), b.getY(), Explosion.ExplosionType.SMALL);
                    }
                }
            }
        }

        // Peluru musuh vs player
        for (Enemy e : enemies) {
            for (EnemyBullet eb : e.getBullets()) {
                if (!eb.isActive()) continue;
                if (eb.getBounds().intersects(player.getBounds())) {
                    eb.setActive(false);
                    player.takeDamage();
                    if (!player.isAlive()) {
                        SoundManager.playBigBoom();
                        spawnExplosion(player.getX() + player.getWidth() / 2.0,
                                       player.getY() + player.getHeight() / 2.0,
                                       Explosion.ExplosionType.LARGE);
                    } else {
                        SoundManager.playHit();
                        screenShake = 15; shakeIntensity = 5;
                    }
                }
            }
        }

        // Musuh vs player (tabrakan langsung)
        for (Enemy e : enemies) {
            if (!e.isActive()) continue;
            if (e.getBounds().intersects(player.getBounds())) {
                e.takeDamage(99);
                player.takeDamage();
                spawnExplosion(e.getX(), e.getY(), Explosion.ExplosionType.MEDIUM);
                screenShake = 20; shakeIntensity = 6;
            }
        }

        // Player vs power-up
        for (PowerUp p : powerUps) {
            if (!p.isActive()) continue;
            if (p.getBounds().intersects(player.getBounds())) {
                player.activatePowerUp(p.getType());
                SoundManager.playPowerUp();
                p.setActive(false);
            }
        }
    }

    private void spawnExplosion(double x, double y, Explosion.ExplosionType type) {
        explosions.add(new Explosion(x, y, type));
    }

    private void trySpawnPowerUp(double x, double y) {
        if (random.nextInt(100) < 25) {
            PowerUp.Type[] types = PowerUp.Type.values();
            PowerUp.Type t = types[random.nextInt(types.length)];
            powerUps.add(new PowerUp(x, y, t));
        }
    }

    /** Cek apakah wave sudah selesai */
    private void checkWaveProgress() {
        if (bossSpawned && enemies.isEmpty() && !waveCleared) {
            waveCleared    = true;
            waveClearTimer = 180; // 3 detik
        }
        if (waveCleared) {
            waveClearTimer--;
            if (waveClearTimer <= 0) {
                if (wave >= maxWave) {
                    SoundManager.playWin();
                    state = GameState.WIN;
                } else {
                    SoundManager.playWaveClear();
                    wave++;
                    enemiesSpawnedThisWave = 0;
                    bossSpawned            = false;
                    waveCleared            = false;
                    enemySpawnInterval     = Math.max(40, 80 - wave * 8);
                    enemiesPerWave         = 8 + wave * 2;
                }
            }
        }
    }

    // ===================== RENDERING =====================

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Screen shake (translasi acak)
        if (screenShake > 0) {
            int sx = (int)((random.nextDouble() - 0.5) * shakeIntensity);
            int sy = (int)((random.nextDouble() - 0.5) * shakeIntensity);
            g2d.translate(sx, sy);
        }

        switch (state) {
            case MENU:      drawMenu(g2d);    break;
            case PLAYING:   drawGame(g2d);    break;
            case PAUSED:    drawGame(g2d); drawPause(g2d); break;
            case GAME_OVER: drawGame(g2d); drawGameOver(g2d); break;
            case WIN:       drawGame(g2d); drawWin(g2d); break;
        }
    }

    private void drawGame(Graphics2D g) {
        background.draw(g);
        for (PowerUp p : powerUps) p.draw(g);
        for (Enemy e : enemies) e.draw(g);
        if (player != null) player.draw(g);
        for (Explosion ex : explosions) ex.draw(g);
        drawHUD(g);
        if (useMouse && mouseOnScreen) drawMouseCursor(g);
        if (waveCleared && state == GameState.PLAYING) drawWaveClear(g);
    }

    /** Gambar crosshair custom saat mode mouse aktif */
    private void drawMouseCursor(Graphics2D g) {
        int x = mouseX, y = mouseY;
        int r = 12;
        g.setColor(new Color(255, 255, 100, 200));
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
        g.drawLine(x - r - 5, y, x - r + 3, y);
        g.drawLine(x + r - 3, y, x + r + 5, y);
        g.drawLine(x, y - r - 5, x, y - r + 3);
        g.drawLine(x, y + r - 3, x, y + r + 5);
        g.setColor(new Color(255, 100, 100, 180));
        g.fillOval(x - 2, y - 2, 4, 4);
    }

    private void drawHUD(Graphics2D g) {
        // Panel HUD atas
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRect(0, 0, WIDTH, 45);

        // Score
        g.setColor(new Color(255, 220, 50));
        g.setFont(fontMed);
        g.drawString("SCORE: " + player.getScore(), 15, 30);

        // Wave
        g.setColor(new Color(100, 200, 255));
        String waveStr = "WAVE " + wave + "/" + maxWave;
        FontMetrics fm = g.getFontMetrics();
        g.drawString(waveStr, WIDTH / 2 - fm.stringWidth(waveStr) / 2, 30);

        // HP bar
        g.setColor(Color.DARK_GRAY);
        g.fillRect(WIDTH - 165, 12, 150, 20);
        int hpW = (int)(150.0 * player.getHp() / 3);
        g.setColor(new Color(50, 220, 80));
        g.fillRect(WIDTH - 165, 12, hpW, 20);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1));
        g.drawRect(WIDTH - 165, 12, 150, 20);
        g.setFont(fontSmall);
        g.setColor(Color.WHITE);
        g.drawString("HP", WIDTH - 185, 27);

        // Shield indicator
        if (player.hasShield()) {
            g.setColor(new Color(0, 200, 255));
            g.setFont(fontSmall);
            g.drawString("[SHIELD]", WIDTH - 165, 50);
        }

        // Mode kontrol & mute info (pojok kiri bawah)
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.setColor(new Color(180, 180, 180, 160));
        String modeStr = useMouse ? "Mouse Mode (M: toggle)" : "Keyboard Mode (M: toggle)";
        g.drawString(modeStr, 10, HEIGHT - 22);
        String muteStr = SoundManager.isMuted() ? "[MUTED] N: unmute" : "N: mute sound";
        g.drawString(muteStr, 10, HEIGHT - 8);
    }

    private void drawWaveClear(Graphics2D g) {
        g.setColor(new Color(255, 220, 50, 200));
        g.setFont(fontBig);
        String msg = "WAVE " + wave + " CLEAR!";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(msg, WIDTH / 2 - fm.stringWidth(msg) / 2, HEIGHT / 2);
    }

    private void drawMenu(Graphics2D g) {
        // Background gradasi
        GradientPaint gp = new GradientPaint(0, 0, new Color(5, 5, 30), 0, HEIGHT, new Color(20, 5, 50));
        g.setPaint(gp);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Bintang dekoratif
        g.setColor(new Color(255, 255, 255, 80));
        for (int i = 0; i < 60; i++) {
            int sx = (i * 137) % WIDTH;
            int sy = (i * 97)  % HEIGHT;
            g.fillOval(sx, sy, 2, 2);
        }

        // Judul
        g.setColor(new Color(255, 220, 50));
        g.setFont(new Font("Arial", Font.BOLD, 56));
        String title = "PLATYPUS";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, WIDTH / 2 - fm.stringWidth(title) / 2, 160);

        g.setColor(new Color(200, 180, 255));
        g.setFont(new Font("Arial", Font.BOLD, 22));
        String sub = "SPACE SHOOTER";
        fm = g.getFontMetrics();
        g.drawString(sub, WIDTH / 2 - fm.stringWidth(sub) / 2, 200);

        // Instruksi
        g.setColor(Color.WHITE);
        g.setFont(fontMed);
        String[] lines = {
            "WASD / Arrow Keys  -  Move (Keyboard Mode)",
            "SPACE              -  Shoot",
            "M                  -  Toggle Mouse / Keyboard",
            "Mouse Move         -  Aim (Mouse Mode)",
            "Left Click         -  Shoot (Mouse Mode)",
            "Right Click        -  Pause",
            "N                  -  Mute / Unmute Sound",
            "P                  -  Pause",
            "",
            "Collect power-ups to upgrade weapons!",
            "Defeat the BOSS to clear each wave!"
        };
        int startY = 280;
        g.setFont(fontSmall);
        for (String line : lines) {
            fm = g.getFontMetrics();
            g.drawString(line, WIDTH / 2 - fm.stringWidth(line) / 2, startY);
            startY += 28;
        }

        // Tombol Start
        drawButton(g, WIDTH / 2 - 100, HEIGHT - 130, 200, 50, "PRESS ENTER TO START", new Color(50, 180, 80));
    }

    private void drawButton(Graphics2D g, int x, int y, int w, int h, String text, Color color) {
        g.setColor(color.darker());
        g.fillRoundRect(x + 3, y + 3, w, h, 12, 12);
        g.setColor(color);
        g.fillRoundRect(x, y, w, h, 12, 12);
        g.setColor(color.brighter());
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(x, y, w, h, 12, 12);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x + (w - fm.stringWidth(text)) / 2, y + h / 2 + fm.getAscent() / 2 - 2);
    }

    private void drawPause(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(Color.WHITE);
        g.setFont(fontBig);
        String msg = "PAUSED";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(msg, WIDTH / 2 - fm.stringWidth(msg) / 2, HEIGHT / 2 - 20);
        g.setFont(fontSmall);
        String sub = "Press P to resume";
        fm = g.getFontMetrics();
        g.drawString(sub, WIDTH / 2 - fm.stringWidth(sub) / 2, HEIGHT / 2 + 30);
    }

    private void drawGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(new Color(220, 50, 50));
        g.setFont(fontBig);
        String msg = "GAME OVER";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(msg, WIDTH / 2 - fm.stringWidth(msg) / 2, HEIGHT / 2 - 40);
        g.setColor(Color.WHITE);
        g.setFont(fontMed);
        String score = "Score: " + player.getScore();
        fm = g.getFontMetrics();
        g.drawString(score, WIDTH / 2 - fm.stringWidth(score) / 2, HEIGHT / 2 + 10);
        g.setFont(fontSmall);
        String restart = "Press ENTER to restart  |  ESC for menu";
        fm = g.getFontMetrics();
        g.drawString(restart, WIDTH / 2 - fm.stringWidth(restart) / 2, HEIGHT / 2 + 55);
    }

    private void drawWin(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, WIDTH, HEIGHT);
        g.setColor(new Color(255, 220, 50));
        g.setFont(fontBig);
        String msg = "YOU WIN!";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(msg, WIDTH / 2 - fm.stringWidth(msg) / 2, HEIGHT / 2 - 40);
        g.setColor(Color.WHITE);
        g.setFont(fontMed);
        String score = "Final Score: " + player.getScore();
        fm = g.getFontMetrics();
        g.drawString(score, WIDTH / 2 - fm.stringWidth(score) / 2, HEIGHT / 2 + 10);
        g.setFont(fontSmall);
        String restart = "Press ENTER to play again  |  ESC for menu";
        fm = g.getFontMetrics();
        g.drawString(restart, WIDTH / 2 - fm.stringWidth(restart) / 2, HEIGHT / 2 + 55);
    }

    // ===================== INPUT HANDLING =====================

    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_UP    || k == KeyEvent.VK_W) keyUp      = true;
        if (k == KeyEvent.VK_DOWN  || k == KeyEvent.VK_S) keyDown    = true;
        if (k == KeyEvent.VK_LEFT  || k == KeyEvent.VK_A) keyLeft    = true;
        if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) keyRight   = true;
        if (k == KeyEvent.VK_SPACE)                        keyShooting = true;

        if (k == KeyEvent.VK_ENTER) {
            if (state == GameState.MENU || state == GameState.GAME_OVER || state == GameState.WIN) {
                initNewGame();
            }
        }
        if (k == KeyEvent.VK_P) {
            if (state == GameState.PLAYING) state = GameState.PAUSED;
            else if (state == GameState.PAUSED) state = GameState.PLAYING;
        }
        if (k == KeyEvent.VK_ESCAPE) {
            if (state == GameState.GAME_OVER || state == GameState.WIN || state == GameState.PAUSED) {
                state = GameState.MENU;
            }
        }
        // Toggle mode kontrol mouse/keyboard
        if (k == KeyEvent.VK_M && state == GameState.PLAYING) {
            useMouse = !useMouse;
            // Sembunyikan/tampilkan cursor sistem
            if (useMouse) {
                setCursor(getToolkit().createCustomCursor(
                    new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_ARGB),
                    new Point(0, 0), "blank"));
            } else {
                setCursor(Cursor.getDefaultCursor());
            }
        }
        // Toggle mute
        if (k == KeyEvent.VK_N) {
            SoundManager.toggleMute();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_UP    || k == KeyEvent.VK_W) keyUp      = false;
        if (k == KeyEvent.VK_DOWN  || k == KeyEvent.VK_S) keyDown    = false;
        if (k == KeyEvent.VK_LEFT  || k == KeyEvent.VK_A) keyLeft    = false;
        if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) keyRight   = false;
        if (k == KeyEvent.VK_SPACE)                        keyShooting = false;
    }

    @Override public void keyTyped(KeyEvent e) {}

    // ── Mouse ──────────────────────────────────────────────────────────────

    @Override
    public void mouseClicked(MouseEvent e) {
        if (state == GameState.MENU) initNewGame();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (state == GameState.PLAYING) {
            if (e.getButton() == MouseEvent.BUTTON1) mouseShoot = true;   // klik kiri = tembak
            if (e.getButton() == MouseEvent.BUTTON3) {                     // klik kanan = pause
                state = GameState.PAUSED;
            }
        } else if (state == GameState.PAUSED) {
            if (e.getButton() == MouseEvent.BUTTON3) state = GameState.PLAYING;
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) mouseShoot = false;
    }

    @Override
    public void mouseEntered(MouseEvent e) { mouseOnScreen = true; }

    @Override
    public void mouseExited(MouseEvent e)  { mouseOnScreen = false; mouseShoot = false; }

    // ── Mouse Motion ───────────────────────────────────────────────────────

    @Override
    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }
}
