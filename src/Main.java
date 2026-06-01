import javax.swing.*;

/**
 * Entry point aplikasi game Platypus Space Shooter
 * Proyek Akhir Grafika Komputer dan Multimedia
 */
public class Main {

    public static void main(String[] args) {
        // Generate sprite PNG ke folder assets/ jika belum ada
        SpriteGenerator.generateIfMissing();

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Platypus Space Shooter - Grafika Komputer");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            GamePanel gamePanel = new GamePanel();
            frame.add(gamePanel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            // Shutdown sound saat window ditutup
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    SoundManager.shutdown();
                }
            });

            gamePanel.startGame();
        });
    }
}
