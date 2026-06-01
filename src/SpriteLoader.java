import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * SpriteLoader - Utility untuk load dan cache sprite PNG dari folder assets/
 * Ganti file PNG di folder assets/ untuk mengubah tampilan karakter
 */
public class SpriteLoader {

    // Cache supaya gambar tidak di-load ulang setiap frame
    private static final Map<String, BufferedImage> cache = new HashMap<>();

    // Path folder assets relatif terhadap working directory
    private static final String ASSETS_DIR = "assets/";

    /**
     * Load sprite dari file PNG.
     * Jika file tidak ditemukan, return null (akan fallback ke gambar manual).
     *
     * @param filename nama file, contoh: "player.png"
     * @return BufferedImage atau null jika gagal
     */
    public static BufferedImage load(String filename) {
        if (cache.containsKey(filename)) {
            return cache.get(filename);
        }

        try {
            File file = new File(ASSETS_DIR + filename);
            if (!file.exists()) {
                System.out.println("[SpriteLoader] File tidak ditemukan: " + ASSETS_DIR + filename);
                cache.put(filename, null); // cache null supaya tidak coba load terus
                return null;
            }
            BufferedImage img = ImageIO.read(file);
            cache.put(filename, img);
            System.out.println("[SpriteLoader] Loaded: " + filename);
            return img;
        } catch (IOException e) {
            System.out.println("[SpriteLoader] Gagal load: " + filename + " - " + e.getMessage());
            cache.put(filename, null);
            return null;
        }
    }

    /**
     * Hapus cache (berguna jika ingin hot-reload sprite saat runtime)
     */
    public static void clearCache() {
        cache.clear();
    }

    /**
     * Hapus cache untuk satu file tertentu
     */
    public static void clearCache(String filename) {
        cache.remove(filename);
    }
}
