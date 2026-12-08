package aplikasilaundry.model;

import java.math.BigDecimal;

public class JenisCucian {
    private final int id;
    private final String nama;
    private final BigDecimal hargaPerKg;

    public JenisCucian(int id, String nama, BigDecimal hargaPerKg) {
        this.id = id;
        this.nama = nama;
        this.hargaPerKg = hargaPerKg;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public BigDecimal getHargaPerKg() {
        return hargaPerKg;
    }
}
