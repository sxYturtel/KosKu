package com.kosku.web;

import com.kosku.auth.Admin;
import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.auth.UserManager;
import com.kosku.db.Koneksi;
import com.kosku.kamar.Kamar;
import com.kosku.kamar.KamarManager;
import com.kosku.kamar.KamarReguler;
import com.kosku.kamar.KamarVIP;
import com.kosku.kamar.StatusKamar;
import com.kosku.laporan.NotifikasiManager;
import com.kosku.tagihan.EWallet;
import com.kosku.tagihan.Pembayaran;
import com.kosku.tagihan.Tagihan;
import com.kosku.tagihan.TagihanManager;
import com.kosku.tagihan.TransferBank;
import com.kosku.tagihan.Tunai;
import com.kosku.tiket.KomplainKerusakan;
import com.kosku.tiket.PermintaanLayanan;
import com.kosku.tiket.TiketManager;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Mengisi data awal (kamar, penghuni, tagihan, tiket, notifikasi, calon penghuni)
 * lewat class Manager asli ke MySQL hanya ketika tabel kamar masih kosong.
 */
final class DemoDataSeeder {
    private DemoDataSeeder() {}

    static void seedJikaKosong(UserManager um, KamarManager km,
                               TagihanManager tm, TiketManager tkm, NotifikasiManager nm) {
        // Pastikan tabel master (katalog layanan, metode bayar, info kos) selalu terisi di SQL
        seedMasterDataJikaKosong();

        if (!km.getSemuaKamar().isEmpty()) {
            return;
        }

        // 1. Tambah 8 kamar (Lantai 1 & Lantai 2, campuran Reguler dan VIP)
        Kamar k101 = new KamarReguler("101", 1, 1_450_000, StatusKamar.TERSEDIA, true);
        Kamar k102 = new KamarReguler("102", 1, 1_450_000, StatusKamar.TERSEDIA, true);
        Kamar k103 = new KamarVIP("103", 1, 1_450_000, StatusKamar.TERSEDIA, true, true, 400_000);
        Kamar k104 = new KamarVIP("104", 1, 1_450_000, StatusKamar.TERSEDIA, true, true, 400_000);
        Kamar k201 = new KamarReguler("201", 2, 1_350_000, StatusKamar.TERSEDIA, true);
        Kamar k202 = new KamarVIP("202", 2, 1_500_000, StatusKamar.TERSEDIA, true, true, 450_000);
        Kamar k203 = new KamarReguler("203", 2, 1_350_000, StatusKamar.TERSEDIA, false);
        Kamar k204 = new KamarVIP("204", 2, 1_500_000, StatusKamar.TERSEDIA, true, true, 450_000);

        for (Kamar k : List.of(k101, k102, k103, k104, k201, k202, k203, k204)) {
            km.tambahKamar(k);
        }

        // 2. Registrasi penghuni & tempatkan ke kamar
        Penghuni brama = daftarAtauAmbil(um, "Brama Hartoyo", "brama", "123", "0812-3401-9921");
        Penghuni dina = daftarAtauAmbil(um, "Dina Safitri", "dina", "123", "0819-7730-5511");
        Penghuni raissa = daftarAtauAmbil(um, "Raissa Anargya", "raissa", "123", "0813-8821-4402");
        Penghuni fathul = daftarAtauAmbil(um, "Fathul Falkia", "fathul", "123", "0815-4410-8820");
        Penghuni bima = daftarAtauAmbil(um, "Achmad Fajar Bima", "bima", "123", "0821-5512-3309");

        km.assignPenghuni(k101, brama);
        km.assignPenghuni(k102, dina);
        km.assignPenghuni(k103, raissa);
        km.assignPenghuni(k201, fathul);
        km.assignPenghuni(k202, bima);

        // 3. Buat tagihan bulan berjalan & bulan lalu
        YearMonth sekarang = YearMonth.now();
        YearMonth bulanLalu = sekarang.minusMonths(1);
        Admin admin = cariAdmin(um);

        tm.buatTagihanBulanan(bulanLalu.toString());
        if (admin != null) {
            for (Tagihan t : tm.getSemuaTagihan()) {
                if (t.getPeriode().equals(bulanLalu.toString())) {
                    Pembayaran bayar = tm.bayarTagihan(t, new TransferBank("BCA", "8820114590", "REF-" + t.getIdTagihan()));
                    if (bayar != null) {
                        tm.verifikasiPembayaran(admin, bayar.getIdPembayaran());
                    }
                }
            }
        }

        tm.buatTagihanBulanan(sekarang.toString());
        for (Tagihan t : tm.getSemuaTagihan()) {
            if (!t.getPeriode().equals(sekarang.toString())) continue;
            if (t.getIdPenghuni().equals(brama.getIdUser()) && admin != null) {
                Pembayaran p = tm.bayarTagihan(t, new TransferBank("BCA", "8820114590", "REF-101"));
                if (p != null) tm.verifikasiPembayaran(admin, p.getIdPembayaran());
            } else if (t.getIdPenghuni().equals(fathul.getIdUser()) && admin != null) {
                Pembayaran p = tm.bayarTagihan(t, new Tunai(t.hitungTotal()));
                if (p != null) tm.verifikasiPembayaran(admin, p.getIdPembayaran());
            } else if (t.getIdPenghuni().equals(raissa.getIdUser())) {
                tm.bayarTagihan(t, new EWallet("QRIS / GoPay", "081388214402"));
            }
        }

        // 4. Contoh tiket komplain & permintaan layanan
        tkm.buatTiket(new KomplainKerusakan(tkm.buatIdTiket(), raissa,
                "AC kamar tidak dingin & menetes air sejak tadi malam, mohon pengecekan teknisi.",
                "Kamar 103", 5));
        tkm.buatTiket(new PermintaanLayanan(tkm.buatIdTiket(), raissa,
                "Tas cucian diletakkan di depan pintu kamar 103, mohon diambil pukul 14:00 WIB.",
                "Laundry Express (5 kg + Setrika)", 35_000, LocalDate.now().plusDays(1)));
        String idTiketDina = tkm.buatIdTiket();
        tkm.buatTiket(new PermintaanLayanan(idTiketDina, dina,
                "Mohon vakum kasur, pel lantai, dan bersihkan kaca jendela.",
                "Pembersihan Kamar (Deep Clean)", 25_000, LocalDate.now().plusDays(1)));
        tkm.prosesTiket(idTiketDina);

        // 5. Contoh notifikasi awal
        try {
            List<String> idSemua = List.of(
                    brama.getIdUser(), dina.getIdUser(), raissa.getIdUser(),
                    fathul.getIdUser(), bima.getIdUser());
            nm.kirimPengumuman("Selamat Datang di KosKu",
                    "Semua tagihan, tiket komplain, dan layanan kamar kini terkelola langsung lewat portal KosKu.",
                    idSemua);
            nm.kirimPengingatTagihan(tm);
        } catch (IOException e) {
            System.err.println("Gagal mengisi notifikasi awal: " + e.getMessage());
        }

        // 6. Contoh calon penghuni di tabel MySQL applicants
        seedApplicant("APP-01", "Salsa Maulida", "salsa", "0812-7740-2190", "Mahasiswi S2 • Minat masuk bulan ini");
        seedApplicant("APP-02", "Kevin Pratama", "kevin", "0856-9012-4431", "Karyawan IT • Minat sewa 12 bulan");
    }

