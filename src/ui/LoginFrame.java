package ui;

import dao.UserDAO;
import model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    JTextField tfUser = new JTextField(15);
    JPasswordField tfPass = new JPasswordField(15);
    JButton btnLogin = new JButton("Masuk");
    UserDAO dao = new UserDAO();

    public LoginFrame() {
        setTitle("Login Sistem Keuangan");
        setSize(400, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel utama
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 250, 255)); // putih kebiruan
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Judul
        JLabel lblTitle = new JLabel("Sistem Keuangan Organisasi", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(30, 60, 114));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);

        // Username
        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(tfUser, gbc);

        // Password
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(tfPass, gbc);

        // Tombol login
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        btnLogin.setPreferredSize(new Dimension(120, 40));
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(60, 130, 200)); // biru terlihat
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setOpaque(true);
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);

        // Efek hover
        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnLogin.setBackground(new Color(40, 100, 170));
            }
            public void mouseExited(MouseEvent e) {
                btnLogin.setBackground(new Color(60, 130, 200));
            }
        });

        panel.add(btnLogin, gbc);

        // Aksi tombol
        btnLogin.addActionListener(e -> login());

        add(panel);
    }

    void login() {
        String u = tfUser.getText().trim();
        String p = new String(tfPass.getPassword()).trim();

        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi username dan password");
            return;
        }

        User user = dao.login(u, p);
        if (user != null) {
            dispose();
            if (user.getRole().equals("admin")) {
                new AdminFrame(user).setVisible(true);
            } else {
                new BendaharaFrame(user).setVisible(true);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Login gagal, periksa kembali data");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
