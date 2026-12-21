package com.kosku.tagihan;

import com.kosku.auth.Admin;
import com.kosku.auth.Penghuni;
import com.kosku.db.Koneksi;
import com.kosku.kamar.Kamar;
import com.kosku.kamar.KamarManager;
import com.kosku.util.CsvStorage;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Mengelola semua tagihan dan riwayat pembayaran.
 * Mode web menyimpan ke tabel MySQL (tagihan & pembayaran); mode file CSV dipakai untuk uji console.
 */
public class TagihanManager {
    public static final int TANGGAL_JATUH_TEMPO = 10;

    private static final String HEADER_TAGIHAN =
            "idTagihan;idPenghuni;namaPenghuni;nomorKamar;periode;nominalSewa;jatuhTempo;status;tanggalBayar";
    private static final String HEADER_PEMBAYARAN =
            "idPembayaran;idTagihan;tanggalBayar;metode;detail;biayaAdmin;totalDibayar";

    private final List<Tagihan> daftarTagihan = new ArrayList<>();
    private final List<Pembayaran> riwayat = new ArrayList<>();
    private final String fileTagihan;
    private final String filePembayaran;
    private final boolean useDatabase;
    private final KamarManager kamarManager;

    // Mode web / produksi: tersimpan di database MySQL
    public TagihanManager(KamarManager kamarManager) {
        this.fileTagihan = null;
        this.filePembayaran = null;
        this.useDatabase = true;
        this.kamarManager = kamarManager;
        muat();
    }

    // Mode file CSV (untuk uji console tanpa MySQL)
    public TagihanManager(String folderData, KamarManager kamarManager) {
        this.fileTagihan = Paths.get(folderData, "tagihan.csv").toString();
        this.filePembayaran = Paths.get(folderData, "pembayaran.csv").toString();
        this.useDatabase = false;
        this.kamarManager = kamarManager;
        muat();
    }

    /**
     * Buat tagihan periode tertentu (format YYYY-MM) untuk semua kamar yang terisi penghuni aktif.
     * Nominal diambil dari Kamar.hitungHargaSewa(), jadi Reguler dan VIP otomatis beda.
     * Penghuni yang sudah punya tagihan di periode itu dilewati.
     * Return jumlah tagihan baru yang dibuat.
     */
    public synchronized int buatTagihanBulanan(String periode) {
        YearMonth bulan = YearMonth.parse(periode);
        LocalDate jatuhTempo = bulan.atDay(TANGGAL_JATUH_TEMPO);
        int dibuat = 0;
        for (Kamar k : kamarManager.getSemuaKamar()) {
            Penghuni p = k.getPenghuni();
            if (p == null || !p.isAktif() || sudahAdaTagihan(p.getIdUser(), bulan.toString())) {
                continue;
            }
            Tagihan baru = new Tagihan(buatId("T", daftarTagihan.size(), daftarTagihan.stream()
                    .map(Tagihan::getIdTagihan).toList()), p.getIdUser(), p.getNama(), k.getNomorKamar(),
                    bulan.toString(), k.hitungHargaSewa(), jatuhTempo);
            daftarTagihan.add(baru);
            if (useDatabase) {
                upsertTagihanDb(baru);
            }
            dibuat++;
        }
        if (dibuat > 0 && !useDatabase) {
            simpan();
        }
        return dibuat;
    }

    /**
     * Penghuni membayar tagihan dengan metode pilihannya.
     * Return null kalau tagihan tidak bisa dibayar atau data pembayaran tidak valid.
     * Pembayaran yang berhasil masih MENUNGGU_VERIFIKASI sampai admin memverifikasi.
     */
    public synchronized Pembayaran bayarTagihan(Tagihan t, PaymentMethod m) {
        if (t == null || m == null || t.getStatus() != StatusTagihan.BELUM_BAYAR) {
            return null;
        }
        String id = buatId("B", riwayat.size(), riwayat.stream().map(Pembayaran::getIdPembayaran).toList());
        Pembayaran bayar = new Pembayaran(id, t, LocalDate.now(), m);
        if (!bayar.prosesPembayaran()) {
            return null;
        }
        riwayat.add(bayar);
        if (useDatabase) {
            upsertTagihanDb(t);
            upsertPembayaranDb(bayar);
        } else {
            simpan();
        }
        return bayar;
    }

    // admin menyetujui pembayaran, tagihan jadi LUNAS
    public synchronized boolean verifikasiPembayaran(Admin admin, String idPembayaran) {
        Pembayaran p = cariPembayaran(idPembayaran);
        if (admin == null || p == null || p.getTagihan().getStatus() != StatusTagihan.MENUNGGU_VERIFIKASI) {
            return false;
        }
        admin.verifikasiPembayaran(p);
        if (useDatabase) {
            upsertTagihanDb(p.getTagihan());
        } else {
            simpan();
        }
        return true;
    }

