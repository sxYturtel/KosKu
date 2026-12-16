package com.kosku.laporan;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Uji coba lewat console (minggu 11). Data tiruan dipakai sampai class Tagihan dan Kamar teman selesai. */
public class Main {

    record TagihanUji(String idPenghuni, String namaPenghuni, long total, LocalDate jatuhTempo,
                      boolean lunas, LocalDate tanggalBayar) implements DataTagihan {
        public String getIdPenghuni() { return idPenghuni; }
        public String getNamaPenghuni() { return namaPenghuni; }
        public long getTotal() { return total; }
        public LocalDate getJatuhTempo() { return jatuhTempo; }
        public boolean isLunas() { return lunas; }
        public LocalDate getTanggalBayar() { return tanggalBayar; }
    }

    record KamarUji(String nomor, String tipe, boolean terisi, boolean perbaikan) implements DataKamar {
        public String getNomor() { return nomor; }
        public String getTipe() { return tipe; }
        public boolean isTerisi() { return terisi; }
        public boolean isPerbaikan() { return perbaikan; }
    }

    public static void main(String[] args) throws Exception {
        LocalDate awal = LocalDate.of(2026, 6, 1), akhir = LocalDate.of(2026, 6, 30);

        List<TagihanUji> tagihan = List.of(
                new TagihanUji("P01", "Andi", 1_000_000, LocalDate.of(2026, 6, 5), true, LocalDate.of(2026, 6, 3)),
                new TagihanUji("P02", "Budi", 1_500_000, LocalDate.of(2026, 6, 5), true, LocalDate.of(2026, 6, 8)),
                new TagihanUji("P03", "Citra", 1_000_000, LocalDate.of(2026, 6, 5), false, null),
                new TagihanUji("P04", "Dewi", 1_500_000, LocalDate.of(2026, 6, 5), false, null));
        List<KamarUji> kamar = List.of(
                new KamarUji("A1", "Reguler", true, false), new KamarUji("A2", "Reguler", true, false),
                new KamarUji("A3", "Reguler", false, false), new KamarUji("B1", "VIP", true, false),
                new KamarUji("B2", "VIP", false, true));

        // Polymorphism: satu list bertipe Laporan, generate() mengikuti tipe aslinya
        List<Laporan> laporan = List.of(new LaporanKeuangan(awal, akhir, tagihan),
                new LaporanOkupansi(awal, akhir, kamar));
        for (Laporan l : laporan) {
            System.out.println(l.generate());
            System.out.println("Disimpan ke: " + l.exportKeFile(Path.of("output", l.getNamaFile())));
            System.out.println();
        }

        NotifikasiManager nm = new NotifikasiManager(Path.of("data", "notifikasi.csv"));
        System.out.println("Pengumuman terkirim ke " + nm.kirimPengumuman("Air mati",
                "Air mati besok pukul 09.00-12.00.", List.of("P01", "P02", "P03", "P04")) + " penghuni");
        System.out.println("Pengingat terkirim: " + nm.kirimPengingatTagihan(tagihan));
        System.out.println("Pengingat ulang (harus 0): " + nm.kirimPengingatTagihan(tagihan));

        System.out.println("\nNotifikasi P03 (belum dibaca: " + nm.hitungBelumDibaca("P03") + ")");
        nm.getNotifikasiPenghuni("P03").forEach(System.out::println);
        nm.tandaiDibaca(nm.getNotifikasiPenghuni("P03").get(0).getId(), "P03");
        System.out.println("Setelah dibaca satu, belum dibaca: " + nm.hitungBelumDibaca("P03"));
    }
}
