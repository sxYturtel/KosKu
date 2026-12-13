package com.kosku.tiket;

import com.kosku.auth.Penghuni;
import com.kosku.auth.UserManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Semua method public synchronized karena di versi web bisa diakses banyak pengguna sekaligus.
public class TiketManager {
    private final List<Tiket> daftarTiket = new ArrayList<>();
    private final Path fileData;
    private final UserManager userManager;

    // userManager dipakai untuk mencari Penghuni pemilik tiket saat data dibaca dari file
    public TiketManager(String pathFile, UserManager userManager) {
        this.fileData = Paths.get(pathFile);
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
        simpan();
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
        simpan();
        return true;
    }

    // jalankan aturan proses sesuai jenis tiket (polymorphism), return keterangan hasilnya
    public synchronized String prosesTiket(String id) {
        Tiket t = cariById(id);
        if (t == null) {
            return "Tiket " + id + " tidak ditemukan";
        }
        String hasil = t.prosesTiket();
        simpan();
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