    // admin menolak pembayaran (misalnya transfer tidak masuk), tagihan kembali BELUM_BAYAR
    public synchronized boolean tolakPembayaran(Admin admin, String idPembayaran) {
        Pembayaran p = cariPembayaran(idPembayaran);
        if (admin == null || p == null || p.getTagihan().getStatus() != StatusTagihan.MENUNGGU_VERIFIKASI) {
            return false;
        }
        p.getTagihan().batalkanPembayaran();
        riwayat.remove(p);
        if (useDatabase) {
            hapusPembayaranDb(p.getIdPembayaran());
            upsertTagihanDb(p.getTagihan());
        } else {
            simpan();
        }
        return true;
    }

    // tagihan yang belum dibayar sama sekali (termasuk yang sudah lewat jatuh tempo)
    public synchronized List<Tagihan> getTunggakan() {
        return daftarTagihan.stream().filter(t -> t.getStatus() == StatusTagihan.BELUM_BAYAR).toList();
    }

    public synchronized List<Pembayaran> getRiwayat(Penghuni p) {
        if (p == null) {
            return List.of();
        }
        return riwayat.stream().filter(b -> b.getTagihan().getIdPenghuni().equals(p.getIdUser())).toList();
    }

    public synchronized List<Pembayaran> getMenungguVerifikasi() {
        return riwayat.stream()
                .filter(b -> b.getTagihan().getStatus() == StatusTagihan.MENUNGGU_VERIFIKASI).toList();
    }

    public synchronized List<Tagihan> getSemuaTagihan() {
        return new ArrayList<>(daftarTagihan);
    }

    public synchronized List<Tagihan> getTagihanPenghuni(String idPenghuni) {
        return daftarTagihan.stream().filter(t -> t.getIdPenghuni().equals(idPenghuni)).toList();
    }

    public synchronized List<Pembayaran> getSemuaPembayaran() {
        return new ArrayList<>(riwayat);
    }

    public synchronized Tagihan cariTagihan(String idTagihan) {
        return daftarTagihan.stream().filter(t -> t.getIdTagihan().equals(idTagihan)).findFirst().orElse(null);
    }

    public synchronized Pembayaran cariPembayaran(String idPembayaran) {
        return riwayat.stream().filter(b -> b.getIdPembayaran().equals(idPembayaran)).findFirst().orElse(null);
    }

    // ---------- Internal ----------

    private boolean sudahAdaTagihan(String idPenghuni, String periode) {
        return daftarTagihan.stream()
                .anyMatch(t -> t.getIdPenghuni().equals(idPenghuni) && t.getPeriode().equals(periode));
    }

    // id berurutan, contoh T001, T002; aman walaupun ada data yang dihapus
    private static String buatId(String awalan, int jumlah, List<String> idAda) {
        int maks = jumlah;
        for (String id : idAda) {
            try {
                maks = Math.max(maks, Integer.parseInt(id.substring(awalan.length())));
            } catch (NumberFormatException e) {
                // abaikan id yang formatnya beda
            }
        }
        return String.format("%s%03d", awalan, maks + 1);
    }

    private void simpan() {
        if (useDatabase) {
            for (Tagihan t : daftarTagihan) {
                upsertTagihanDb(t);
            }
            for (Pembayaran b : riwayat) {
                upsertPembayaranDb(b);
            }
            return;
        }
        List<String[]> barisTagihan = new ArrayList<>();
        for (Tagihan t : daftarTagihan) {
            LocalDate tgl = t.getTanggalBayarTercatat();
            barisTagihan.add(new String[]{
                    t.getIdTagihan(), t.getIdPenghuni(), CsvStorage.bersihkan(t.getNamaPenghuni()),
                    t.getNomorKamar(), t.getPeriode(), angka(t.getNominalSewa()),
                    t.getJatuhTempo().toString(), t.getStatus().name(), tgl == null ? "" : tgl.toString()
            });
        }
        CsvStorage.writeRows(fileTagihan, HEADER_TAGIHAN, barisTagihan);

        List<String[]> barisBayar = new ArrayList<>();
        for (Pembayaran b : riwayat) {
            barisBayar.add(new String[]{
                    b.getIdPembayaran(), b.getTagihan().getIdTagihan(), b.getTanggalBayar().toString(),
                    CsvStorage.bersihkan(b.getMetode()), CsvStorage.bersihkan(b.getDetail()),
                    angka(b.getBiayaAdmin()), angka(b.getTotalDibayar())
            });
        }
        CsvStorage.writeRows(filePembayaran, HEADER_PEMBAYARAN, barisBayar);
    }

    // tulis nominal tanpa notasi ilmiah, contoh 1500000 bukan 1.5E6
    private static String angka(double nilai) {
        return java.math.BigDecimal.valueOf(nilai).stripTrailingZeros().toPlainString();
    }

