package ui;

import dao.TransactionDAO;
import dao.CategoryDAO;
import model.TransactionModel;
import model.Category;
import util.AlertUtil;
import util.ExportUtil;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
// --- IMPORT BARU UNTUK DATE PICKER ---
import com.toedter.calendar.JDateChooser;
import java.util.Date; // Dibutuhkan untuk konversi tanggal

public class TransactionPanel extends JPanel {

    TransactionDAO dao = new TransactionDAO();
    CategoryDAO categoryDAO = new CategoryDAO();

    private List<TransactionModel> transactionList;

    JTable table = new JTable();
    JComboBox<String> cbType = new JComboBox<>(new String[]{"Pemasukan", "Pengeluaran"});
    JComboBox<Category> cbKategori = new JComboBox<>();
    
    // --- PERUBAHAN 1: Ganti JTextField dengan JDateChooser ---
    // JTextField tfTanggal = new JTextField(10);
    JDateChooser dateChooser = new JDateChooser();

    JTextField tfSumber = new JTextField(10);
    JTextField tfDeskripsi = new JTextField(10);
    JTextField tfJumlah = new JTextField(8);

    JLabel lblSumber;

    public TransactionPanel() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        form.add(new JLabel("Tipe"));
        form.add(cbType);
        form.add(new JLabel("Tanggal"));
        
        // --- PERUBAHAN 2: Tambahkan dateChooser ke form ---
        dateChooser.setDateFormatString("yyyy-MM-dd"); // Atur format
        form.add(dateChooser); 

