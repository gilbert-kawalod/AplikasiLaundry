package aplikasilaundry.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** Data satu transaksi untuk ditampilkan di tabel (riwayat / transaksi terbaru). */
public class TransaksiRingkas {
    private final int id;
    private final Timestamp tanggalMasuk;
    private final String namaPelanggan;
    private final String status;
    private final BigDecimal total;

    public TransaksiRingkas(int id, Timestamp tanggalMasuk, String namaPelanggan,
                            String status, BigDecimal total) {
        this.id = id;
        this.tanggalMasuk = tanggalMasuk;
        this.namaPelanggan = namaPelanggan;
        this.status = status;
        this.total = total;
    }

    public int getId() {
        return id;
    }

    public Timestamp getTanggalMasuk() {
        return tanggalMasuk;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