    private void muat() {
        if (useDatabase) {
            muatDariDb();
            return;
        }
        for (String[] r : CsvStorage.readRows(fileTagihan)) {
            if (r.length < 9) continue; // lewati baris rusak
            daftarTagihan.add(new Tagihan(r[0], r[1], r[2], r[3], r[4], Double.parseDouble(r[5]),
                    LocalDate.parse(r[6]), StatusTagihan.valueOf(r[7]),
                    r[8].isEmpty() ? null : LocalDate.parse(r[8])));
        }
        for (String[] r : CsvStorage.readRows(filePembayaran)) {
            if (r.length < 7) continue;
            Tagihan t = cariTagihan(r[1]);
            if (t == null) continue;
            riwayat.add(new Pembayaran(r[0], t, LocalDate.parse(r[2]), r[3], r[4],
                    Double.parseDouble(r[5]), Double.parseDouble(r[6])));
        }
    }

    private void muatDariDb() {
        String sqlTagihan = "SELECT id_tagihan, id_penghuni, nama_penghuni, nomor_kamar, periode, "
                + "nominal_sewa, jatuh_tempo, status, tanggal_bayar FROM tagihan ORDER BY id_tagihan";
        String sqlBayar = "SELECT id_pembayaran, id_tagihan, tanggal_bayar, metode, detail, "
                + "biaya_admin, total_dibayar FROM pembayaran ORDER BY id_pembayaran";
        try (Connection c = Koneksi.buka()) {
            try (PreparedStatement ps = c.prepareStatement(sqlTagihan);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date tglBayar = rs.getDate("tanggal_bayar");
                    daftarTagihan.add(new Tagihan(
                            rs.getString("id_tagihan"), rs.getString("id_penghuni"),
                            rs.getString("nama_penghuni"), rs.getString("nomor_kamar"),
                            rs.getString("periode"), rs.getDouble("nominal_sewa"),
                            rs.getDate("jatuh_tempo").toLocalDate(),
                            StatusTagihan.valueOf(rs.getString("status")),
                            tglBayar != null ? tglBayar.toLocalDate() : null));
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sqlBayar);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Tagihan t = cariTagihan(rs.getString("id_tagihan"));
                    if (t == null) continue;
                    riwayat.add(new Pembayaran(
                            rs.getString("id_pembayaran"), t,
                            rs.getDate("tanggal_bayar").toLocalDate(),
                            rs.getString("metode"), rs.getString("detail"),
                            rs.getDouble("biaya_admin"), rs.getDouble("total_dibayar")));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca tabel tagihan/pembayaran dari MySQL", e);
        }
    }

    private void upsertTagihanDb(Tagihan t) {
        String sql = """
                INSERT INTO tagihan (id_tagihan, id_penghuni, nama_penghuni, nomor_kamar, periode, nominal_sewa, jatuh_tempo, status, tanggal_bayar)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                  nama_penghuni = VALUES(nama_penghuni),
                  nomor_kamar = VALUES(nomor_kamar),
                  nominal_sewa = VALUES(nominal_sewa),
                  jatuh_tempo = VALUES(jatuh_tempo),
                  status = VALUES(status),
                  tanggal_bayar = VALUES(tanggal_bayar)
                """;
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getIdTagihan());
            ps.setString(2, t.getIdPenghuni());
            ps.setString(3, t.getNamaPenghuni());
            ps.setString(4, t.getNomorKamar());
            ps.setString(5, t.getPeriode());
            ps.setDouble(6, t.getNominalSewa());
            ps.setDate(7, Date.valueOf(t.getJatuhTempo()));
            ps.setString(8, t.getStatus().name());
            LocalDate tgl = t.getTanggalBayarTercatat();
            if (tgl != null) {
                ps.setDate(9, Date.valueOf(tgl));
            } else {
                ps.setNull(9, Types.DATE);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan tagihan ke MySQL: " + t.getIdTagihan(), e);
        }
    }

    private void upsertPembayaranDb(Pembayaran b) {
        String sql = """
                INSERT INTO pembayaran (id_pembayaran, id_tagihan, tanggal_bayar, metode, detail, biaya_admin, total_dibayar)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                  tanggal_bayar = VALUES(tanggal_bayar),
                  metode = VALUES(metode),
                  detail = VALUES(detail),
                  biaya_admin = VALUES(biaya_admin),
                  total_dibayar = VALUES(total_dibayar)
                """;
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getIdPembayaran());
            ps.setString(2, b.getTagihan().getIdTagihan());
            ps.setDate(3, Date.valueOf(b.getTanggalBayar()));
            ps.setString(4, b.getMetode());
            ps.setString(5, b.getDetail());
            ps.setDouble(6, b.getBiayaAdmin());
            ps.setDouble(7, b.getTotalDibayar());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan pembayaran ke MySQL: " + b.getIdPembayaran(), e);
        }
    }

    private void hapusPembayaranDb(String idPembayaran) {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idPembayaran);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghapus pembayaran dari MySQL: " + idPembayaran, e);
        }
    }
}
