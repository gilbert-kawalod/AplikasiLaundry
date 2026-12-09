package aplikasilaundry.model;

import aplikasilaundry.config.Koneksi;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    public List<Pelanggan> getPelanggan() throws SQLException {
        List<Pelanggan> hasil = new ArrayList<>();
        String sql = "SELECT id_pelanggan, nama, no_hp FROM pelanggan ORDER BY nama";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Pelanggan(rs.getInt("id_pelanggan"),
                        rs.getString("nama"), rs.getString("no_hp")));
            }
        }
        return hasil;
    }

    public Pelanggan cariPelangganByNoHp(String noHp) throws SQLException {
        String sql = "SELECT id_pelanggan, nama, no_hp FROM pelanggan WHERE no_hp = ?";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noHp);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Pelanggan(rs.getInt("id_pelanggan"),
                        rs.getString("nama"), rs.getString("no_hp"));
            }
        }
    }

    public Pelanggan simpanPelanggan(String nama, String noHp, String alamat) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_hp, alamat) VALUES (?,?,?)";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, noHp);
            ps.setString(3, alamat);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID pelanggan baru tidak ditemukan.");
                }
                return new Pelanggan(keys.getInt(1), nama, noHp);
            }
        }
    }

    public List<JenisCucian> getJenisAktif() throws SQLException {
        List<JenisCucian> hasil = new ArrayList<>();
        String sql = "SELECT id_jenis, nama_jenis, harga_per_kg FROM jenis_cucian "
                   + "WHERE aktif = TRUE ORDER BY nama_jenis";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new JenisCucian(rs.getInt("id_jenis"),
                        rs.getString("nama_jenis"), rs.getBigDecimal("harga_per_kg")));
            }
        }
        return hasil;
    }

    /**
     * Jumlah transaksi seorang pelanggan dalam periode tertentu.
     *
     * @param dari   tanggal awal periode (inklusif)
     * @param sampai tanggal akhir periode (eksklusif), mis. tanggal 1 bulan berikutnya
     */
    public int hitungTransaksi(int idPelanggan, LocalDate dari, LocalDate sampai) throws SQLException {
        String sql = "SELECT COUNT(*) FROM transaksi_laundry "
                   + "WHERE id_pelanggan = ? AND tanggal_masuk >= ? AND tanggal_masuk < ?";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPelanggan);
            ps.setDate(2, Date.valueOf(dari));
            ps.setDate(3, Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Menyimpan transaksi + detailnya dalam satu transaksi database. Mengembalikan id baru. */
    public int simpan(int idPelanggan, int idUser, List<ItemCucian> items,
                      BigDecimal subtotal, int persenDiskon, BigDecimal total) throws SQLException {
        try (Connection c = Koneksi.getKoneksi()) {
            c.setAutoCommit(false);
            try {
                int idTransaksi;
                String sqlHeader = "INSERT INTO transaksi_laundry "
                        + "(id_pelanggan, id_user, subtotal, persen_diskon, total) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idPelanggan);
                    ps.setInt(2, idUser);
                    ps.setBigDecimal(3, subtotal);
                    ps.setInt(4, persenDiskon);
                    ps.setBigDecimal(5, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idTransaksi = keys.getInt(1);
                    }
                }

                String sqlDetail = "INSERT INTO detail_transaksi "
                        + "(id_transaksi, id_jenis, berat_kg, harga_per_kg, subtotal) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
                    for (ItemCucian item : items) {
                        ps.setInt(1, idTransaksi);
                        ps.setInt(2, item.getJenis().getId());
                        ps.setBigDecimal(3, item.getBeratKg());
                        ps.setBigDecimal(4, item.getJenis().getHargaPerKg());
                        ps.setBigDecimal(5, item.getSubtotal());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                c.commit();
                return idTransaksi;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public List<TransaksiRingkas> getRiwayat(int limit) throws SQLException {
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

    public void ubahStatus(int idTransaksi, String statusBaru) throws SQLException {
        String sql = "UPDATE transaksi_laundry SET status = ? WHERE id_transaksi = ?";
        try (Connection c = Koneksi.getKoneksi();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idTransaksi);
            ps.executeUpdate();
        }
    }
}
