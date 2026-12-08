package aplikasilaundry.model;

import java.math.BigDecimal;

/** Satu baris di keranjang transaksi: jenis cucian + berat. */
public class ItemCucian {
    private final JenisCucian jenis;
    private final BigDecimal beratKg;

    public ItemCucian(JenisCucian jenis, BigDecimal beratKg) {
        this.jenis = jenis;
        this.beratKg = beratKg;
    }

    public JenisCucian getJenis() {
        return jenis;
    }

    public BigDecimal getBeratKg() {
        return beratKg;
    }

    public BigDecimal getSubtotal() {
        return jenis.getHargaPerKg().multiply(beratKg);
    }
}
