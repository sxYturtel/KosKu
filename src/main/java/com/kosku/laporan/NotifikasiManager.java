package com.kosku.laporan;

import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.auth.UserManager;
import com.kosku.tagihan.TagihanManager;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Mengelola semua notifikasi. Hanya class ini yang membaca/menulis file notifikasi (CSV),
 * supaya data tetap konsisten saat diakses banyak pengguna. Method dibuat synchronized
 * karena beberapa request web dapat berjalan bersamaan.
 */
public class NotifikasiManager {
    private final Path fileData;
    private final List<Notifikasi> daftar = new ArrayList<>();
    private int counterId = 0;

    public NotifikasiManager(Path fileData) throws IOException {
        this.fileData = fileData;
        muat();
    }

    // ---------- Kirim ----------

    /** Pengumuman dari admin ke semua penghuni. Mengembalikan jumlah notifikasi terkirim. */
    public synchronized int kirimPengumuman(String judul, String pesan, List<String> semuaIdPenghuni) throws IOException {
        if (judul == null || judul.isBlank() || pesan == null || pesan.isBlank()) {
            throw new IllegalArgumentException("Judul dan isi pengumuman wajib diisi.");
        }
        LocalDateTime sekarang = LocalDateTime.now();
        for (String idPenghuni : semuaIdPenghuni) {
            daftar.add(new Notifikasi(idBaru(), idPenghuni, JenisNotifikasi.PENGUMUMAN,
                    judul.trim(), pesan.trim(), sekarang, false));
        }
        simpan();
        return semuaIdPenghuni.size();
    }

    /**
     * Pengingat untuk semua tagihan yang belum lunas. Penghuni yang sudah menerima pengingat
     * dengan judul sama hari ini dilewati agar tidak dobel. Mengembalikan jumlah pengingat terkirim.
     */
    public synchronized int kirimPengingatTagihan(List<? extends DataTagihan> daftarTagihan) throws IOException {
        int terkirim = 0;
        LocalDateTime sekarang = LocalDateTime.now();
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        for (DataTagihan t : daftarTagihan) {
            if (t.isLunas()) continue;
            String judul = "Tagihan jatuh tempo " + t.getJatuhTempo();
            if (sudahAdaHariIni(t.getIdPenghuni(), judul)) continue;
            String pesan = "Halo " + t.getNamaPenghuni() + ", tagihan kos sebesar Rp" + nf.format(t.getTotal())
                    + " jatuh tempo pada " + t.getJatuhTempo() + ". Mohon segera lakukan pembayaran.";
            daftar.add(new Notifikasi(idBaru(), t.getIdPenghuni(), JenisNotifikasi.PENGINGAT_TAGIHAN,
                    judul, pesan, sekarang, false));
            terkirim++;
        }
        if (terkirim > 0) simpan();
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
                    simpan();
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
                ubah++;
            }
        }
        if (ubah > 0) simpan();
        return ubah;
    }

    // ---------- Method sesuai class diagram (proposal 4.5) ----------
    // Memakai method di atas, supaya servlet bisa langsung mengoper objek User/Manager.

    /** Notifikasi personal ke satu penghuni. */
    public synchronized void kirimNotifikasi(User u, String pesan) throws IOException {
        if (u == null || pesan == null || pesan.isBlank()) {
            throw new IllegalArgumentException("Penerima dan isi notifikasi wajib diisi.");
        }
        daftar.add(new Notifikasi(idBaru(), u.getIdUser(), JenisNotifikasi.INFO,
                "Info", pesan.trim(), LocalDateTime.now(), false));
        simpan();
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
