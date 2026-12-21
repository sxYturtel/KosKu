package com.kosku.tiket;

import com.kosku.auth.Penghuni;
import com.kosku.auth.UserManager;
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

// Semua method public synchronized karena di versi web bisa diakses banyak pengguna sekaligus.
public class TiketManager {
    private final List<Tiket> daftarTiket = new ArrayList<>();
    private final Path fileData;
    private final boolean useDatabase;
    private final UserManager userManager;

    // Mode web / produksi: tersimpan di database MySQL
    public TiketManager(UserManager userManager) {
        this.fileData = null;
        this.useDatabase = true;
        this.userManager = userManager;
        muat();
    }

    // Mode file CSV (untuk uji console tanpa MySQL)
    public TiketManager(String pathFile, UserManager userManager) {
        this.fileData = Paths.get(pathFile);
        this.useDatabase = false;
        this.userManager = userManager;
        muat();
    }

    // melempar IllegalArgumentException kalau tiket kosong atau ID-nya sudah dipakai
    public synchronized void buatTiket(Tiket t) {
        if (t == null) {
            throw new IllegalArgumentException("Tiket tidak boleh null");
        }
        if (cariById(t.getIdTiket()) != null) {
            throw new IllegalArgumentException("ID tiket sudah dipakai: " + t.getIdTiket());
        }
        if (!t.getPengaju().isAktif()) {
            throw new IllegalArgumentException("Penghuni sudah tidak aktif, tidak bisa membuat tiket");
        }
        daftarTiket.add(t);
        if (useDatabase) {
            upsertTiketDb(t);
        } else {
            simpan();
        }
    }

    // riwayat tiket satu penghuni, terbaru di atas
    public synchronized List<Tiket> getTiketByPenghuni(Penghuni p) {
        List<Tiket> hasil = new ArrayList<>();
        if (p == null) return hasil;
        for (Tiket t : daftarTiket) {
            if (t.getPengaju().getIdUser().equals(p.getIdUser())) {
                hasil.add(t);
            }
        }
        urutkanTerbaru(hasil);
        return hasil;
    }

    // filter untuk halaman admin; status null berarti semua status
    public synchronized List<Tiket> getTiketByStatus(StatusTiket s) {
        List<Tiket> hasil = new ArrayList<>();
        for (Tiket t : daftarTiket) {
            if (s == null || t.getStatus() == s) {
                hasil.add(t);
            }
        }
        urutkanTerbaru(hasil);
        return hasil;
    }

    // return false kalau tiket tidak ada atau perubahan status tidak sesuai alur
    public synchronized boolean ubahStatus(String id, StatusTiket s) {
        Tiket t = cariById(id);
        if (t == null || !t.getStatus().bolehBerubahKe(s)) {
            return false;
        }
        t.updateStatus(s);
        if (useDatabase) {
            upsertTiketDb(t);
        } else {
            simpan();
        }
        return true;
    }

    // jalankan aturan proses sesuai jenis tiket (polymorphism), return keterangan hasilnya
    public synchronized String prosesTiket(String id) {
        Tiket t = cariById(id);
        if (t == null) {
            return "Tiket " + id + " tidak ditemukan";
        }
        String hasil = t.prosesTiket();
        if (useDatabase) {
            upsertTiketDb(t);
        } else {
            simpan();
        }
        return hasil;
    }

    public synchronized Tiket cariById(String id) {
        if (id == null) return null;
        for (Tiket t : daftarTiket) {
            if (t.getIdTiket().equalsIgnoreCase(id)) {
                return t;
            }
        }
        return null;
    }

    public synchronized List<Tiket> getSemuaTiket() {
        return getTiketByStatus(null);
    }

    public synchronized String buatIdTiket() {
        int maks = 0;
        for (Tiket t : daftarTiket) {
            try {
                maks = Math.max(maks, Integer.parseInt(t.getIdTiket().substring(1)));
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                // abaikan id yang formatnya beda
            }
        }
        return String.format("T%03d", maks + 1);
    }

    public synchronized void simpan() {
        if (useDatabase) {
            for (Tiket t : daftarTiket) {
                upsertTiketDb(t);
            }
            return;
        }
        List<String> baris = new ArrayList<>();
        for (Tiket t : daftarTiket) {
            baris.add(t.toCsv());
        }
        try {
            if (fileData.getParent() != null) {
                Files.createDirectories(fileData.getParent());
            }
            Files.write(fileData, baris);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data tiket: " + e.getMessage());
        }
    }