    private static void seedMasterDataJikaKosong() {
        try (Connection c = Koneksi.buka()) {
            if (hitungBaris(c, "layanan_katalog") == 0) {
                String sql = "INSERT IGNORE INTO layanan_katalog (id, nama, harga, estimasi, icon, aktif, urutan) VALUES (?, ?, ?, ?, ?, TRUE, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    tambahLayanan(ps, "SRV-LAUNDRY", "Laundry Express (5 kg + Setrika)", 35_000, "Selesai 1 hari", "shirt", 1);
                    tambahLayanan(ps, "SRV-CLEAN", "Pembersihan Kamar (Deep Clean)", 25_000, "Durasi ~45 menit", "spark", 2);
                    tambahLayanan(ps, "SRV-BED", "Ganti Sprei & Bedcover", 20_000, "Sprei bersih wangi", "bed", 3);
                    tambahLayanan(ps, "SRV-WATER", "Isi Ulang Galon Air Mineral", 10_000, "Antar ke pintu kamar", "drop", 4);
                }
            }
            if (hitungBaris(c, "metode_pembayaran") == 0) {
                String sql = "INSERT IGNORE INTO metode_pembayaran (id, nama, short_name, detail, tipe_biaya, biaya_nilai, biaya_min, aktif, urutan) VALUES (?, ?, ?, ?, ?, ?, ?, TRUE, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    tambahMetode(ps, "TRANSFER_BCA", "Transfer Bank (BCA)", "Transfer Bank",
                            "No. Rek 8820-1145-90 a.n. KosKu Management", "FLAT", 2_500, 0, 1);
                    tambahMetode(ps, "QRIS", "E-Wallet / QRIS Instan", "E-Wallet",
                            "GoPay, OVO, DANA, ShopeePay (biaya 1%, min Rp 1.000)", "PERCENT", 0.01, 1_000, 2);
                    tambahMetode(ps, "TUNAI", "Tunai ke Admin Kos", "Tunai",
                            "Bayar langsung di meja pengelola Lt. 1 (08:00–20:00 WIB)", "FLAT", 0, 0, 3);
                }
            }
            if (hitungBaris(c, "kos_settings") == 0) {
                String sql = "INSERT IGNORE INTO kos_settings (kunci, nilai) VALUES (?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    tambahSetting(ps, "nama_kos", "KosKu");
                    tambahSetting(ps, "tagline", "PORTAL HUNIAN & TAGIHAN");
                    tambahSetting(ps, "alamat", "Jl. Telekomunikasi No. 1, Bandung");
                    tambahSetting(ps, "jam_layanan", "08:00–20:00 WIB");
                    tambahSetting(ps, "bank_nama", "BCA");
                    tambahSetting(ps, "bank_rekening", "8820-1145-90");
                    tambahSetting(ps, "bank_pemilik", "KosKu Management");
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengisi master data MySQL: " + e.getMessage());
        }
    }

    private static int hitungBaris(Connection c, String tabel) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM " + tabel);
             java.sql.ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void tambahLayanan(PreparedStatement ps, String id, String nama, double harga,
                                      String estimasi, String icon, int urutan) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, nama);
        ps.setDouble(3, harga);
        ps.setString(4, estimasi);
        ps.setString(5, icon);
        ps.setInt(6, urutan);
        ps.executeUpdate();
    }

    private static void tambahMetode(PreparedStatement ps, String id, String nama, String shortName,
                                     String detail, String tipeBiaya, double nilai, double min, int urutan) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, nama);
        ps.setString(3, shortName);
        ps.setString(4, detail);
        ps.setString(5, tipeBiaya);
        ps.setDouble(6, nilai);
        ps.setDouble(7, min);
        ps.setInt(8, urutan);
        ps.executeUpdate();
    }

    private static void tambahSetting(PreparedStatement ps, String kunci, String nilai) throws SQLException {
        ps.setString(1, kunci);
        ps.setString(2, nilai);
        ps.executeUpdate();
    }

    private static void seedApplicant(String id, String nama, String username, String noHp, String catatan) {
        String sql = "INSERT IGNORE INTO applicants (id, nama, username, no_hp, catatan) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, username);
            ps.setString(4, noHp);
            ps.setString(5, catatan);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal mengisi contoh applicant: " + e.getMessage());
        }
    }

    private static Penghuni daftarAtauAmbil(UserManager um, String nama, String username, String pw, String noHp) {
        for (Penghuni p : um.getSemuaPenghuni()) {
            if (p.getUsername().equalsIgnoreCase(username)) {
                return p;
            }
        }
        Penghuni baru = new Penghuni(um.buatIdPenghuni(), nama, username, pw, noHp);
        um.registrasiPenghuni(baru);
        return baru;
    }

    private static Admin cariAdmin(UserManager um) {
        User u = um.cariById("A001");
        return u instanceof Admin a ? a : null;
    }
}
