package com.kosku.laporan;

import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.auth.UserManager;
import com.kosku.db.Koneksi;
import com.kosku.tagihan.TagihanManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Mengelola semua notifikasi. Mode web menyimpan ke tabel MySQL (notifikasi);
 * mode file CSV dipakai untuk uji console. Method synchronized untuk akses multi-user web.
 */
public class NotifikasiManager {
    private final Path fileData;
    private final boolean useDatabase;
    private final List<Notifikasi> daftar = new ArrayList<>();
    private int counterId = 0;

    // Mode web / produksi: tersimpan di database MySQL
    public NotifikasiManager() {
        this.fileData = null;
        this.useDatabase = true;
        muatDariDb();
    }

    // Mode file CSV (untuk uji console tanpa MySQL)
    public NotifikasiManager(Path fileData) throws IOException {
        this.fileData = fileData;
        this.useDatabase = false;
        muat();
    }

    // ---------- Kirim ----------

    /** Pengumuman dari admin ke semua penghuni. Mengembalikan jumlah notifikasi terkirim. */
    public synchronized int kirimPengumuman(String judul, String pesan, List<String> semuaIdPenghuni) throws IOException {
        if (judul == null || judul.isBlank() || pesan == null || pesan.isBlank()) {
            throw new IllegalArgumentException("Judul dan isi pengumuman wajib diisi.");
        }
        LocalDateTime sekarang = LocalDateTime.now();
        List<Notifikasi> baru = new ArrayList<>();
        for (String idPenghuni : semuaIdPenghuni) {
            Notifikasi n = new Notifikasi(idBaru(), idPenghuni, JenisNotifikasi.PENGUMUMAN,
                    judul.trim(), pesan.trim(), sekarang, false);
            daftar.add(n);
            baru.add(n);
        }
        if (useDatabase) {
            for (Notifikasi n : baru) upsertNotifDb(n);
        } else {
            simpan();
        }
        return semuaIdPenghuni.size();
    }

