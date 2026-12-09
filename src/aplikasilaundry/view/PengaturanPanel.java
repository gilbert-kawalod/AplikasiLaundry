/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package aplikasilaundry.view;

import aplikasilaundry.controller.UserAktif;
import aplikasilaundry.model.PengaturanDAO;
import aplikasilaundry.model.PengaturanDAO.JenisSetting;
import aplikasilaundry.model.PengaturanDAO.UserSetting;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.HierarchyEvent;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author kawal
 */
public class PengaturanPanel extends javax.swing.JPanel {
    
    private final PengaturanDAO dao = new PengaturanDAO();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private final List<JenisSetting> dataJenis = new ArrayList<>();
    private final List<UserSetting> dataUsers = new ArrayList<>();
    private final DefaultTableModel modelJenis = modelTidakEditable(
            new Object[]{"ID", "Nama Jenis", "Harga/kg", "Status"});
    private final DefaultTableModel modelUsers = modelTidakEditable(
            new Object[]{"ID", "Username", "Nama Lengkap", "Role"});
    private final JTable tblJenis = new JTable(modelJenis);
    private final JTable tblUsers = new JTable(modelUsers);

    
    /**
     * Creates new form PengaturanPanel
     */
    public PengaturanPanel() {
        buildUI();
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                muatData();
            }
        });
    }
     private static DefaultTableModel modelTidakEditable(Object[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel tabJenis = new JPanel(new BorderLayout(6, 6));
        JPanel aksiJenis = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambahJenis = new JButton("Tambah Jenis");
        JButton btnUbahJenis = new JButton("Ubah Jenis");
        JButton btnToggleJenis = new JButton("Aktifkan/Nonaktifkan");
        JButton btnRefreshJenis = new JButton("Muat Ulang");
        aksiJenis.add(btnTambahJenis);
        aksiJenis.add(btnUbahJenis);
        aksiJenis.add(btnToggleJenis);
        aksiJenis.add(btnRefreshJenis);
        tabJenis.add(aksiJenis, BorderLayout.NORTH);
        tabJenis.add(new JScrollPane(tblJenis), BorderLayout.CENTER);
        tabJenis.add(new JLabel("Jenis nonaktif tidak muncul pada form transaksi; riwayat lama tetap tersimpan."),
                BorderLayout.SOUTH);
        btnTambahJenis.addActionListener(e -> simpanJenis(null));
        btnUbahJenis.addActionListener(e -> {
            JenisSetting jenis = jenisTerpilih();
            if (jenis != null) simpanJenis(jenis);
        });
        btnToggleJenis.addActionListener(e -> toggleJenis());
        btnRefreshJenis.addActionListener(e -> muatData());

        JPanel tabUsers = new JPanel(new BorderLayout(6, 6));
        JPanel aksiUsers = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambahUser = new JButton("Tambah Pengguna");
        JButton btnUbahUser = new JButton("Ubah Pengguna / Password");
        JButton btnRefreshUser = new JButton("Muat Ulang");
        aksiUsers.add(btnTambahUser);
        aksiUsers.add(btnUbahUser);
        aksiUsers.add(btnRefreshUser);
        tabUsers.add(aksiUsers, BorderLayout.NORTH);
        tabUsers.add(new JScrollPane(tblUsers), BorderLayout.CENTER);
        tabUsers.add(new JLabel("Gunakan akun KASIR untuk operasional harian dan ADMIN hanya untuk pengelola."),
                BorderLayout.SOUTH);
        btnTambahUser.addActionListener(e -> tambahUser());
        btnUbahUser.addActionListener(e -> ubahUser());
        btnRefreshUser.addActionListener(e -> muatData());

        javax.swing.JTabbedPane tabs = new javax.swing.JTabbedPane();
        tabs.addTab("Jenis Cucian", tabJenis);
        tabs.addTab("Pengguna", tabUsers);
        add(tabs, BorderLayout.CENTER);
    }

    private boolean adminDiizinkan() {
        aplikasilaundry.model.User user = UserAktif.dari(this);
        if (user != null && "ADMIN".equals(user.getRole())) return true;
        JOptionPane.showMessageDialog(this, "Hanya ADMIN yang dapat membuka pengaturan.",
                "Akses ditolak", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    private void muatData() {
        if (!adminDiizinkan()) return;
        try {
            dataJenis.clear();
            dataJenis.addAll(dao.getJenis());
            modelJenis.setRowCount(0);
            for (JenisSetting jenis : dataJenis) {
                modelJenis.addRow(new Object[]{jenis.getId(), jenis.getNama(),
                    rupiah.format(jenis.getHargaPerKg()), jenis.isAktif() ? "Aktif" : "Nonaktif"});
            }
            dataUsers.clear();
            dataUsers.addAll(dao.getUsers());
            modelUsers.setRowCount(0);
            for (UserSetting user : dataUsers) {
                modelUsers.addRow(new Object[]{user.getId(), user.getUsername(),
                    user.getNamaLengkap(), user.getRole()});
            }
        } catch (Exception ex) {
            tampilError("Gagal memuat pengaturan", ex);
        }
    }

    private JenisSetting jenisTerpilih() {
        int row = tblJenis.getSelectedRow();
        if (row < 0 || row >= dataJenis.size()) {
            JOptionPane.showMessageDialog(this, "Pilih jenis cucian pada tabel terlebih dahulu.");
            return null;
        }
        return dataJenis.get(row);
    }

    private void simpanJenis(JenisSetting jenis) {
        if (!adminDiizinkan()) return;
        JTextField nama = new JTextField(jenis == null ? "" : jenis.getNama(), 18);
        JTextField harga = new JTextField(jenis == null ? "" : jenis.getHargaPerKg().toPlainString(), 12);
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Nama jenis cucian"));
        form.add(nama);
        form.add(new JLabel("Harga per kg (gunakan titik untuk desimal)"));
        form.add(harga);
        int pilih = JOptionPane.showConfirmDialog(this, form,
                jenis == null ? "Tambah Jenis Cucian" : "Ubah Jenis Cucian",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilih != JOptionPane.OK_OPTION) return;

        String namaValue = nama.getText().trim();
        if (namaValue.isEmpty() || namaValue.length() > 50) {
            JOptionPane.showMessageDialog(this, "Nama wajib diisi dan maksimal 50 karakter.");
            return;
        }
        final BigDecimal hargaValue;
        try {
            hargaValue = new BigDecimal(harga.getText().trim())
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            if (hargaValue.signum() <= 0 || hargaValue.precision() > 10) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga harus angka lebih dari 0, maksimal 10 digit.");
            return;
        }
        try {
            if (jenis == null) dao.tambahJenis(namaValue, hargaValue);
            else dao.ubahJenis(jenis.getId(), namaValue, hargaValue);
            muatData();
        } catch (Exception ex) {
            tampilError("Gagal menyimpan jenis cucian. Periksa kemungkinan nama sudah digunakan.", ex);
        }
    }

    private void toggleJenis() {
        if (!adminDiizinkan()) return;
        JenisSetting jenis = jenisTerpilih();
        if (jenis == null) return;
        try {
            dao.setJenisAktif(jenis.getId(), !jenis.isAktif());
            muatData();
        } catch (Exception ex) {
            tampilError("Gagal mengubah status jenis cucian", ex);
        }
    }

    private UserSetting userTerpilih() {
        int row = tblUsers.getSelectedRow();
        if (row < 0 || row >= dataUsers.size()) {
            JOptionPane.showMessageDialog(this, "Pilih pengguna pada tabel terlebih dahulu.");
            return null;
        }
        return dataUsers.get(row);
    }

    private void tambahUser() {
        if (!adminDiizinkan()) return;
        JTextField username = new JTextField(18);
        JTextField nama = new JTextField(18);
        JPasswordField password = new JPasswordField(18);
        JComboBox<String> role = new JComboBox<>(new String[]{"KASIR", "ADMIN"});
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Username (maksimal 30 karakter)"));
        form.add(username);
        form.add(new JLabel("Nama lengkap"));
        form.add(nama);
        form.add(new JLabel("Password (minimal 8 karakter)"));
        form.add(password);
        form.add(new JLabel("Role"));
        form.add(role);
        int pilih = JOptionPane.showConfirmDialog(this, form, "Tambah Pengguna",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilih != JOptionPane.OK_OPTION) return;

        String usernameValue = username.getText().trim();
        String namaValue = nama.getText().trim();
        String passwordValue = new String(password.getPassword());
        if (usernameValue.isEmpty() || usernameValue.length() > 30
                || namaValue.isEmpty() || namaValue.length() > 100) {
            JOptionPane.showMessageDialog(this, "Username dan nama wajib diisi. Periksa batas panjangnya.");
            return;
        }
        if (passwordValue.length() < 8) {
            JOptionPane.showMessageDialog(this, "Password harus minimal 8 karakter.");
            return;
        }
        try {
            dao.tambahUser(usernameValue, namaValue, passwordValue, (String) role.getSelectedItem());
            muatData();
        } catch (Exception ex) {
            tampilError("Gagal membuat pengguna. Username mungkin sudah digunakan.", ex);
        }
    }

    private void ubahUser() {
        if (!adminDiizinkan()) return;
        UserSetting user = userTerpilih();
        if (user == null) return;
        JTextField nama = new JTextField(user.getNamaLengkap(), 18);
        JComboBox<String> role = new JComboBox<>(new String[]{"KASIR", "ADMIN"});
        role.setSelectedItem(user.getRole());
        JPasswordField password = new JPasswordField(18);
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Username: " + user.getUsername() + " (tidak dapat diubah)"));
        form.add(new JLabel("Nama lengkap"));
        form.add(nama);
        form.add(new JLabel("Role"));
        form.add(role);
        form.add(new JLabel("Password baru (kosongkan jika tidak diganti)"));
        form.add(password);
        int pilih = JOptionPane.showConfirmDialog(this, form, "Ubah Pengguna",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (pilih != JOptionPane.OK_OPTION) return;

        String namaValue = nama.getText().trim();
        String passwordValue = new String(password.getPassword());
        if (namaValue.isEmpty() || namaValue.length() > 100) {
            JOptionPane.showMessageDialog(this, "Nama wajib diisi dan maksimal 100 karakter.");
            return;
        }
        if (!passwordValue.isEmpty() && passwordValue.length() < 8) {
            JOptionPane.showMessageDialog(this, "Password baru harus minimal 8 karakter.");
            return;
        }
        try {
            dao.ubahUser(user.getId(), namaValue, (String) role.getSelectedItem(), passwordValue);
            muatData();
        } catch (Exception ex) {
            tampilError("Gagal memperbarui pengguna", ex);
        }
    }

    private void tampilError(String pesan, Exception ex) {
        JOptionPane.showMessageDialog(this, pesan + ": " + ex.getMessage(),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents



    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