        lblSumber = new JLabel("Diterima Dari:");
        form.add(lblSumber);
        form.add(tfSumber);
        form.add(new JLabel("Kategori"));
        form.add(cbKategori);
        form.add(new JLabel("Deskripsi"));
        form.add(tfDeskripsi);
        form.add(new JLabel("Jumlah"));
        form.add(tfJumlah);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ... (Panel tombol Anda tidak berubah) ...
        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Tambah");
        JButton btnEdit = new JButton("Ubah");
        JButton btnDel = new JButton("Hapus");
        JButton btnExport = new JButton("Export PDF");
        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDel);
        btnPanel.add(btnExport);
        add(btnPanel, BorderLayout.SOUTH);

        // ... (Listener tombol Anda tidak berubah) ...
        btnAdd.addActionListener(e -> insertData());
        btnEdit.addActionListener(e -> editData());
        btnDel.addActionListener(e -> deleteData());
        btnExport.addActionListener(e -> {
            String path = chooseSavePath("laporan_keuangan.pdf");
            if (path != null) ExportUtil.exportToPDF(table, path);
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                fillFormFromTable();
            }
        });

        loadKategori();
        loadData(); 

        cbType.addActionListener(e -> {
            loadData();
            if (cbType.getSelectedItem().equals("Pemasukan")) {
                lblSumber.setText("Diterima Dari:");
            } else {
                lblSumber.setText("Dibayarkan Kepada:");
            }
        });
    }

    // ... (loadKategori tidak berubah) ...
    void loadKategori() {
        cbKategori.removeAllItems();
        List<Category> list = categoryDAO.getAll();
        for (Category c : list) cbKategori.addItem(c);
    }

    void insertData() {
        try {
            TransactionModel t = new TransactionModel();
            String tipeLogika = cbType.getSelectedItem().toString().toLowerCase();
            t.setType(tipeLogika); 
            
            // --- PERUBAHAN 3: Ambil tanggal dari dateChooser ---
            if (dateChooser.getDate() == null) {
                AlertUtil.error(this, "Tanggal tidak boleh kosong!");
                return;
            }
            // Konversi java.util.Date ke java.sql.Date
            Date utilDate = dateChooser.getDate();
            java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
            t.setTanggal(sqlDate);
            // --- Akhir Perubahan 3 ---

            t.setSumber(tfSumber.getText());
            Category selected = (Category) cbKategori.getSelectedItem();
            t.setKategoriId(selected != null ? selected.getId() : 0);
            t.setDeskripsi(tfDeskripsi.getText());
            t.setJumlah(Double.parseDouble(tfJumlah.getText()));
            t.setCreatedBy(1);
            dao.insert(t);
            loadData();
            clearForm();
            AlertUtil.success(this, "Data berhasil disimpan!");
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error(this, "Gagal menyimpan data! Pastikan semua terisi.");
        }
    }

    void editData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            AlertUtil.error(this, "Pilih baris di tabel yang ingin diubah.");
            return;
        }

        try {
            TransactionModel originalTransaction = transactionList.get(selectedRow);
            int id = originalTransaction.getId();

            TransactionModel t = new TransactionModel();
            t.setId(id);
            String tipeLogika = cbType.getSelectedItem().toString().toLowerCase();
            t.setType(tipeLogika);
            
            // --- PERUBAHAN 4: Ambil tanggal dari dateChooser ---
            if (dateChooser.getDate() == null) {
                AlertUtil.error(this, "Tanggal tidak boleh kosong!");
                return;
            }
            Date utilDate = dateChooser.getDate();
            java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());
            t.setTanggal(sqlDate);
            // --- Akhir Perubahan 4 ---

            t.setSumber(tfSumber.getText());
            Category selected = (Category) cbKategori.getSelectedItem();
            t.setKategoriId(selected != null ? selected.getId() : 0);
            t.setDeskripsi(tfDeskripsi.getText());
            t.setJumlah(Double.parseDouble(tfJumlah.getText()));
            t.setCreatedBy(1); 

            dao.update(t);
            loadData();
            clearForm();
            AlertUtil.success(this, "Data berhasil diubah!");
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error(this, "Gagal mengubah data!");
        }
    }

    // ... (deleteData dan loadData tidak berubah) ...
    void deleteData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            AlertUtil.error(this, "Pilih baris di tabel yang ingin dihapus.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus data ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            TransactionModel originalTransaction = transactionList.get(selectedRow);
            int id = originalTransaction.getId();
            dao.delete(id);
            loadData();
            clearForm();
            AlertUtil.success(this, "Data berhasil dihapus!");
        }
    }
    
    void loadData() {
        if (cbType.getSelectedItem() == null) return;
        String tipeLogika = cbType.getSelectedItem().toString().toLowerCase();
        String[] col = {"No.", "Tipe", "Tanggal", "Pihak Terkait", "Kategori", "Deskripsi", "Jumlah"};
        DefaultTableModel model = new DefaultTableModel(col, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        transactionList = dao.getAll(tipeLogika); 
        int nomor = 1;
        for (TransactionModel t : transactionList) {
            model.addRow(new Object[]{
                    nomor,
                    t.getType(),
                    t.getTanggal(),
                    t.getSumber(),
                    t.getKategoriNama(),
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

    private void fillFormFromTable() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }
        TransactionModel t = transactionList.get(selectedRow);

        // --- PERUBAHAN 5: Set tanggal di dateChooser ---
        dateChooser.setDate(t.getTanggal()); // Mengatur tanggal di kalender
        // --- Akhir Perubahan 5 ---

        tfSumber.setText(t.getSumber());
        tfDeskripsi.setText(t.getDeskripsi());
        tfJumlah.setText(String.valueOf(t.getJumlah()));

        for (int i = 0; i < cbKategori.getItemCount(); i++) {
            Category c = cbKategori.getItemAt(i);
            if (c.getId() == t.getKategoriId()) {
                cbKategori.setSelectedIndex(i);
                break;
            }
        }
    }

    private void clearForm() {
        // --- PERUBAHAN 6: Kosongkan dateChooser ---
        dateChooser.setDate(null);
        // --- Akhir Perubahan 6 ---

        tfSumber.setText("");
        tfDeskripsi.setText("");
        tfJumlah.setText("");
        if (cbKategori.getItemCount() > 0) {
             cbKategori.setSelectedIndex(0);
        }
        table.clearSelection();
    }

    private String chooseSavePath(String defaultName) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File(defaultName));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            return fc.getSelectedFile().getAbsolutePath();
        }
        return null;
    }
}