    /**
     * Pengingat untuk semua tagihan yang belum lunas. Penghuni yang sudah menerima pengingat
     * dengan judul sama hari ini dilewati agar tidak dobel. Mengembalikan jumlah pengingat terkirim.
     */
    public synchronized int kirimPengingatTagihan(List<? extends DataTagihan> daftarTagihan) throws IOException {
        int terkirim = 0;
        LocalDateTime sekarang = LocalDateTime.now();
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));
        List<Notifikasi> baru = new ArrayList<>();
        for (DataTagihan t : daftarTagihan) {
            if (t.isLunas()) continue;
            String judul = "Tagihan jatuh tempo " + t.getJatuhTempo();
            if (sudahAdaHariIni(t.getIdPenghuni(), judul)) continue;
            String pesan = "Halo " + t.getNamaPenghuni() + ", tagihan kos sebesar Rp" + nf.format(t.getTotal())
                    + " jatuh tempo pada " + t.getJatuhTempo() + ". Mohon segera lakukan pembayaran.";
            Notifikasi n = new Notifikasi(idBaru(), t.getIdPenghuni(), JenisNotifikasi.PENGINGAT_TAGIHAN,
                    judul, pesan, sekarang, false);
            daftar.add(n);
            baru.add(n);
            terkirim++;
        }
        if (terkirim > 0) {
            if (useDatabase) {
                for (Notifikasi n : baru) upsertNotifDb(n);
            } else {
                simpan();
            }
        }
        return terkirim;
    }

    // ---------- Baca (sisi penghuni) ----------

    /** Notifikasi milik satu penghuni, terbaru di atas. */
    public synchronized List<Notifikasi> getNotifikasiPenghuni(String idPenghuni) {
        return daftar.stream()
                .filter(n -> n.getIdPenghuni().equals(idPenghuni))
                .sorted(Comparator.comparing(Notifikasi::getWaktu).reversed())
                .toList();
    }

    public synchronized int hitungBelumDibaca(String idPenghuni) {
        return (int) daftar.stream()
                .filter(n -> n.getIdPenghuni().equals(idPenghuni) && !n.isSudahDibaca())
                .count();
    }

    /** Menandai satu notifikasi sudah dibaca; hanya berhasil jika milik penghuni tersebut. */
    public synchronized boolean tandaiDibaca(String idNotifikasi, String idPenghuni) throws IOException {
        for (Notifikasi n : daftar) {
            if (n.getId().equals(idNotifikasi) && n.getIdPenghuni().equals(idPenghuni)) {
                if (!n.isSudahDibaca()) {
                    n.tandaiDibaca();
                    if (useDatabase) {
                        upsertNotifDb(n);
                    } else {
                        simpan();
                    }
                }
                return true;
            }
        }
        return false;
    }

    public synchronized int tandaiSemuaDibaca(String idPenghuni) throws IOException {
        int ubah = 0;
        for (Notifikasi n : daftar) {
            if (n.getIdPenghuni().equals(idPenghuni) && !n.isSudahDibaca()) {
                n.tandaiDibaca();
                if (useDatabase) {
                    upsertNotifDb(n);
                }
                ubah++;
            }
        }
        if (ubah > 0 && !useDatabase) simpan();
        return ubah;
    }

    // ---------- Method sesuai class diagram (proposal 4.5) ----------

    /** Notifikasi personal ke satu penghuni. */
    public synchronized void kirimNotifikasi(User u, String pesan) throws IOException {
        if (u == null || pesan == null || pesan.isBlank()) {
            throw new IllegalArgumentException("Penerima dan isi notifikasi wajib diisi.");
        }
        Notifikasi n = new Notifikasi(idBaru(), u.getIdUser(), JenisNotifikasi.INFO,
                "Info", pesan.trim(), LocalDateTime.now(), false);
        daftar.add(n);
        if (useDatabase) {
            upsertNotifDb(n);
        } else {
            simpan();
        }
    }

    /** Pengingat untuk semua tagihan yang belum lunas, diambil langsung dari TagihanManager. */
    public synchronized int kirimPengingatTagihan(TagihanManager tm) throws IOException {
        return kirimPengingatTagihan(tm.getTunggakan());
    }

    /** Pengumuman ke semua penghuni aktif. */
    public synchronized int broadcast(String pesan, UserManager um) throws IOException {
        List<String> idAktif = um.getSemuaPenghuni().stream()
                .filter(Penghuni::isAktif).map(Penghuni::getIdUser).toList();
        return kirimPengumuman("Pengumuman", pesan, idAktif);
    }

    public synchronized List<Notifikasi> getNotifikasi(User u) {
        return getNotifikasiPenghuni(u.getIdUser());
    }

    public synchronized int getBelumDibaca(User u) {
        return hitungBelumDibaca(u.getIdUser());
    }

    // ---------- Internal ----------

    private boolean sudahAdaHariIni(String idPenghuni, String judul) {
        LocalDate hariIni = LocalDate.now();
        return daftar.stream().anyMatch(n -> n.getIdPenghuni().equals(idPenghuni)
                && n.getJenis() == JenisNotifikasi.PENGINGAT_TAGIHAN
                && n.getJudul().equals(judul)
                && n.getWaktu().toLocalDate().equals(hariIni));
    }

    private String idBaru() {
        return "N" + String.format("%04d", ++counterId);
    }

    private void muatDariDb() {
        String sql = "SELECT id_notif, id_user, jenis, judul, pesan, waktu, sudah_dibaca "
                + "FROM notifikasi ORDER BY id_notif";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id_notif");
                Timestamp ts = rs.getTimestamp("waktu");
                daftar.add(new Notifikasi(
                        id, rs.getString("id_user"),
                        JenisNotifikasi.valueOf(rs.getString("jenis")),
                        rs.getString("judul"), rs.getString("pesan"),
                        ts != null ? ts.toLocalDateTime() : LocalDateTime.now(),
                        rs.getBoolean("sudah_dibaca")));
                try {
                    counterId = Math.max(counterId, Integer.parseInt(id.substring(1)));
                } catch (NumberFormatException | StringIndexOutOfBoundsException ignored) {}
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca tabel notifikasi dari MySQL", e);
        }
    }

    private void upsertNotifDb(Notifikasi n) {
        String sql = """
                INSERT INTO notifikasi (id_notif, id_user, jenis, judul, pesan, waktu, sudah_dibaca)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                  sudah_dibaca = VALUES(sudah_dibaca)
                """;
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, n.getId());
            ps.setString(2, n.getIdPenghuni());
            ps.setString(3, n.getJenis().name());
            ps.setString(4, n.getJudul());
            ps.setString(5, n.getPesan());
            ps.setTimestamp(6, Timestamp.valueOf(n.getWaktu()));
            ps.setBoolean(7, n.isSudahDibaca());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan notifikasi ke MySQL: " + n.getId(), e);
        }
    }

    private void simpan() throws IOException {
        if (fileData.getParent() != null) Files.createDirectories(fileData.getParent());
        List<String> baris = new ArrayList<>();
        baris.add("id,idPenghuni,jenis,judul,pesan,waktu,dibaca");
        for (Notifikasi n : daftar) {
            baris.add(String.join(",", kolom(n.getId()), kolom(n.getIdPenghuni()), kolom(n.getJenis().name()),
                    kolom(n.getJudul()), kolom(n.getPesan()), kolom(n.getWaktu().toString()),
                    kolom(String.valueOf(n.isSudahDibaca()))));
        }
        Files.write(fileData, baris, StandardCharsets.UTF_8);
    }

    private void muat() throws IOException {
        if (!Files.exists(fileData)) return;
        List<String> baris = Files.readAllLines(fileData, StandardCharsets.UTF_8);
        for (int i = 1; i < baris.size(); i++) {          // baris 0 = header
            if (baris.get(i).isBlank()) continue;
            List<String> f = parseBaris(baris.get(i));
            if (f.size() < 7) continue;                     // lewati baris rusak
            daftar.add(new Notifikasi(f.get(0), f.get(1), JenisNotifikasi.valueOf(f.get(2)), f.get(3),
                    f.get(4).replace("\\n", "\n"), LocalDateTime.parse(f.get(5)), Boolean.parseBoolean(f.get(6))));
            counterId = Math.max(counterId, Integer.parseInt(f.get(0).substring(1)));
        }
    }

    /** Membungkus nilai dengan tanda kutip; newline disimpan sebagai \n agar satu notifikasi = satu baris. */
    private static String kolom(String nilai) {
        return "\"" + nilai.replace("\"", "\"\"").replace("\r", "").replace("\n", "\\n") + "\"";
    }

    private static List<String> parseBaris(String baris) {
        List<String> hasil = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean dalamKutip = false;
        for (int i = 0; i < baris.length(); i++) {
            char c = baris.charAt(i);
            if (dalamKutip) {
                if (c == '"' && i + 1 < baris.length() && baris.charAt(i + 1) == '"') { cur.append('"'); i++; }
                else if (c == '"') dalamKutip = false;
                else cur.append(c);
            } else if (c == '"') dalamKutip = true;
            else if (c == ',') { hasil.add(cur.toString()); cur.setLength(0); }
            else cur.append(c);
        }
        hasil.add(cur.toString());
        return hasil;
    }
}
