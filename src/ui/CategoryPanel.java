package ui;

import dao.CategoryDAO;
import model.Category;
import util.AlertUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
// --- IMPORT BARU ---
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CategoryPanel extends JPanel {

    CategoryDAO dao = new CategoryDAO();
    JTable table = new JTable();
    JTextField tfNama = new JTextField(10);
    JTextField tfDeskripsi = new JTextField(10);

    // --- PERUBAHAN 1: Tambahkan List untuk menyimpan data ---
    private List<Category> categoryList;

    public CategoryPanel() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        form.add(new JLabel("Nama"));
        form.add(tfNama);
        form.add(new JLabel("Deskripsi"));
        form.add(tfDeskripsi);
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Tambah");
        JButton btnEdit = new JButton("Ubah");
        JButton btnDel = new JButton("Hapus");

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDel);
        add(btnPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> tambah());
        btnEdit.addActionListener(e -> ubah());
        btnDel.addActionListener(e -> hapus());
        
        // --- PERUBAHAN 2: Tambahkan MouseListener ke tabel ---
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                fillFormFromTable();
            }
        });

        loadData();
    }

    void tambah() {
        Category c = new Category();
        c.setName(tfNama.getText());
        c.setDescription(tfDeskripsi.getText());
        dao.insert(c);
        loadData();
        clearForm();
        AlertUtil.success(this, "Kategori ditambah!");
    }

    void ubah() {
        int row = table.getSelectedRow();
        if (row == -1) {
            AlertUtil.error(this, "Pilih kategori di tabel yang ingin diubah.");
            return;
        }
        
        // --- PERUBAHAN 3: Ambil ID dari List, bukan dari tabel ---
        Category originalCategory = categoryList.get(row);
        int id = originalCategory.getId();

        Category c = new Category();
        c.setId(id); // Set ID yang benar
        c.setName(tfNama.getText());
        c.setDescription(tfDeskripsi.getText());
        dao.update(c);
        loadData();
        clearForm();
        AlertUtil.success(this, "Kategori diubah!");
    }

    void hapus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            AlertUtil.error(this, "Pilih kategori di tabel yang ingin dihapus.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus kategori ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // --- PERUBAHAN 4: Ambil ID dari List ---
            Category originalCategory = categoryList.get(row);
            int id = originalCategory.getId();
            
            dao.delete(id);
            loadData();
            clearForm();
            AlertUtil.success(this, "Kategori dihapus!");
        }
    }

    void loadData() {
        // --- PERUBAHAN 5: Gunakan List kelas ---
        categoryList = dao.getAll();
        
        // Ganti header "ID" menjadi "No."
        DefaultTableModel model = new DefaultTableModel(new String[]{"No.", "Nama", "Deskripsi"}, 0);
        int nomor = 1;
        for (Category c : categoryList) {
            model.addRow(new Object[]{nomor, c.getName(), c.getDescription()});
            nomor++;
        }
        table.setModel(model);
        
        if (table.getColumnModel().getColumnCount() > 0) {
             table.getColumnModel().getColumn(0).setMaxWidth(40);
        }
    }

    // --- PERUBAHAN 6: Method baru untuk mengisi form ---
    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return;
        }
        
        // Ambil data dari list, bukan dari tabel
        Category c = categoryList.get(row);
        tfNama.setText(c.getName());
        tfDeskripsi.setText(c.getDescription());
    }
    
    // --- PERUBAHAN 7: Method baru untuk membersihkan form ---
    private void clearForm() {
        tfNama.setText("");
        tfDeskripsi.setText("");
        table.clearSelection();
    }
}