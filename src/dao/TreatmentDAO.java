package dao;

import model.Treatment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) = "petugas gudang data".
 * Semua SQL ada di sini, class lain (GUI) cukup minta tolong lewat method.
 * Pakai PreparedStatement (anti SQL injection) dan ResultSet (baca hasil SELECT).
 */
public class TreatmentDAO {

    // ---------- CREATE ----------
    public int insert(Treatment t) throws SQLException {
        String sql = "INSERT INTO treatments(nama_perawatan, kategori, durasi_menit, harga) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNamaPerawatan());
            ps.setString(2, t.getKategori());
            ps.setInt(3, t.getDurasiMenit());
            ps.setInt(4, t.getHarga());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    // ---------- READ ----------
    /** keyword kosong = ambil semua; kalau diisi, cari di nama atau kategori. */
    public List<Treatment> findAll(String keyword) throws SQLException {
        String sql = "SELECT id, nama_perawatan, kategori, durasi_menit, harga FROM treatments "
                   + "WHERE nama_perawatan LIKE ? OR kategori LIKE ? ORDER BY id";
        List<Treatment> result = new ArrayList<>();
        String like = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Treatment(
                            rs.getInt("id"),
                            rs.getString("nama_perawatan"),
                            rs.getString("kategori"),
                            rs.getInt("durasi_menit"),
                            rs.getInt("harga")));
                }
            }
        }
        return result;
    }

    // ---------- UPDATE ----------
    public int update(Treatment t) throws SQLException {
        String sql = "UPDATE treatments SET nama_perawatan=?, kategori=?, durasi_menit=?, harga=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getNamaPerawatan());
            ps.setString(2, t.getKategori());
            ps.setInt(3, t.getDurasiMenit());
            ps.setInt(4, t.getHarga());
            ps.setInt(5, t.getId());
            return ps.executeUpdate();
        }
    }

    // ---------- DELETE ----------
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM treatments WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    // ---------- TRANSACTION 1: tambah banyak data sekaligus ----------
    /**
     * Analogi: belanja satu keranjang. Kalau satu barang gagal dibayar,
     * seluruh belanjaan dibatalkan (rollback), bukan separuh-separuh.
     */
    public int insertBatch(List<Treatment> list) throws SQLException {
        String sql = "INSERT INTO treatments(nama_perawatan, kategori, durasi_menit, harga) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);                 // mulai transaksi
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Treatment t : list) {
                    ps.setString(1, t.getNamaPerawatan());
                    ps.setString(2, t.getKategori());
                    ps.setInt(3, t.getDurasiMenit());
                    ps.setInt(4, t.getHarga());
                    ps.executeUpdate();
                }
                conn.commit();                         // semua sukses -> simpan permanen
                return list.size();
            } catch (SQLException e) {
                conn.rollback();                       // ada yang gagal -> batalkan semua
                throw e;
            }
        }
    }

    // ---------- TRANSACTION 2: naikkan/turunkan harga satu kategori ----------
    /** persen positif = naik, negatif = turun. Mengembalikan jumlah baris yang berubah. */
    public int adjustPriceByCategory(String kategori, double persen) throws SQLException {
        if (persen <= -100) {
            throw new SQLException("Persentase tidak valid (harga bisa jadi nol atau negatif).");
        }
        String sql = "UPDATE treatments SET harga = ROUND(harga * (1 + ? / 100)) WHERE kategori = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, persen);
                ps.setString(2, kategori);
                int rows = ps.executeUpdate();
                conn.commit();
                return rows;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Daftar kategori yang sudah ada (untuk pilihan di GUI). */
    public List<String> findCategories() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT DISTINCT kategori FROM treatments ORDER BY kategori");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString(1));
        }
        return list;
    }
}
