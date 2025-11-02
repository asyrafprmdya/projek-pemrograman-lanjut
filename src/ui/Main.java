package ui;

import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            // Gunakan tampilan sistem (biar lebih halus)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Jalankan halaman login terlebih dahulu
        new LoginFrame().setVisible(true);
    }
}
