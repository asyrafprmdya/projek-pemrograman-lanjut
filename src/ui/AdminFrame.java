package ui;

import dao.TransactionDAO;
import model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
// ... (import JFreeChart Anda) ...
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.general.PieDataset;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;

public class AdminFrame extends JFrame {
    // ... (Semua variabel Anda tetap sama) ...
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private static final Color COLOR_BG = new Color(245, 250, 255);
    private static final Color COLOR_SIDEBAR = new Color(60, 130, 200);
    private static final Color COLOR_HOVER = new Color(40, 100, 170);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.PLAIN, 14);
    TransactionDAO dao = new TransactionDAO();
    private ChartPanel chartPanel;
    private JLabel lblTotalPemasukanValue;
    private JLabel lblTotalPengeluaranValue;
    private JLabel lblSaldoValue;

    public AdminFrame(User user) {
        setTitle("Dashboard Admin - " + user.getFullname());
        // ... (sisanya sama) ...
        setSize(1000, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(COLOR_SIDEBAR);
        sidebar.setLayout(new GridLayout(5, 1, 0, 10)); 
        sidebar.setBorder(BorderFactory.createEmptyBorder(40, 10, 40, 10));

        // --- PERUBAHAN 1: Hapus emoji dari label user ---
        JLabel lblUser = new JLabel("<html><center>" + user.getFullname() + "</center></html>", SwingConstants.CENTER);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(Color.WHITE);
        // (Opsional) Tambahkan ikon user di sini jika mau
        try {
             lblUser.setIcon(new ImageIcon(getClass().getResource("/icons/user.png")));
        } catch (Exception e) {
             System.err.println("Gagal memuat ikon user.png");
        }

        // --- PERUBAHAN 2: Panggil createSidebarButton dengan path ikon ---
        // Ganti path ini dengan path ikon Anda!
        JButton btnDashboard = createSidebarButton("Dashboard", "/icons/dashboard.png");
        JButton btnTransaksi = createSidebarButton("Transaksi", "/icons/transaksi.png"); 
        JButton btnKategori = createSidebarButton("Kategori", "/icons/kategori.png");
        JButton btnLogout = createSidebarButton("Logout", "/icons/logout.png");

        sidebar.add(lblUser);
        sidebar.add(btnDashboard);
        sidebar.add(btnTransaksi); 
        sidebar.add(btnKategori);
        sidebar.add(btnLogout);
        add(sidebar, BorderLayout.WEST);

        // ... (Sisa kode (contentPanel, CardLayout, dll) tidak berubah) ...
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(COLOR_BG);
        JPanel panelDashboard = createDashboardPanel();
        TransactionPanel panelTransaksi = new TransactionPanel();
        CategoryPanel panelKategori = new CategoryPanel();
        contentPanel.add(panelDashboard, "DASHBOARD");
        contentPanel.add(panelTransaksi, "TRANSAKSI");
        contentPanel.add(panelKategori, "KATEGORI");
        add(contentPanel, BorderLayout.CENTER);
        btnDashboard.addActionListener(e -> {
            refreshDashboardData();
            cardLayout.show(contentPanel, "DASHBOARD");
        });
        btnTransaksi.addActionListener(e -> cardLayout.show(contentPanel, "TRANSAKSI"));
        btnKategori.addActionListener(e -> cardLayout.show(contentPanel, "KATEGORI"));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    // ... (Semua method dashboard, chart, dll TIDAK berubah) ...
    // --- Sisa method (createDashboardPanel, createChart, dll) TIDAK BERUBAH ---
    private PieDataset createDataset(double pemasukan, double pengeluaran) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        if (pemasukan > 0) dataset.setValue("Total Pemasukan", pemasukan);
        if (pengeluaran > 0) dataset.setValue("Total Pengeluaran", pengeluaran);
        if (pemasukan == 0 && pengeluaran == 0) dataset.setValue("Tidak Ada Data", 1);
        return dataset;
    }
    private JFreeChart createChart(PieDataset dataset) {
        JFreeChart chart = ChartFactory.createPieChart("Distribusi Keuangan", dataset, true, true, false);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setSectionPaint("Total Pemasukan", new Color(80, 180, 90));
        plot.setSectionPaint("Total Pengeluaran", new Color(200, 80, 80));
        plot.setSectionPaint("Tidak Ada Data", Color.LIGHT_GRAY);
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})", java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("id", "ID")), new java.text.DecimalFormat("0.00%")));
        plot.setNoDataMessage("Tidak ada data transaksi untuk ditampilkan.");
        return chart;
    }
    private void refreshDashboardData() {
        double totalPemasukan = dao.getTotalByTypeSafe("pemasukan");
        double totalPengeluaran = dao.getTotalByTypeSafe("pengeluaran");
        double saldo = totalPemasukan - totalPengeluaran;
        lblTotalPemasukanValue.setText("Rp " + String.format("%,.0f", totalPemasukan));
        lblTotalPengeluaranValue.setText("Rp " + String.format("%,.0f", totalPengeluaran));
        lblSaldoValue.setText("Rp " + String.format("%,.0f", saldo));
        if (chartPanel != null) {
            Container parent = chartPanel.getParent();
            if (parent != null) parent.remove(chartPanel);
            JFreeChart newChart = createChart(createDataset(totalPemasukan, totalPengeluaran));
            chartPanel = new ChartPanel(newChart);
            parent.add(chartPanel, BorderLayout.CENTER);
            parent.revalidate();
            parent.repaint();
        }
    }
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel title = new JLabel("Ringkasan Keuangan (Administrator)", SwingConstants.CENTER);
        title.setFont(FONT_TITLE);
        title.setForeground(new Color(30, 60, 114));
        panel.add(title, BorderLayout.NORTH);
        double initialPemasukan = dao.getTotalByTypeSafe("pemasukan");
        double initialPengeluaran = dao.getTotalByTypeSafe("pengeluaran");
        JFreeChart chart = createChart(createDataset(initialPemasukan, initialPengeluaran));
        chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(500, 300));
        chartPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel detailPanel = new JPanel(new GridLayout(1, 3, 20, 20));
        detailPanel.setBackground(COLOR_BG);
        detailPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));
        lblTotalPemasukanValue = new JLabel("Rp 0", SwingConstants.CENTER);
        lblTotalPengeluaranValue = new JLabel("Rp 0", SwingConstants.CENTER);
        lblSaldoValue = new JLabel("Rp 0", SwingConstants.CENTER);
        detailPanel.add(createInfoCard("Total Pemasukan", lblTotalPemasukanValue, new Color(80, 180, 90)));
        detailPanel.add(createInfoCard("Total Pengeluaran", lblTotalPengeluaranValue, new Color(200, 80, 80)));
        detailPanel.add(createInfoCard("Saldo Akhir", lblSaldoValue, new Color(60, 130, 200)));
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(COLOR_BG);
        centerPanel.add(chartPanel, BorderLayout.CENTER);
        centerPanel.add(detailPanel, BorderLayout.SOUTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        refreshDashboardData();
        return panel;
    }
    private JPanel createInfoCard(String title, JLabel descLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        card.setPreferredSize(new Dimension(200, 100));
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(color);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        descLabel.setForeground(new Color(60, 60, 60));
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(descLabel, BorderLayout.CENTER);
        return card;
    }

    // --- PERUBAHAN 3: Modifikasi createSidebarButton ---
    private JButton createSidebarButton(String text, String iconPath) {
        JButton button = new JButton(text);
        try {
            // Memuat ikon dari classpath (misal: src/icons/nama_ikon.png)
            button.setIcon(new ImageIcon(getClass().getResource(iconPath)));
        } catch (Exception e) {
            System.err.println("Gagal memuat ikon: " + iconPath);
            // Jika ikon gagal dimuat, tambahkan placeholder
            button.setText("[] " + text); 
        }
        
        button.setFocusPainted(false);
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setBackground(COLOR_SIDEBAR);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Styling tambahan untuk ikon
        button.setHorizontalAlignment(SwingConstants.LEFT); // Ratakan teks & ikon ke kiri
        button.setIconTextGap(15); // Jarak antara ikon dan teks
        // Padding agar tidak menempel di tepi kiri
        button.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0)); 

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(COLOR_HOVER);
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(COLOR_SIDEBAR);
            }
        });
        return button;
    }
}