    private void muat() {
        if (useDatabase) {
            muatDariDb();
            return;
        }
        if (!Files.exists(fileData)) {
            return;
        }
        try {
            for (String baris : Files.readAllLines(fileData)) {
                if (baris.isBlank()) continue;
                try {
                    Tiket t = parseBaris(baris);
                    if (t != null) {
                        daftarTiket.add(t);
                    }
                } catch (RuntimeException e) {
                    System.err.println("Baris tiket dilewati (format salah): " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca data tiket: " + e.getMessage());
        }
    }

    private void muatDariDb() {
        String sql = "SELECT id_tiket, jenis, id_penghuni, deskripsi, tanggal_buat, status, "
                + "lokasi, tingkat_kerusakan, jenis_layanan, biaya, jadwal FROM tiket ORDER BY id_tiket";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Penghuni pengaju = cariPenghuni(rs.getString("id_penghuni"));
                if (pengaju == null) continue;
                String id = rs.getString("id_tiket");
                String jenis = rs.getString("jenis");
                String deskripsi = rs.getString("deskripsi");
                LocalDate tanggal = rs.getDate("tanggal_buat").toLocalDate();
                StatusTiket status = StatusTiket.valueOf(rs.getString("status"));
                if ("KOMPLAIN".equals(jenis)) {
                    daftarTiket.add(new KomplainKerusakan(id, pengaju, deskripsi, tanggal, status,
                            rs.getString("lokasi"), rs.getInt("tingkat_kerusakan")));
                } else if ("LAYANAN".equals(jenis)) {
                    Date jadwal = rs.getDate("jadwal");
                    daftarTiket.add(new PermintaanLayanan(id, pengaju, deskripsi, tanggal, status,
                            rs.getString("jenis_layanan"), rs.getDouble("biaya"),
                            jadwal != null ? jadwal.toLocalDate() : tanggal));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca tabel tiket dari MySQL", e);
        }
    }

    private void upsertTiketDb(Tiket t) {
        String sql = """
                INSERT INTO tiket (id_tiket, jenis, id_penghuni, deskripsi, tanggal_buat, status, lokasi, tingkat_kerusakan, jenis_layanan, biaya, jadwal)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                  deskripsi = VALUES(deskripsi),
                  status = VALUES(status),
                  lokasi = VALUES(lokasi),
                  tingkat_kerusakan = VALUES(tingkat_kerusakan),
                  jenis_layanan = VALUES(jenis_layanan),
                  biaya = VALUES(biaya),
                  jadwal = VALUES(jadwal)
                """;
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getIdTiket());
            ps.setString(3, t.getPengaju().getIdUser());
            ps.setString(4, t.getDeskripsi());
            ps.setDate(5, Date.valueOf(t.getTanggalBuat()));
            ps.setString(6, t.getStatus().name());
            if (t instanceof KomplainKerusakan kk) {
                ps.setString(2, "KOMPLAIN");
                ps.setString(7, kk.getLokasi());
                ps.setInt(8, kk.getTingkatKerusakan());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.DECIMAL);
                ps.setNull(11, Types.DATE);
            } else if (t instanceof PermintaanLayanan pl) {
                ps.setString(2, "LAYANAN");
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setString(9, pl.getJenisLayanan());
                ps.setDouble(10, pl.getBiaya());
                ps.setDate(11, Date.valueOf(pl.getJadwal()));
            } else {
                ps.setString(2, "LAINNYA");
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.DECIMAL);
                ps.setNull(11, Types.DATE);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan tiket ke MySQL: " + t.getIdTiket(), e);
        }
    }

    // format: JENIS,id,idPenghuni,deskripsi,tanggalBuat,status,(data khusus jenis)
    private Tiket parseBaris(String baris) {
        String[] k = baris.split(",", -1);
        Penghuni pengaju = cariPenghuni(k[2]);
        if (pengaju == null) {
            return null; // penghuninya sudah dihapus
        }
        String deskripsi = Tiket.dekode(k[3]);
        LocalDate tanggal = LocalDate.parse(k[4]);
        StatusTiket status = StatusTiket.valueOf(k[5]);
        if (k[0].equals("KOMPLAIN")) {
            return new KomplainKerusakan(k[1], pengaju, deskripsi, tanggal, status,
                    Tiket.dekode(k[6]), Integer.parseInt(k[7]));
        } else if (k[0].equals("LAYANAN")) {
            return new PermintaanLayanan(k[1], pengaju, deskripsi, tanggal, status,
                    Tiket.dekode(k[6]), Double.parseDouble(k[7]), LocalDate.parse(k[8]));
        }
        return null;
    }

    private Penghuni cariPenghuni(String idUser) {
        for (Penghuni p : userManager.getSemuaPenghuni()) {
            if (p.getIdUser().equals(idUser)) {
                return p;
            }
        }
        return null;
    }

    private static void urutkanTerbaru(List<Tiket> list) {
        // sort stabil: tiket dengan tanggal sama tetap berurutan sesuai waktu pembuatan
        list.sort((a, b) -> b.getTanggalBuat().compareTo(a.getTanggalBuat()));
    }
}
