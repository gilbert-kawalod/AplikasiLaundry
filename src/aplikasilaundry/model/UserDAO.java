/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aplikasilaundry.model;
import aplikasilaundry.config.Koneksi;
/**
 *
 * @author kawal
 */
import aplikasilaundry.config.Koneksi;
import java.sql.*;

public class UserDAO {
    public User cekLogin(String username, String password) throws SQLException {
        String sql = "SELECT id_user, nama_lengkap, role FROM users "
                   + "WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new User(rs.getInt("id_user"),
                        rs.getString("nama_lengkap"), rs.getString("role"));
            }
        }
    }
}