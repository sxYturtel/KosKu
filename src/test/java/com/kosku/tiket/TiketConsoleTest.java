package com.kosku.tiket;

import com.kosku.auth.Penghuni;
import com.kosku.auth.UserManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

// Uji coba sederhana lewat console (tanpa JUnit): jalankan main(), gagal kalau ada yang salah.
public class TiketConsoleTest {
    private static int lulus = 0;

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("kosku-tiket-test");
        String fileUser = dir.resolve("users.csv").toString();
        String fileTiket = dir.resolve("tiket.csv").toString();

        UserManager um = new UserManager(fileUser);
        Penghuni budi = new Penghuni(um.buatIdPenghuni(), "Budi", "budi", "pw", "0811");
        um.registrasiPenghuni(budi);
        Penghuni sari = new Penghuni(um.buatIdPenghuni(), "Sari", "sari", "pw", "0822");
        um.registrasiPenghuni(sari);

        TiketManager tm = new TiketManager(fileTiket, um);

        // buat dua jenis tiket, disimpan dalam satu list bertipe Tiket
        tm.buatTiket(new KomplainKerusakan(tm.buatIdTiket(), budi,
                "AC bocor, air menetes, dan bau", "Kamar A1", 4));
        tm.buatTiket(new PermintaanLayanan(tm.buatIdTiket(), budi,
                "Laundry mingguan", "Laundry", 25000, LocalDate.now().plusDays(1)));
        tm.buatTiket(new KomplainKerusakan(tm.buatIdTiket(), sari, "Lampu mati", "Kamar B2", 1));

        cek("3 tiket tersimpan", tm.getSemuaTiket().size() == 3);
        cek("ID otomatis berurutan", tm.buatIdTiket().equals("T004"));
        cek("riwayat Budi 2 tiket", tm.getTiketByPenghuni(budi).size() == 2);
        cek("riwayat Sari 1 tiket", tm.getTiketByPenghuni(sari).size() == 1);
        cek("filter status DIAJUKAN = 3", tm.getTiketByStatus(StatusTiket.DIAJUKAN).size() == 3);

        // polymorphism: prosesTiket() dan getJenis() beda tiap jenis
        for (Tiket t : tm.getSemuaTiket()) {
            System.out.println(t.getDetail());
        }
        String p1 = tm.prosesTiket("T001");
        String p2 = tm.prosesTiket("T002");
        System.out.println(p1);
        System.out.println(p2);
        cek("komplain tingkat 4 prioritas tinggi", p1.contains("TINGGI"));
        cek("layanan menyebut biaya", p2.contains("25,000"));
        cek("T001 jadi DIPROSES", tm.cariById("T001").getStatus() == StatusTiket.DIPROSES);

        // alur status
        cek("DIPROSES -> SELESAI boleh", tm.ubahStatus("T001", StatusTiket.SELESAI));
        cek("SELESAI -> DIPROSES ditolak", !tm.ubahStatus("T001", StatusTiket.DIPROSES));
        cek("DIAJUKAN -> SELESAI ditolak", !tm.ubahStatus("T003", StatusTiket.SELESAI));
        cek("DIAJUKAN -> DITOLAK boleh", tm.ubahStatus("T003", StatusTiket.DITOLAK));
        cek("tiket tidak ada -> false", !tm.ubahStatus("T999", StatusTiket.DIPROSES));
        cek("proses tiket yang sudah selesai ditolak", tm.prosesTiket("T001").contains("tidak bisa"));

        // validasi
        cekError("tingkat kerusakan 9", () ->
                new KomplainKerusakan("X", budi, "rusak", "A1", 9));
        cekError("deskripsi kosong", () ->
                new PermintaanLayanan("X", budi, " ", "Laundry", 0, LocalDate.now()));
        cekError("ID ganda", () -> tm.buatTiket(
                new KomplainKerusakan("T001", budi, "rusak", "A1", 2)));

        // simpan dan baca ulang dari file (termasuk koma dan baris baru di deskripsi)
        tm.buatTiket(new KomplainKerusakan(tm.buatIdTiket(), sari,
                "Keran rusak, air mati.\nMohon segera", "Kamar B2, lantai 2", 3));
        TiketManager tm2 = new TiketManager(fileTiket, um);
        cek("data terbaca ulang: 4 tiket", tm2.getSemuaTiket().size() == 4);
        Tiket t4 = tm2.cariById("T004");
        cek("deskripsi dengan koma/newline utuh",
                t4.getDeskripsi().equals("Keran rusak, air mati.\nMohon segera"));
        cek("lokasi dengan koma utuh",
                ((KomplainKerusakan) t4).getLokasi().equals("Kamar B2, lantai 2"));
        cek("status tersimpan", tm2.cariById("T001").getStatus() == StatusTiket.SELESAI);
        cek("jenis layanan terbaca sebagai PermintaanLayanan",
                tm2.cariById("T002") instanceof PermintaanLayanan);

        // penghuni nonaktif tidak boleh membuat tiket
        budi.checkOut();
        cekError("penghuni sudah check-out", () -> tm.buatTiket(
                new KomplainKerusakan("T010", budi, "rusak", "A1", 2)));

        System.out.println("\nSemua pengujian lulus: " + lulus);
    }

    private static void cek(String nama, boolean kondisi) {
        if (!kondisi) {
            throw new AssertionError("GAGAL: " + nama);
        }
        lulus++;
        System.out.println("OK   " + nama);
    }

    private static void cekError(String nama, Runnable aksi) {
        try {
            aksi.run();
        } catch (IllegalArgumentException e) {
            lulus++;
            System.out.println("OK   " + nama + " -> " + e.getMessage());
            return;
        }
        throw new AssertionError("GAGAL (seharusnya error): " + nama);
    }
}
