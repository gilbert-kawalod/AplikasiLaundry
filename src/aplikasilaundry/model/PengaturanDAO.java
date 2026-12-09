/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasilaundry.model;

import aplikasilaundry.config.Koneksi;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PengaturanDAO {

    public static final class JenisSetting {
        private final int id;
        private final String nama;
        private final BigDecimal hargaPerKg;
        private final boolean aktif;

        public JenisSetting(int id, String nama, BigDecimal hargaPerKg, boolean aktif) {
            this.id = id;
            this.nama = nama;
            this.hargaPerKg = hargaPerKg;
            this.aktif = aktif;
        }

        public int getId() { return id; }
        public String getNama() { return nama; }
        public BigDecimal getHargaPerKg() { return hargaPerKg; }
        public boolean isAktif() { return aktif; }
    }

    public static final class UserSetting {
        private final int id;
        private final String username;
        private final String namaLengkap;
        private final String role;

        public UserSetting(int id, String username, String namaLengkap, String role) {
            this.id = id;
            this.username = username;
            this.namaLengkap = namaLengkap;
            this.role = role;
        }

        public int getId() { return id; }
        public String getUsername() { return username; }
        public String getNamaLengkap() { return namaLengkap; }
        public String getRole() { return role; }
    }

    public List<JenisSetting> getJenis() throws SQLException {
        List<JenisSetting> hasil = new ArrayList<>();
        String sql = "SELECT id_jenis, nama_jenis, harga_per_kg, aktif "
                   + "FROM jenis_cucian ORDER BY nama_jenis";

        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new JenisSetting(
                        rs.getInt("id_jenis"),
                        rs.getString("nama_jenis"),
                        rs.getBigDecimal("harga_per_kg"),
                        rs.getBoolean("aktif")));
            }
        }
        return hasil;
    }

    public void tambahJenis(String nama, BigDecimal harga) throws SQLException {
        String sql = "INSERT INTO jenis_cucian (nama_jenis, harga_per_kg, aktif) "
                   + "VALUES (?, ?, TRUE)";

        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setBigDecimal(2, harga);
            ps.executeUpdate();
        }
    }

    public void ubahJenis(int id, String nama, BigDecimal harga) throws SQLException {
        String sql = "UPDATE jenis_cucian "
                   + "SET nama_jenis = ?, harga_per_kg = ? WHERE id_jenis = ?";

        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setBigDecimal(2, harga);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void setJenisAktif(int id, boolean aktif) throws SQLException {
        String sql = "UPDATE jenis_cucian SET aktif = ? WHERE id_jenis = ?";

        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public List<UserSetting> getUsers() throws SQLException {
        List<UserSetting> hasil = new ArrayList<>();
        String sql = "SELECT id_user, username, nama_lengkap, role "
                   + "FROM users ORDER BY nama_lengkap";

        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new UserSetting(
                        rs.getInt("id_user"),
                        rs.getString("username"),
                        rs.getString("nama_lengkap"),
                        rs.getString("role")));
            }
        }
        return hasil;
    }

    public void tambahUser(String username, String namaLengkap,
                           String password, String role) throws SQLException {
        String sql = "INSERT INTO users (username, password, nama_lengkap, role) "
                   + "VALUES (?, SHA2(?, 256), ?, ?)";

        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, namaLengkap);
            ps.setString(4, role);
            ps.executeUpdate();
        }
    }

    public void ubahUser(int id, String namaLengkap, String role,
                         String passwordBaru) throws SQLException {
        boolean gantiPassword = passwordBaru != null && !passwordBaru.isEmpty();

        String sql = gantiPassword
                ? "UPDATE users SET nama_lengkap = ?, role = ?, "
                    + "password = SHA2(?, 256) WHERE id_user = ?"
                : "UPDATE users SET nama_lengkap = ?, role = ? WHERE id_user = ?";

        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, namaLengkap);
            ps.setString(2, role);

            if (gantiPassword) {
                ps.setString(3, passwordBaru);
                ps.setInt(4, id);
            } else {
                ps.setInt(3, id);
            }

            ps.executeUpdate();
        }
    }
}
