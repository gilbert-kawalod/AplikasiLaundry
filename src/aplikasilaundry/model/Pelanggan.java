package aplikasilaundry.model;

public class Pelanggan {
    private final int id;
    private final String nama;
    private final String noHp;

    public Pelanggan(int id, String nama, String noHp) {
        this.id = id;
        this.nama = nama;
        this.noHp = noHp;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getNoHp() {
        return noHp;
    }
}
