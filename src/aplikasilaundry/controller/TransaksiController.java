package aplikasilaundry.controller;

import aplikasilaundry.model.ItemCucian;
import aplikasilaundry.model.JenisCucian;
import aplikasilaundry.model.Pelanggan;
import aplikasilaundry.model.TransaksiDAO;
import aplikasilaundry.model.TransaksiRingkas;
import aplikasilaundry.model.User;
import aplikasilaundry.view.TransaksiPanel;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TransaksiController {
    // Program loyalitas: pelanggan yang sudah 5 kali transaksi dalam satu bulan kalender
    // mendapat diskon 30% pada transaksi di bulan berikutnya.
    private static final int MIN_TRX_DISKON = 5;
    private static final int PERSEN_DISKON = 30;
    private static final int BATAS_RIWAYAT = 100;
    private static final List<String> URUTAN_STATUS =
            Arrays.asList("DITERIMA", "DICUCI", "SELESAI", "DIAMBIL");

    private final TransaksiPanel view;
    private final TransaksiDAO dao = new TransaksiDAO();
    private final List<ItemCucian> keranjang = new ArrayList<>();

    public TransaksiController(TransaksiPanel view) {
        this.view = view;
        view.addTampilListener(this::muatSemua); // muat ulang master data setiap panel tampil
        view.addTambahListener(e -> tambahItem());
        view.addHapusListener(e -> hapusItem());
        view.addSimpanListener(e -> simpanTransaksi());
        view.addStatusListener(e -> ubahStatus());
        view.addRefreshListener(e -> muatRiwayat());
        view.addPelangganChangeListener(e -> hitungTotal());
        view.addPelangganBaruListener(e -> daftarPelangganBaru());
        view.addCariPelangganListener(e -> cariPelanggan());
    }

    // ---------------------------- Muat data ----------------------------

    private void muatSemua() {
        try {
            view.setDaftarPelanggan(dao.getPelanggan());
            view.setDaftarJenis(dao.getJenisAktif());
        } catch (SQLException ex) {
            view.tampilError("Gagal memuat data master: " + ex.getMessage());
        }
        muatRiwayat();
        hitungTotal();
    }

    private void muatRiwayat() {
        try {
            view.setRiwayat(dao.getRiwayat(BATAS_RIWAYAT));
        } catch (SQLException ex) {
            view.tampilError("Gagal memuat riwayat transaksi: " + ex.getMessage());
        }
    }

    private void daftarPelangganBaru() {
        String[] data = view.inputDataPelangganBaru();
        if (data == null) {
            return;
        }

        String nama = data[0].trim();
        String noHp = data[1].trim();
        String alamat = data[2].trim();
        if (nama.isEmpty() || noHp.isEmpty() || alamat.isEmpty()) {
            view.tampilPesan("Nama, nomor HP, dan alamat harus diisi.");
            return;
        }

        try {
            Pelanggan pelanggan = dao.cariPelangganByNoHp(noHp);
            if (pelanggan != null) {
                view.pilihPelanggan(pelanggan);
                view.tampilPesan("Nomor HP sudah terdaftar. Pelanggan tersebut dipilih.");
                return;
            }
            pelanggan = dao.simpanPelanggan(nama, noHp, alamat);
            view.tambahPelanggan(pelanggan);
            view.tampilPesan("Pelanggan berhasil didaftarkan.");
        } catch (SQLException ex) {
            view.tampilError("Gagal mendaftarkan pelanggan: " + ex.getMessage());
        }
    }

    private void cariPelanggan() {
        String noHp = view.getNoHpDicari().trim();
        if (noHp.isEmpty()) {
            view.tampilPesan("Masukkan nomor HP pelanggan.");
            return;
        }
        try {
            Pelanggan pelanggan = dao.cariPelangganByNoHp(noHp);
            if (pelanggan == null) {
                view.tampilPesan("Pelanggan tidak ditemukan. Daftarkan sebagai pelanggan baru.");
                return;
            }
            view.pilihPelanggan(pelanggan);
        } catch (SQLException ex) {
            view.tampilError("Gagal mencari pelanggan: " + ex.getMessage());
        }
    }

    // ---------------------------- Keranjang ----------------------------

    private void tambahItem() {
        JenisCucian jenis = view.getJenisDipilih();
        if (jenis == null) {
            view.tampilPesan("Pilih jenis cucian terlebih dahulu.");
            return;
        }
        BigDecimal berat = view.getBerat();
        if (berat.signum() <= 0) {
            view.tampilPesan("Berat harus lebih dari 0.");
            return;
        }
        keranjang.add(new ItemCucian(jenis, berat));
        view.setKeranjang(keranjang);
        hitungTotal();
    }

    private void hapusItem() {
        int idx = view.getIndeksKeranjangTerpilih();
        if (idx < 0 || idx >= keranjang.size()) {
            view.tampilPesan("Pilih item di keranjang yang ingin dihapus.");
            return;
        }
        keranjang.remove(idx);
        view.setKeranjang(keranjang);
        hitungTotal();
    }

    // ---------------------------- Hitung ----------------------------

    private BigDecimal hitungSubtotal() {
        BigDecimal sub = BigDecimal.ZERO;
        for (ItemCucian item : keranjang) {
            sub = sub.add(item.getSubtotal());
        }
        return sub;
    }

    /** 30% bila pelanggan punya minimal 5 transaksi di bulan kalender sebelumnya, selain itu 0. */
    private int hitungPersenDiskon(int idPelanggan) throws SQLException {
        YearMonth bulanLalu = YearMonth.now().minusMonths(1);
        LocalDate awal = bulanLalu.atDay(1);
        LocalDate awalBulanIni = bulanLalu.plusMonths(1).atDay(1);
        int jumlah = dao.hitungTransaksi(idPelanggan, awal, awalBulanIni);
        return jumlah >= MIN_TRX_DISKON ? PERSEN_DISKON : 0;
    }

    private BigDecimal hitungTotalAkhir(BigDecimal subtotal, int persen) {
        BigDecimal potongan = subtotal.multiply(BigDecimal.valueOf(persen))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return subtotal.subtract(potongan);
    }

    private void hitungTotal() {
        BigDecimal sub = hitungSubtotal();
        int persen = 0;
        Pelanggan p = view.getPelangganDipilih();
        if (p != null) {
            try {
                persen = hitungPersenDiskon(p.getId());
            } catch (SQLException ex) {
                persen = 0; // gagal cek diskon tidak boleh menghalangi tampilan
            }
        }
        view.setRingkasan(sub, persen, hitungTotalAkhir(sub, persen));
    }

    // ---------------------------- Simpan ----------------------------

    private void simpanTransaksi() {
        Pelanggan p = view.getPelangganDipilih();
        if (p == null) {
            view.tampilPesan("Pilih pelanggan terlebih dahulu.");
            return;
        }
        if (keranjang.isEmpty()) {
            view.tampilPesan("Keranjang masih kosong.");
            return;
        }
        User u = UserAktif.dari(view);
        if (u == null) {
            view.tampilPesan("User yang login tidak terdeteksi. Silakan login ulang.");
            return;
        }
        try {
            int persen = hitungPersenDiskon(p.getId());
            BigDecimal subtotal = hitungSubtotal();
            BigDecimal total = hitungTotalAkhir(subtotal, persen);
            int idBaru = dao.simpan(p.getId(), u.getId(), keranjang, subtotal, persen, total);

            keranjang.clear();
            view.setKeranjang(keranjang);
            hitungTotal();
            muatRiwayat();
            view.tampilTransaksiTersimpan(idBaru, total);
        } catch (SQLException ex) {
            view.tampilError("Gagal menyimpan transaksi: " + ex.getMessage());
        }
    }

    // ---------------------------- Status ----------------------------

    private void ubahStatus() {
        TransaksiRingkas t = view.getRiwayatTerpilih();
        if (t == null) {
            view.tampilPesan("Pilih transaksi di riwayat terlebih dahulu.");
            return;
        }
        int idx = URUTAN_STATUS.indexOf(t.getStatus());
        if (idx < 0 || idx == URUTAN_STATUS.size() - 1) {
            view.tampilPesan("Transaksi ini sudah berstatus " + t.getStatus() + ".");
            return;
        }
        try {
            dao.ubahStatus(t.getId(), URUTAN_STATUS.get(idx + 1));
            muatRiwayat();
        } catch (SQLException ex) {
            view.tampilError("Gagal mengubah status: " + ex.getMessage());
        }
    }
}
