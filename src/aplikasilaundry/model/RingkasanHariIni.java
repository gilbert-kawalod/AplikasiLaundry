package aplikasilaundry.model;

import java.math.BigDecimal;

public class RingkasanHariIni {
    private final int jumlahTransaksi;
    private final BigDecimal pendapatan;

    public RingkasanHariIni(int jumlahTransaksi, BigDecimal pendapatan) {
        this.jumlahTransaksi = jumlahTransaksi;
        this.pendapatan = pendapatan;
    }

    public int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public BigDecimal getPendapatan() {
        return pendapatan;
    }
}
