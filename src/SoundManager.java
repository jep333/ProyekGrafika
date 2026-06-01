import javax.sound.sampled.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * SoundManager - Generate dan mainkan efek suara menggunakan Java Sound API
 * Semua suara di-generate secara programatik (tidak butuh file audio eksternal)
 * Memenuhi kriteria Unsur Multimedia: Audio
 */
public class SoundManager {

    private static final int SAMPLE_RATE = 44100;
    private static boolean muted = false;

    // Thread pool untuk play sound tanpa blocking game loop
    private static final ExecutorService pool = Executors.newFixedThreadPool(4);

    // ── PUBLIC API ───────────────────────────────────────────────────────────

    public static void playShoot()     { if (!muted) pool.execute(() -> playShootSound()); }
    public static void playExplosion() { if (!muted) pool.execute(() -> playExplosionSound()); }
    public static void playBigBoom()   { if (!muted) pool.execute(() -> playBigBoomSound()); }
    public static void playPowerUp()   { if (!muted) pool.execute(() -> playPowerUpSound()); }
    public static void playHit()       { if (!muted) pool.execute(() -> playHitSound()); }
    public static void playGameOver()  { if (!muted) pool.execute(() -> playGameOverSound()); }
    public static void playWin()       { if (!muted) pool.execute(() -> playWinSound()); }
    public static void playWaveClear() { if (!muted) pool.execute(() -> playWaveClearSound()); }

    public static void toggleMute() { muted = !muted; }
    public static boolean isMuted() { return muted; }

    // ── SOUND GENERATORS ────────────────────────────────────────────────────

    /** Suara tembak: laser pendek */
    private static void playShootSound() {
        int frames = SAMPLE_RATE / 12; // ~83ms
        byte[] buf = new byte[frames];
        for (int i = 0; i < frames; i++) {
            double t    = (double) i / SAMPLE_RATE;
            double freq = 800 - (600.0 * i / frames); // sweep turun
            double env  = 1.0 - (double) i / frames;
            buf[i] = (byte) (env * 60 * Math.sin(2 * Math.PI * freq * t));
        }
        play(buf);
    }

    /** Suara ledakan kecil */
    private static void playExplosionSound() {
        int frames = SAMPLE_RATE / 5; // 200ms
        byte[] buf = new byte[frames];
        java.util.Random rng = new java.util.Random(42);
        for (int i = 0; i < frames; i++) {
            double env = Math.pow(1.0 - (double) i / frames, 1.5);
            buf[i] = (byte) (env * 80 * (rng.nextDouble() * 2 - 1));
        }
        play(buf);
    }

    /** Suara ledakan besar (boss) */
    private static void playBigBoomSound() {
        int frames = SAMPLE_RATE / 2; // 500ms
        byte[] buf = new byte[frames];
        java.util.Random rng = new java.util.Random(7);
        for (int i = 0; i < frames; i++) {
            double t   = (double) i / SAMPLE_RATE;
            double env = Math.pow(1.0 - (double) i / frames, 0.8);
            double noise = rng.nextDouble() * 2 - 1;
            double tone  = Math.sin(2 * Math.PI * 60 * t) * 0.4;
            buf[i] = (byte) (env * 100 * (noise * 0.6 + tone));
        }
        play(buf);
    }

    /** Suara power-up: ascending arpeggio */
    private static void playPowerUpSound() {
        int frames = SAMPLE_RATE / 3; // 333ms
        byte[] buf = new byte[frames];
        double[] freqs = {440, 550, 660, 880};
        int segLen = frames / freqs.length;
        for (int i = 0; i < frames; i++) {
            int seg  = Math.min(i / segLen, freqs.length - 1);
            double t = (double) (i % segLen) / SAMPLE_RATE;
            double env = 1.0 - (double)(i % segLen) / segLen * 0.3;
            buf[i] = (byte) (env * 70 * Math.sin(2 * Math.PI * freqs[seg] * t));
        }
        play(buf);
    }

    /** Suara kena hit: pendek dan tajam */
    private static void playHitSound() {
        int frames = SAMPLE_RATE / 15; // ~67ms
        byte[] buf = new byte[frames];
        java.util.Random rng = new java.util.Random(13);
        for (int i = 0; i < frames; i++) {
            double env = 1.0 - (double) i / frames;
            buf[i] = (byte) (env * 90 * (rng.nextDouble() * 2 - 1));
        }
        play(buf);
    }

    /** Suara game over: descending tone */
    private static void playGameOverSound() {
        int frames = SAMPLE_RATE; // 1 detik
        byte[] buf = new byte[frames];
        double[] notes = {440, 370, 311, 261};
        int segLen = frames / notes.length;
        for (int i = 0; i < frames; i++) {
            int seg  = Math.min(i / segLen, notes.length - 1);
            double t = (double) i / SAMPLE_RATE;
            double env = 1.0 - (double)(i % segLen) / segLen * 0.5;
            buf[i] = (byte) (env * 80 * Math.sin(2 * Math.PI * notes[seg] * t));
        }
        play(buf);
    }

    /** Suara menang: fanfare */
    private static void playWinSound() {
        int frames = (int)(SAMPLE_RATE * 1.5);
        byte[] buf = new byte[frames];
        double[] notes = {523, 659, 784, 1047};
        int segLen = frames / notes.length;
        for (int i = 0; i < frames; i++) {
            int seg  = Math.min(i / segLen, notes.length - 1);
            double t = (double) i / SAMPLE_RATE;
            double env = 0.8 + 0.2 * Math.sin(2 * Math.PI * 8 * t); // vibrato
            buf[i] = (byte) (env * 75 * Math.sin(2 * Math.PI * notes[seg] * t));
        }
        play(buf);
    }

    /** Suara wave clear: short jingle */
    private static void playWaveClearSound() {
        int frames = SAMPLE_RATE / 2;
        byte[] buf = new byte[frames];
        double[] notes = {523, 659, 784};
        int segLen = frames / notes.length;
        for (int i = 0; i < frames; i++) {
            int seg  = Math.min(i / segLen, notes.length - 1);
            double t = (double) i / SAMPLE_RATE;
            double env = 1.0 - (double)(i % segLen) / segLen * 0.4;
            buf[i] = (byte) (env * 70 * Math.sin(2 * Math.PI * notes[seg] * t));
        }
        play(buf);
    }

    // ── PLAYBACK ─────────────────────────────────────────────────────────────

    private static void play(byte[] buf) {
        try {
            AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, fmt);
            if (!AudioSystem.isLineSupported(info)) return;
            SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(fmt, buf.length);
            line.start();
            line.write(buf, 0, buf.length);
            line.drain();
            line.close();
        } catch (Exception ignored) {}
    }

    public static void shutdown() {
        pool.shutdownNow();
    }
}
