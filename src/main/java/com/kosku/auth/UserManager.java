package com.kosku.auth;

import com.kosku.db.Koneksi;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private final List<User> daftarUser = new ArrayList<>();
    private final Path fileData;
    private final boolean useDatabase;

    // Mode web / produksi: tersimpan di database MySQL
    public UserManager() {
        this.fileData = null;
        this.useDatabase = true;
        muat();
    }

    // Mode file CSV (untuk uji console tanpa MySQL)
    public UserManager(String pathFile) {
        this.fileData = Paths.get(pathFile);
        this.useDatabase = false;
        muat();
    }

    // return user kalau username dan password benar, null kalau salah
    public synchronized User autentikasi(String username, String password) {
        for (User u : daftarUser) {
            if (u.login(username, password)) {
                return u;
            }
        }
        return null;
    }

    public synchronized boolean registrasiPenghuni(Penghuni p) {
        if (p == null || cariUsername(p.getUsername()) != null) {
            return false;
        }
        daftarUser.add(p);
        if (useDatabase) {
            upsertUserDb(p);
        } else {
            simpan();
        }
        return true;
    }

    public synchronized boolean hapusPenghuni(String id) {
        boolean terhapus = daftarUser.removeIf(
                u -> u instanceof Penghuni && u.getIdUser().equals(id));
        if (terhapus) {
            if (useDatabase) {
                hapusUserDb(id);
            } else {
                simpan();
            }
        }
        return terhapus;
    }

    public synchronized List<Penghuni> cariPenghuni(String keyword) {
        String kata = keyword == null ? "" : keyword.toLowerCase();
        List<Penghuni> hasil = new ArrayList<>();
        for (Penghuni p : getSemuaPenghuni()) {
            if (p.getNama().toLowerCase().contains(kata)
                    || p.getUsername().toLowerCase().contains(kata)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public synchronized List<Penghuni> getSemuaPenghuni() {
        List<Penghuni> hasil = new ArrayList<>();
        for (User u : daftarUser) {
            if (u instanceof Penghuni p) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public synchronized boolean ubahPassword(User user, String lama, String baru) {
        boolean berhasil = user.ubahPassword(lama, baru);
        if (berhasil) {
            if (useDatabase) {
                upsertUserDb(user);
            } else {
                simpan();
            }
        }
        return berhasil;
    }

    public synchronized String buatIdPenghuni() {
        int maks = 0;
        for (Penghuni p : getSemuaPenghuni()) {
            try {
                maks = Math.max(maks, Integer.parseInt(p.getIdUser().substring(1)));
            } catch (NumberFormatException e) {
                // abaikan id yang formatnya beda
            }
        }
        return String.format("P%03d", maks + 1);
    }

    // dipanggil setelah ada perubahan di objek, misalnya Penghuni.checkOut()
    public synchronized void simpan() {
        if (useDatabase) {
            for (User u : daftarUser) {
                upsertUserDb(u);
            }
            return;
        }
        List<String> baris = new ArrayList<>();
        for (User u : daftarUser) {
            baris.add(u.toCsv());
        }
        try {
            if (fileData.getParent() != null) {
                Files.createDirectories(fileData.getParent());
            }
            Files.write(fileData, baris);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data user: " + e.getMessage());
        }
    }

    private void muat() {
        if (useDatabase) {
            muatDariDb();
            if (daftarUser.isEmpty()) {
                Admin def = new Admin("A001", "Admin KosKu", "admin", "admin123",
                        "080000000000", "ADM-001");
                daftarUser.add(def);
                upsertUserDb(def);
            }
            return;
        }
        if (!Files.exists(fileData)) {
            daftarUser.add(new Admin("A001", "Admin KosKu", "admin", "admin123",
                    "080000000000", "ADM-001"));
            simpan();
            return;
        }
        try {
            for (String baris : Files.readAllLines(fileData)) {
                if (baris.isBlank()) continue;
                String[] k = baris.split(",", -1);
                if (k[0].equals("ADMIN")) {
                    daftarUser.add(new Admin(k[1], k[2], k[3], k[4], k[5], k[6]));
                } else if (k[0].equals("PENGHUNI")) {
                    LocalDate keluar = k[7].isEmpty() ? null : LocalDate.parse(k[7]);
                    daftarUser.add(new Penghuni(k[1], k[2], k[3], k[4], k[5],
                            LocalDate.parse(k[6]), keluar, Boolean.parseBoolean(k[8])));
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca data user: " + e.getMessage());
        }
    }

    private void muatDariDb() {
        String sql = "SELECT id_user, role, nama, username, password, no_hp, kode_admin, "
                + "tanggal_masuk, tanggal_keluar, durasi_bulan, status_aktif FROM users ORDER BY id_user";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String role = rs.getString("role");
                if ("ADMIN".equals(role)) {
                    daftarUser.add(new Admin(
                            rs.getString("id_user"), rs.getString("nama"),
                            rs.getString("username"), rs.getString("password"),
                            rs.getString("no_hp"), rs.getString("kode_admin")));
                } else if ("PENGHUNI".equals(role)) {
                    Date masuk = rs.getDate("tanggal_masuk");
                    Date keluar = rs.getDate("tanggal_keluar");
                    int durasi = rs.getInt("durasi_bulan");
                    if (durasi <= 0) durasi = 12;
                    daftarUser.add(new Penghuni(
                            rs.getString("id_user"), rs.getString("nama"),
                            rs.getString("username"), rs.getString("password"),
                            rs.getString("no_hp"),
                            masuk != null ? masuk.toLocalDate() : LocalDate.now(),
                            keluar != null ? keluar.toLocalDate() : null,
                            durasi,
                            rs.getBoolean("status_aktif")));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca tabel users dari MySQL", e);
        }
    }

    private void upsertUserDb(User u) {
        String sql = """
                INSERT INTO users (id_user, role, nama, username, password, no_hp, kode_admin, tanggal_masuk, tanggal_keluar, durasi_bulan, status_aktif)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                  nama = VALUES(nama),
                  username = VALUES(username),
                  password = VALUES(password),
                  no_hp = VALUES(no_hp),
                  kode_admin = VALUES(kode_admin),
                  tanggal_masuk = VALUES(tanggal_masuk),
                  tanggal_keluar = VALUES(tanggal_keluar),
                  durasi_bulan = VALUES(durasi_bulan),
                  status_aktif = VALUES(status_aktif)
                """;
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getIdUser());
            ps.setString(2, u.getRole());
            ps.setString(3, u.getNama());
            ps.setString(4, u.getUsername());
            ps.setString(5, u.getPassword());
            ps.setString(6, u.getNoHp());
            if (u instanceof Admin a) {
                ps.setString(7, a.getKodeAdmin());
                ps.setNull(8, Types.DATE);
                ps.setNull(9, Types.DATE);
                ps.setInt(10, 12);
                ps.setBoolean(11, true);
            } else if (u instanceof Penghuni p) {
                ps.setNull(7, Types.VARCHAR);
                ps.setDate(8, Date.valueOf(p.getTanggalMasuk()));
                if (p.getTanggalKeluar() != null) {
                    ps.setDate(9, Date.valueOf(p.getTanggalKeluar()));
                } else {
                    ps.setNull(9, Types.DATE);
                }
                ps.setInt(10, p.getDurasiBulan());
                ps.setBoolean(11, p.isAktif());
            } else {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.DATE);
                ps.setNull(9, Types.DATE);
                ps.setInt(10, 12);
                ps.setBoolean(11, true);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan user ke MySQL: " + u.getIdUser(), e);
        }
    }

    private void hapusUserDb(String idUser) {
        String sql = "DELETE FROM users WHERE id_user = ? AND role = 'PENGHUNI'";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idUser);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghapus user dari MySQL: " + idUser, e);
        }
    }

    public synchronized User cariById(String idUser) {
        for (User u : daftarUser) {
            if (u.getIdUser().equals(idUser)) {
                return u;
            }
        }
        return null;
    }

    private User cariUsername(String username) {
        for (User u : daftarUser) {
            if (u.getUsername().equals(username)) {
                return u;
            }
        }
        return null;
    }
}
