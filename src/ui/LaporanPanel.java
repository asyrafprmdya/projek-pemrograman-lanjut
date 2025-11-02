package ui;

import dao.CategoryDAO;
import dao.TransactionDAO;
import model.Category;
import model.TransactionModel;
// --- IMPORT BARU ---
import util.ExportUtil;
import javax.swing.JFileChooser;
import java.io.File;
// --- AKHIR IMPORT BARU ---

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LaporanPanel extends JPanel {

    TransactionDAO transactionDAO = new TransactionDAO();
    CategoryDAO categoryDAO = new CategoryDAO();

    JTable table = new JTable();
    JComboBox<String> cbTipe;
    JComboBox<Category> cbKategori;

    private List<TransactionModel> transactionList;

    public LaporanPanel() {
        setLayout(new BorderLayout());

        // --- Panel Filter (NORTH) ---
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        filterPanel.add(new JLabel("Tipe:"));
        cbTipe = new JComboBox<>(new String[]{"Semua", "Pemasukan", "Pengeluaran"});
        filterPanel.add(cbTipe);

        filterPanel.add(new JLabel("Kategori:"));
        cbKategori = new JComboBox<>();
        filterPanel.add(cbKategori);

        JButton btnCari = new JButton("Tampilkan / Cari");
        filterPanel.add(btnCari);
        
        // --- PERUBAHAN 1: Tambahkan Tombol Export PDF ---
        JButton btnExportPDF = new JButton("Export PDF");
        filterPanel.add(btnExportPDF);
        // --- AKHIR PERUBAHAN 1 ---

        add(filterPanel, BorderLayout.NORTH);

        // --- Panel Tabel (CENTER) ---
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Aksi ---
        btnCari.addActionListener(e -> loadData());
        
        // --- PERUBAHAN 2: Tambahkan ActionListener untuk Export ---
        btnExportPDF.addActionListener(e -> exportPDF());
        // --- AKHIR PERUBAHAN 2 ---

        loadKategori();
        loadData();
    }

    void loadKategori() {
        cbKategori.removeAllItems();
        
        Category semua = new Category();
        semua.setId(0);
        semua.setName("Semua Kategori");
        cbKategori.addItem(semua);

        List<Category> list = categoryDAO.getAll();
        for (Category c : list) {
            cbKategori.addItem(c);
        }
    }

    void loadData() {
        String tipe = cbTipe.getSelectedItem().toString().toLowerCase();
        Category kat = (Category) cbKategori.getSelectedItem();
        int kategoriId = (kat != null) ? kat.getId() : 0;

        transactionList = transactionDAO.searchTransactions(tipe, kategoriId);

        String[] col = {"No.", "Tanggal", "Tipe", "Kategori", "Pihak Terkait", "Deskripsi", "Jumlah"};
        DefaultTableModel model = new DefaultTableModel(col, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        int nomor = 1;
        for (TransactionModel t : transactionList) {
            model.addRow(new Object[]{
                    nomor,
                    t.getTanggal(),
                    t.getType(),
                    t.getKategoriNama(),
                    t.getSumber(),
                    t.getDeskripsi(),
                    t.getJumlah()
            });
            nomor++;
        }
        
        table.setModel(model);

        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setMaxWidth(40);
        }
    }
    
    // --- PERUBAHAN 3: Method baru untuk export (dipanggil oleh tombol) ---
    private void exportPDF() {
        String path = chooseSavePath("laporan_keuangan_lengkap.pdf");
        if (path != null) {
            // Asumsi ExportUtil.exportToPDF() sudah ada
            ExportUtil.exportToPDF(table, path);
        }
    }

    // --- PERUBAHAN 4: Method helper untuk memilih lokasi file ---
    // (Disalin dari TransactionPanel.java)
    private String chooseSavePath(String defaultName) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(defaultName));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            return fc.getSelectedFile().getAbsolutePath();
        }
        return null;
    }
}