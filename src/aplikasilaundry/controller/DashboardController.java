package aplikasilaundry.controller;

import aplikasilaundry.model.DashboardDAO;
import aplikasilaundry.model.User;
import aplikasilaundry.view.DashboardPanel;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;

public class DashboardController {
    private static final int JUMLAH_HARI_GRAFIK = 7;
    private static final int JUMLAH_TRANSAKSI_TERBARU = 10;

    private final DashboardPanel view;
    private final DashboardDAO dao = new DashboardDAO();

    public DashboardController(DashboardPanel view) {
        this.view = view;
        view.addTampilListener(this::refresh); // dimuat setiap dashboard tampil
        view.addRefreshListener(e -> refresh());
    }

    /** Pendapatan hanya untuk ADMIN; user tidak dikenal diperlakukan sebagai non-admin. */
    private boolean isAdmin() {
        User u = UserAktif.dari(view);
        return u != null && "ADMIN".equals(u.getRole());
    }

    public void refresh() {
        boolean admin = isAdmin();
        view.setAdmin(admin);
        try {
            view.setRingkasanHariIni(dao.getRingkasanHariIni());
            view.setJumlahPerStatus(dao.getJumlahPerStatus());
            view.setTransaksiTerbaru(dao.getTransaksiTerbaru(JUMLAH_TRANSAKSI_TERBARU));
            if (admin) {
                muatGrafik();
            }
        } catch (SQLException ex) {
            view.tampilError("Gagal memuat dashboard: " + ex.getMessage());
        }
    }

    private void muatGrafik() throws SQLException {
        Map<LocalDate, BigDecimal> dariDb = dao.getPendapatanHarian(JUMLAH_HARI_GRAFIK);
        List<LocalDate> tanggal = new ArrayList<>();
        List<BigDecimal> nilai = new ArrayList<>();
        LocalDate hariIni = LocalDate.now();
        for (int i = JUMLAH_HARI_GRAFIK - 1; i >= 0; i--) {
            LocalDate t = hariIni.minusDays(i);
            tanggal.add(t);
            nilai.add(dariDb.getOrDefault(t, BigDecimal.ZERO)); // hari kosong tampil 0
        }
        view.setGrafik(tanggal, nilai);
    }
}
