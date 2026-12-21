package com.kosku.laporan;

import com.kosku.auth.Admin;
import com.kosku.auth.Penghuni;
import com.kosku.auth.UserManager;
import com.kosku.kamar.KamarManager;
import com.kosku.kamar.KamarReguler;
import com.kosku.kamar.KamarVIP;
import com.kosku.kamar.StatusKamar;
import com.kosku.tagihan.EWallet;
import com.kosku.tagihan.Pembayaran;
import com.kosku.tagihan.TagihanManager;
import com.kosku.tagihan.Tunai;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Uji coba fitur Laporan & Notifikasi lewat console, memakai class asli modul lain.
 * Data disimpan di folder sementara supaya tidak mengganggu data aplikasi web.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("kosku-uji-laporan");
        System.out.println("Folder data uji: " + folder + "\n");

        UserManager um = new UserManager(folder.resolve("users.csv").toString());
        Admin admin = (Admin) um.autentikasi("admin", "admin123");
        KamarManager km = new KamarManager(folder.resolve("kamar.csv").toString(), um);
        TagihanManager tm = new TagihanManager(folder.toString(), km);
        NotifikasiManager nm = new NotifikasiManager(folder.resolve("notifikasi.csv"));

        // 4 kamar, 3 penghuni
        km.tambahKamar(new KamarReguler("A1", 1, 1_000_000, StatusKamar.TERSEDIA, true));
        km.tambahKamar(new KamarReguler("A2", 1, 1_000_000, StatusKamar.TERSEDIA, false));
        km.tambahKamar(new KamarVIP("B1", 2, 1_500_000, StatusKamar.TERSEDIA, true, true, 300_000));
        km.tambahKamar(new KamarVIP("B2", 2, 1_500_000, StatusKamar.TERSEDIA, true, true, 300_000));
        String[][] data = {{"Andi", "andi", "A1"}, {"Budi", "budi", "B1"}, {"Citra", "citra", "A2"}};
        for (String[] d : data) {
            Penghuni p = new Penghuni(um.buatIdPenghuni(), d[0], d[1], "rahasia", "081200000000");
            um.registrasiPenghuni(p);
            km.assignPenghuni(km.cariByNomor(d[2]), p);
        }

        // tagihan bulan ini; Andi bayar tunai, Budi e-wallet, Citra belum bayar
        YearMonth bulan = YearMonth.now();
        System.out.println("Tagihan dibuat: " + tm.buatTagihanBulanan(bulan.toString()));
        Pembayaran b1 = tm.bayarTagihan(tm.getTagihanPenghuni("P001").get(0), new Tunai(5_000_000));
        Pembayaran b2 = tm.bayarTagihan(tm.getTagihanPenghuni("P002").get(0), new EWallet("OVO", "081234567890"));
        tm.verifikasiPembayaran(admin, b1.getIdPembayaran());
        tm.verifikasiPembayaran(admin, b2.getIdPembayaran());

        // Polymorphism: satu list bertipe Laporan, generate() mengikuti tipe aslinya
        LocalDate awal = bulan.atDay(1), akhir = bulan.atEndOfMonth();
        List<Laporan> laporan = List.of(
                new LaporanKeuangan(awal, akhir, tm.getSemuaPembayaran(), tm.getSemuaTagihan()),
                new LaporanOkupansi(awal, akhir, km.getSemuaKamar()));
        for (Laporan l : laporan) {
            l.cetak();
            String path = folder.resolve("output").resolve(l.getNamaFile()).toString();
            System.out.println("Disimpan ke " + path + ": " + l.exportKeFile(path) + "\n");
        }

        System.out.println("Pengumuman terkirim ke " + nm.broadcast("Air mati besok pukul 09.00-12.00.", um) + " penghuni");
        System.out.println("Pengingat terkirim: " + nm.kirimPengingatTagihan(tm));
        System.out.println("Pengingat ulang (harus 0): " + nm.kirimPengingatTagihan(tm));

        Penghuni citra = um.cariPenghuni("citra").get(0);
        System.out.println("\nNotifikasi Citra (belum dibaca: " + nm.getBelumDibaca(citra) + ")");
        nm.getNotifikasi(citra).forEach(System.out::println);
        nm.tandaiDibaca(nm.getNotifikasi(citra).get(0).getId(), citra.getIdUser());
        System.out.println("Setelah dibaca satu, belum dibaca: " + nm.getBelumDibaca(citra));
    }
}
