package dao;

import db.DBConnection;
import model.TransactionModel;
import java.sql.*;
import java.util.*;

public class TransactionDAO {

    public List<TransactionModel> getAll(String type) {
        List<TransactionModel> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection()) {
            String sql = """
                SELECT t.*, c.name AS kategori_nama
                FROM transactions t
                LEFT JOIN categories c ON t.kategori_id = c.id
                WHERE t.type = ?
                ORDER BY t.tanggal DESC
                """;
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TransactionModel t = new TransactionModel();
                t.setId(rs.getInt("id"));
                t.setType(rs.getString("type"));
                t.setTanggal(rs.getDate("tanggal"));
                t.setSumber(rs.getString("sumber"));
                t.setKategoriId(rs.getInt("kategori_id"));
                t.setKategoriNama(rs.getString("kategori_nama"));
                t.setDeskripsi(rs.getString("deskripsi"));
                t.setJumlah(rs.getDouble("jumlah"));
                t.setCreatedBy(rs.getInt("created_by"));
                list.add(t);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public void insert(TransactionModel t) {
        try (Connection c = DBConnection.getConnection()) {
            String sql = """
                INSERT INTO transactions(type, tanggal, sumber, kategori_id, deskripsi, jumlah, created_by)
                VALUES(?,?,?,?,?,?,?)
                """;
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, t.getType());
            ps.setDate(2, t.getTanggal());
            ps.setString(3, t.getSumber());
            ps.setInt(4, t.getKategoriId());
            ps.setString(5, t.getDeskripsi());
            ps.setDouble(6, t.getJumlah());
            ps.setInt(7, t.getCreatedBy());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update(TransactionModel t) {
        try (Connection c = DBConnection.getConnection()) {
            String sql = """
                UPDATE transactions SET type=?, tanggal=?, sumber=?, kategori_id=?, deskripsi=?, jumlah=? WHERE id=?
                """;
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, t.getType());
            ps.setDate(2, t.getTanggal());
            ps.setString(3, t.getSumber());
            ps.setInt(4, t.getKategoriId());
            ps.setString(5, t.getDeskripsi());
            ps.setDouble(6, t.getJumlah());
            ps.setInt(7, t.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        try (Connection c = DBConnection.getConnection()) {
            String sql = "DELETE FROM transactions WHERE id=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public double getTotalByTypeSafe(String type) {
        double total = 0;
        try (Connection c = DBConnection.getConnection()) {
            String sql = "SELECT COALESCE(SUM(jumlah),0) FROM transactions WHERE type=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) total = rs.getDouble(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return total;
    }

    // --- METHOD BARU DITAMBAHKAN DI SINI ---
    /**
     * Method PENCARIAN BARU
     * Mencari transaksi berdasarkan Tipe DAN/ATAU Kategori.
     * @param type - "semua", "pemasukan", atau "pengeluaran"
     * @param kategoriId - ID kategori spesifik, atau 0 untuk "Semua Kategori"
     * @return List hasil pencarian
     */
    public List<TransactionModel> searchTransactions(String type, int kategoriId) {
        List<TransactionModel> list = new ArrayList<>();
        
        // Query SQL dasar
        String sql = """
            SELECT t.*, c.name AS kategori_nama
            FROM transactions t
            LEFT JOIN categories c ON t.kategori_id = c.id
            WHERE 1=1
            """; // "WHERE 1=1" adalah trik untuk mempermudah penambahan kondisi AND

        // Buat daftar untuk menampung parameter
        List<Object> params = new ArrayList<>();

        // Tambahkan filter TIPE jika bukan "semua"
        if (!type.equalsIgnoreCase("semua")) {
            sql += " AND t.type = ?";
            params.add(type);
        }

        // Tambahkan filter KATEGORI jika bukan "Semua Kategori" (ID != 0)
        if (kategoriId != 0) {
            sql += " AND t.kategori_id = ?";
            params.add(kategoriId);
        }

        // Tambahkan pengurutan
        sql += " ORDER BY t.tanggal DESC";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            // Atur parameter ke PreparedStatement
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TransactionModel t = new TransactionModel();
                t.setId(rs.getInt("id"));
                t.setType(rs.getString("type"));
                t.setTanggal(rs.getDate("tanggal"));
                t.setSumber(rs.getString("sumber"));
                t.setKategoriId(rs.getInt("kategori_id"));
                t.setKategoriNama(rs.getString("kategori_nama"));
                t.setDeskripsi(rs.getString("deskripsi"));
                t.setJumlah(rs.getDouble("jumlah"));
                t.setCreatedBy(rs.getInt("created_by"));
                list.add(t);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}