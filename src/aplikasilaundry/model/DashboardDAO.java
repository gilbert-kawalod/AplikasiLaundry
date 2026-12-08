package aplikasilaundry.model;

import aplikasilaundry.config.Koneksi;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardDAO {

    public RingkasanHariIni getRingkasanHariIni() throws SQLException {
        String sql = "SELECT COUNT(*), COALESCE(SUM(total), 0) FROM transaksi_laundry "
                   + "WHERE DATE(tanggal_masuk) = CURDATE()";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new RingkasanHariIni(rs.getInt(1), rs.getBigDecimal(2));
        }
    }

    /** Jumlah transaksi per status; status yang belum punya transaksi tidak ada di map. */
    public Map<String, Integer> getJumlahPerStatus() throws SQLException {
        Map<String, Integer> hasil = new LinkedHashMap<>();
        String sql = "SELECT status, COUNT(*) FROM transaksi_laundry GROUP BY status";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.put(rs.getString(1), rs.getInt(2));
            }
        }
        return hasil;
    }

    public List<TransaksiRingkas> getTransaksiTerbaru(int limit) throws SQLException {
        List<TransaksiRingkas> hasil = new ArrayList<>();
        String sql = "SELECT t.id_transaksi, t.tanggal_masuk, p.nama, t.status, t.total "
                   + "FROM transaksi_laundry t JOIN pelanggan p ON p.id_pelanggan = t.id_pelanggan "
                   + "ORDER BY t.tanggal_masuk DESC, t.id_transaksi DESC LIMIT ?";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new TransaksiRingkas(rs.getInt("id_transaksi"),
                            rs.getTimestamp("tanggal_masuk"), rs.getString("nama"),
                            rs.getString("status"), rs.getBigDecimal("total")));
                }
            }
        }
        return hasil;
    }

    /** Total pendapatan per tanggal untuk {@code hari} hari terakhir (termasuk hari ini). */
    public Map<LocalDate, BigDecimal> getPendapatanHarian(int hari) throws SQLException {
        Map<LocalDate, BigDecimal> hasil = new LinkedHashMap<>();
        String sql = "SELECT DATE(tanggal_masuk) AS tgl, COALESCE(SUM(total), 0) AS jumlah "
                   + "FROM transaksi_laundry "
                   + "WHERE tanggal_masuk >= CURDATE() - INTERVAL ? DAY "
                   + "GROUP BY DATE(tanggal_masuk)";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, hari - 1);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.put(rs.getDate("tgl").toLocalDate(), rs.getBigDecimal("jumlah"));
                }
            }
        }
        return hasil;
    }
}
