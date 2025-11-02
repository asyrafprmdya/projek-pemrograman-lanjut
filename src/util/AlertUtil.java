package util;

import javax.swing.*;
import java.awt.*;

public class AlertUtil {

    public static void success(Component parent, String message) {
        // 1. Simpan warna lama
        Object oldOptionPaneBackground = UIManager.get("OptionPane.background");
        Object oldPanelBackground = UIManager.get("Panel.background");
        Object oldMessageForeground = UIManager.get("OptionPane.messageForeground");

        try {
            // 2. Atur warna baru
            UIManager.put("OptionPane.background", new Color(240, 253, 244));
            UIManager.put("Panel.background", new Color(240, 253, 244));
            UIManager.put("OptionPane.messageForeground", new Color(0, 100, 0)); // Dark green

            // 3. Tampilkan dialog (Perhatikan: new ImageIcon() sudah dihapus)
            JOptionPane.showMessageDialog(parent,
                    message,
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE,
                    UIManager.getIcon("OptionPane.informationIcon")); // <-- PERBAIKAN COMPILE ERROR
        
        } finally {
            // 4. Kembalikan warna lama APAPUN YANG TERJADI
            UIManager.put("OptionPane.background", oldOptionPaneBackground);
            UIManager.put("Panel.background", oldPanelBackground);
            UIManager.put("OptionPane.messageForeground", oldMessageForeground);
        }
    }

    public static void error(Component parent, String message) {
        // 1. Simpan warna lama
        Object oldOptionPaneBackground = UIManager.get("OptionPane.background");
        Object oldPanelBackground = UIManager.get("Panel.background");
        Object oldMessageForeground = UIManager.get("OptionPane.messageForeground");

        try {
            // 2. Atur warna baru
            UIManager.put("OptionPane.background", new Color(255, 240, 240));
            UIManager.put("Panel.background", new Color(255, 240, 240));
            UIManager.put("OptionPane.messageForeground", new Color(150, 0, 0)); // Dark red

            // 3. Tampilkan dialog (Perhatikan: new ImageIcon() sudah dihapus)
            JOptionPane.showMessageDialog(parent,
                    message,
                    "Error",
                    JOptionPane.ERROR_MESSAGE,
                    UIManager.getIcon("OptionPane.errorIcon")); // <-- PERBAIKAN COMPILE ERROR
        
        } finally {
            // 4. Kembalikan warna lama
            UIManager.put("OptionPane.background", oldOptionPaneBackground);
            UIManager.put("Panel.background", oldPanelBackground);
            UIManager.put("OptionPane.messageForeground", oldMessageForeground);
        }
    }

    // Method confirm() tidak perlu mengubah UIManager, jadi bisa langsung
    public static void confirm(Component parent, String message) {
        JOptionPane.showMessageDialog(parent,
                message,
                "Konfirmasi",
                JOptionPane.QUESTION_MESSAGE,
                UIManager.getIcon("OptionPane.questionIcon")); // <-- PERBAIKAN COMPILE ERROR
    }
}