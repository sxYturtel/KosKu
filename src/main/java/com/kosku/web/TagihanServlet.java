package com.kosku.web;

import com.kosku.auth.Admin;
import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.tagihan.EWallet;
import com.kosku.tagihan.PaymentMethod;
import com.kosku.tagihan.Pembayaran;
import com.kosku.tagihan.StatusTagihan;
import com.kosku.tagihan.Tagihan;
import com.kosku.tagihan.TagihanManager;
import com.kosku.tagihan.TransferBank;
import com.kosku.tagihan.Tunai;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Fitur 3 (Raissa): tagihan dan pembayaran.
 * Admin: buat tagihan bulanan, verifikasi/tolak pembayaran, lihat semua tagihan.
 * Penghuni: lihat tagihan sendiri, bayar, lihat riwayat dan struk.
 */
@WebServlet("/tagihan")
public class TagihanServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = wajibLogin(req, resp);
        if (user == null) {
            return;
        }
        TagihanManager tm = tagihanManager();
        if (user instanceof Penghuni p) {
            req.setAttribute("daftar", tm.getTagihanPenghuni(p.getIdUser()));
            req.setAttribute("riwayat", tm.getRiwayat(p));
            tampilkan(req, resp, "Tagihan Saya", "tagihan-penghuni.jsp");
            return;
        }
        String status = teks(req, "status");
        List<Tagihan> daftar = tm.getSemuaTagihan().stream()
                .filter(t -> status.isEmpty() || t.getStatus().name().equals(status))
                .toList();
        req.setAttribute("daftar", daftar);
        req.setAttribute("menunggu", tm.getMenungguVerifikasi());
        req.setAttribute("semuaStatus", StatusTagihan.values());
        req.setAttribute("filterStatus", status);
        req.setAttribute("periodeIni", YearMonth.now().toString());
        tampilkan(req, resp, "Tagihan", "tagihan-admin.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = wajibLogin(req, resp);
        if (user == null) {
            return;
        }
        String tujuan = "/tagihan";
        try {
            String aksi = teks(req, "aksi");
            if (user instanceof Admin admin) {
                switch (aksi) {
                    case "buat" -> buatTagihanBulanan(req);
                    case "verifikasi" -> hasil(req, tagihanManager().verifikasiPembayaran(admin, teks(req, "id")),
                            "Pembayaran " + teks(req, "id") + " diverifikasi, tagihan LUNAS",
                            "Pembayaran tidak bisa diverifikasi");
                    case "tolak" -> hasil(req, tagihanManager().tolakPembayaran(admin, teks(req, "id")),
                            "Pembayaran " + teks(req, "id") + " ditolak, tagihan kembali Belum Bayar",
                            "Pembayaran tidak bisa ditolak");
                    default -> error(req, "Aksi tidak dikenal");
                }
            } else if (user instanceof Penghuni p && "bayar".equals(aksi)) {
                Pembayaran bayar = bayar(req, p);
                if (bayar != null) {
                    tujuan = "/struk?id=" + bayar.getIdPembayaran();
                }
            } else {
                error(req, "Aksi tidak dikenal");
            }
        } catch (IllegalArgumentException e) {
            error(req, e.getMessage());
        }
        arahkan(req, resp, tujuan);
    }

    private void buatTagihanBulanan(HttpServletRequest req) {
        String periode = wajibIsi(req, "periode", "Periode");
        int jumlah;
        try {
            jumlah = tagihanManager().buatTagihanBulanan(periode);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format periode harus YYYY-MM");
        }
        if (jumlah == 0) {
            error(req, "Tidak ada tagihan baru untuk " + periode
                    + " (semua penghuni sudah punya tagihan, atau belum ada kamar terisi)");
        } else {
            pesan(req, jumlah + " tagihan periode " + periode + " berhasil dibuat");
        }
    }

    private Pembayaran bayar(HttpServletRequest req, Penghuni p) {
        Tagihan t = tagihanManager().cariTagihan(teks(req, "idTagihan"));
        if (t == null || !t.getIdPenghuni().equals(p.getIdUser())) {
            throw new IllegalArgumentException("Tagihan tidak ditemukan");
        }
        if (t.getStatus() != StatusTagihan.BELUM_BAYAR) {
            throw new IllegalArgumentException("Tagihan ini sudah dibayar");
        }
        // metode bayar dipilih saat runtime (polymorphism lewat interface PaymentMethod)
        PaymentMethod metode = switch (teks(req, "metode")) {
            case "TUNAI" -> new Tunai(angka(req, "uangDiterima", "Uang yang dibayarkan"));
            case "TRANSFER" -> new TransferBank(teks(req, "namaBank"), teks(req, "noRekening"), teks(req, "noReferensi"));
            case "EWALLET" -> new EWallet(teks(req, "provider"), teks(req, "noAkun"));
            default -> throw new IllegalArgumentException("Pilih metode pembayaran");
        };
        Pembayaran bayar = tagihanManager().bayarTagihan(t, metode);
        if (bayar == null) {
            double perluBayar = t.hitungTotal() + metode.hitungBiayaAdmin(t.hitungTotal());
            throw new IllegalArgumentException("Pembayaran gagal. Periksa data " + metode.getNamaMetode()
                    + " (total yang harus dibayar Rp" + String.format("%,.0f", perluBayar).replace(',', '.') + ")");
        }
        pesan(req, "Pembayaran terkirim, menunggu verifikasi admin");
        return bayar;
    }

    private void hasil(HttpServletRequest req, boolean berhasil, String ok, String gagal) {
        if (berhasil) {
            pesan(req, ok);
        } else {
            error(req, gagal);
        }
    }
}
