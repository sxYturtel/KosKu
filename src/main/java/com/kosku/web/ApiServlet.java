package com.kosku.web;

import com.kosku.auth.Admin;
import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.db.DatabaseInit;
import com.kosku.db.Koneksi;
import com.kosku.kamar.Kamar;
import com.kosku.kamar.KamarReguler;
import com.kosku.kamar.KamarVIP;
import com.kosku.kamar.StatusKamar;
import com.kosku.laporan.Notifikasi;
import com.kosku.tagihan.EWallet;
import com.kosku.tagihan.PaymentMethod;
import com.kosku.tagihan.Pembayaran;
import com.kosku.tagihan.StatusTagihan;
import com.kosku.tagihan.Tagihan;
import com.kosku.tagihan.TransferBank;
import com.kosku.tagihan.Tunai;
import com.kosku.tiket.KomplainKerusakan;
import com.kosku.tiket.PermintaanLayanan;
import com.kosku.tiket.StatusTiket;
import com.kosku.tiket.Tiket;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * REST JSON API untuk menghubungkan tampilan Organic UI (index.jsp + app.js)
 * langsung ke 5 class Manager OOP & penyimpanan CSV KosKu.
 */
@WebServlet("/api/*")
public class ApiServlet extends BaseServlet {
    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FMT_TGL_PENDEK = DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter FMT_TGL_PANJANG = DateTimeFormatter.ofPattern("d MMMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter FMT_WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy • HH:mm", ID_LOCALE);
    private static final String[] NAMA_BULAN = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = pathInfo(req);
        if ("/state".equals(path) || "/".equals(path) || path.isEmpty()) {
            kirimJson(resp, HttpServletResponse.SC_OK, Map.of("ok", true, "state", bangunState(req)));
            return;
        }
        kirimError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint tidak ditemukan: " + path);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = pathInfo(req);
        try {
            switch (path) {
                case "/login" -> handleLogin(req, resp);
                case "/logout" -> handleLogout(req, resp);
                case "/password" -> handlePassword(req, resp);
                case "/applicant" -> handleApplicant(req, resp);

                // Admin: Kamar & Penghuni
                case "/kamar/tambah" -> handleKamarTambah(req, resp);
                case "/kamar/hapus" -> handleKamarHapus(req, resp);
                case "/kamar/status" -> handleKamarStatus(req, resp);
                case "/kamar/assign" -> handleKamarAssign(req, resp);
                case "/kamar/checkout" -> handleKamarCheckout(req, resp);
                case "/penghuni/tambah" -> handlePenghuniTambah(req, resp);
                case "/penghuni/hapus" -> handlePenghuniHapus(req, resp);

                // Tagihan & Pembayaran
                case "/tagihan/generate" -> handleTagihanGenerate(req, resp);
                case "/tagihan/bayar" -> handleTagihanBayar(req, resp);
                case "/tagihan/verifikasi" -> handleTagihanVerifikasi(req, resp);
                case "/tagihan/tolak" -> handleTagihanTolak(req, resp);
                case "/tagihan/bayar-tunai" -> handleTagihanBayarTunai(req, resp);

                // Tiket
                case "/tiket/komplain" -> handleTiketKomplain(req, resp);
                case "/tiket/layanan" -> handleTiketLayanan(req, resp);
                case "/tiket/status" -> handleTiketStatus(req, resp);
                case "/tiket/batal" -> handleTiketBatal(req, resp);

                // Notifikasi
                case "/notifikasi/broadcast" -> handleBroadcast(req, resp);
                case "/notifikasi/pengingat" -> handlePengingat(req, resp);
                case "/notifikasi/baca-semua" -> handleBacaSemua(req, resp);

                // Reset demo
                case "/demo/reset" -> handleResetDemo(req, resp);

                default -> kirimError(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint tidak dikenal: " + path);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    // =========================================================================
    // AUTH & PUBLIC ENDPOINTS
    // =========================================================================

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String role = teks(req, "role").toUpperCase();
        String identifier = teks(req, "username");
        String password = teks(req, "password");

        if (identifier.isEmpty() || password.isEmpty()) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Username dan kata sandi wajib diisi.");
            return;
        }

        // Untuk penghuni: izinkan login memakai nomor kamar selain username
        String usernameAsli = identifier;
        if ("PENGHUNI".equals(role)) {
            Kamar byNo = kamarManager().cariByNomor(identifier);
            if (byNo != null && byNo.getPenghuni() != null) {
                usernameAsli = byNo.getPenghuni().getUsername();
            } else {
                // cek case-insensitive username / nama
                for (Penghuni p : userManager().getSemuaPenghuni()) {
                    if (p.isAktif() && (p.getUsername().equalsIgnoreCase(identifier)
                            || p.getNama().equalsIgnoreCase(identifier))) {
                        usernameAsli = p.getUsername();
                        break;
                    }
                }
            }
        }

        User user = userManager().autentikasi(usernameAsli, password);
        if (user == null) {
            kirimError(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    "ADMIN".equals(role)
                            ? "Username atau sandi Admin salah. Default: admin / admin123."
                            : "Username/nomor kamar atau sandi Penghuni salah.");
            return;
        }
        if (!role.isEmpty() && !user.getRole().equalsIgnoreCase(role)) {
            kirimError(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    "Akun ini bukan berperan sebagai " + role + ".");
            return;
        }
        if (user instanceof Penghuni p && !p.isAktif()) {
            kirimError(resp, HttpServletResponse.SC_FORBIDDEN, "Akun penghuni ini sudah check-out (tidak aktif).");
            return;
        }

        simpanLogin(req, user);
        kirimOk(resp, req, "Login berhasil.");
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = userLogin(req);
        if (u != null) {
            u.logout();
        }
        HttpSession s = req.getSession(false);
        if (s != null) {
            s.invalidate();
        }
        kirimOk(resp, req, "Berhasil keluar.");
    }

    private void handlePassword(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = wajibLoginApi(req, resp);
        if (u == null) return;
        String lama = teks(req, "lama");
        String baru = teks(req, "baru");
        if (baru.length() < 3) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Kata sandi baru minimal 3 karakter.");
            return;
        }
        if (!userManager().ubahPassword(u, lama, baru)) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Kata sandi lama tidak sesuai.");
            return;
        }
        kirimOk(resp, req, "Kata sandi berhasil diperbarui.");
    }

    private void handleApplicant(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String nama = wajibIsi(req, "nama", "Nama lengkap");
        String noHp = wajibIsi(req, "noHp", "Nomor WhatsApp");
        String preferredRoom = teks(req, "preferredRoom");
        String baseUser = nama.toLowerCase().split("\\s+")[0].replaceAll("[^a-z0-9]", "");
        if (baseUser.isEmpty()) baseUser = "penghuni";
        String id = "APP-" + Long.toString(System.currentTimeMillis(), 36).toUpperCase();
        String catatan = preferredRoom.isEmpty() ? "Pengajuan dari halaman Login" : "Mengajukan Kamar " + preferredRoom;

        tambahApplicantDb(id, nama, baseUser, noHp, catatan);
        kirimOk(resp, req, "Pengajuan sewa berhasil dikirim.");
    }

    // =========================================================================
    // ADMIN: KAMAR & PENGHUNI
    // =========================================================================

    private void handleKamarTambah(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (wajibAdminApi(req, resp) == null) return;
        String nomor = wajibIsi(req, "nomor", "Nomor kamar");
        int lantai = (int) angka(req, "lantai", "Lantai");
        String tipe = teks(req, "tipe").toUpperCase();
        double hargaDasar = angka(req, "hargaDasar", "Harga dasar");
        if (lantai < 1 || hargaDasar <= 0) {
            throw new IllegalArgumentException("Lantai minimal 1 dan harga dasar harus lebih dari 0.");
        }
        if (kamarManager().cariByNomor(nomor) != null) {
            throw new IllegalArgumentException("Kamar " + nomor + " sudah ada.");
        }

        Kamar kamar;
        if ("VIP".equals(tipe)) {
            boolean adaAC = !"false".equalsIgnoreCase(teks(req, "adaAC"));
            boolean kmDalam = !"false".equalsIgnoreCase(teks(req, "kamarMandiDalam"));
            String bfTeks = teks(req, "biayaFasilitas");
            double biayaFasilitas = bfTeks.isEmpty() ? 400_000 : angka(req, "biayaFasilitas", "Biaya fasilitas");
            kamar = new KamarVIP(nomor, lantai, hargaDasar, StatusKamar.TERSEDIA, adaAC, kmDalam, biayaFasilitas);
        } else {
            boolean kipas = !"false".equalsIgnoreCase(teks(req, "kipasAngin"));
            kamar = new KamarReguler(nomor, lantai, hargaDasar, StatusKamar.TERSEDIA, kipas);
        }
        kamarManager().tambahKamar(kamar);
        kirimOk(resp, req, "Kamar " + nomor + " berhasil ditambahkan.");
    }

    private void handleKamarHapus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (wajibAdminApi(req, resp) == null) return;
        String nomor = wajibIsi(req, "nomor", "Nomor kamar");
        if (!kamarManager().hapusKamar(nomor)) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Kamar " + nomor + " tidak bisa dihapus (masih terisi atau tidak ditemukan).");
            return;
        }
        kirimOk(resp, req, "Kamar " + nomor + " berhasil dihapus.");
    }

    private void handleKamarStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (wajibAdminApi(req, resp) == null) return;
        String nomor = wajibIsi(req, "nomor", "Nomor kamar");
        StatusKamar status = StatusKamar.valueOf(wajibIsi(req, "status", "Status").toUpperCase());
        if (!kamarManager().ubahStatus(nomor, status)) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Status kamar tidak bisa diubah.");
            return;
        }
        kirimOk(resp, req, "Status kamar " + nomor + " diubah ke " + status.name() + ".");
    }

    private void handleKamarAssign(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Admin admin = wajibAdminApi(req, resp);
        if (admin == null) return;

        String roomNo = wajibIsi(req, "roomNo", "Nomor kamar");
        String statusAwal = teks(req, "statusAwal").toUpperCase();
        String periode = teks(req, "periode").isEmpty() ? YearMonth.now().toString() : teks(req, "periode");
        String existingUserId = teks(req, "existingUserId");

        Kamar kamar = kamarManager().cariByNomor(roomNo);
        if (kamar == null || !kamar.isTersedia()) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Kamar " + roomNo + " tidak tersedia.");
            return;
        }

        // Jalur 1: menempatkan penghuni aktif yang akunnya sudah dibuat sebelumnya
        if (!existingUserId.isEmpty()) {
            User u = userManager().cariById(existingUserId);
            if (!(u instanceof Penghuni p) || !p.isAktif()) {
                kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Penghuni aktif tidak ditemukan.");
                return;
            }
            if (kamarManager().cariKamarPenghuni(p.getIdUser()) != null) {
                kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, p.getNama() + " sudah menempati kamar lain.");
                return;
            }
            if (!kamarManager().assignPenghuni(kamar, p)) {
                kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Gagal menempatkan penghuni ke kamar " + roomNo + ".");
                return;
            }
            terbitkanTagihanAwal(admin, p, periode, statusAwal);
            notifikasiManager().kirimNotifikasi(p,
                    "Kamu telah ditempatkan di Kamar " + roomNo + " (" + kamar.getTipe() + ").");
            kirimOk(resp, req, p.getNama() + " berhasil ditempatkan di Kamar " + roomNo + ".");
            return;
        }

        // Jalur 2: buat akun penghuni baru sekaligus tempatkan ke kamar
        String nama = wajibIsi(req, "nama", "Nama penghuni");
        String username = wajibIsi(req, "username", "Username").toLowerCase().replaceAll("[^a-z0-9._]", "");
        if (username.length() < 3) {
            throw new IllegalArgumentException("Username minimal 3 karakter (huruf/angka).");
        }
        String password = teks(req, "password");
        if (password.isEmpty()) {
            password = buatPasswordAwal(username);
        } else if (password.length() < 3) {
            throw new IllegalArgumentException("Kata sandi awal minimal 3 karakter.");
        }
        String noHp = teks(req, "noHp").isEmpty() ? "-" : teks(req, "noHp");
        LocalDate tglMasuk = teks(req, "tanggalMasuk").isEmpty()
                ? LocalDate.now() : LocalDate.parse(teks(req, "tanggalMasuk"));
        int durasiBulan = teks(req, "durasiBulan").isEmpty()
                ? 12 : (int) angka(req, "durasiBulan", "Durasi sewa");
        String applicantId = teks(req, "applicantId");

        Penghuni p = new Penghuni(userManager().buatIdPenghuni(), nama, username, password, noHp, tglMasuk, durasiBulan);
        if (!userManager().registrasiPenghuni(p)) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Username @" + username + " sudah dipakai.");
            return;
        }

        if (!kamarManager().assignPenghuni(kamar, p)) {
            userManager().hapusPenghuni(p.getIdUser());
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Gagal menempatkan penghuni ke kamar " + roomNo + ".");
            return;
        }

        terbitkanTagihanAwal(admin, p, periode, statusAwal);

        if (!applicantId.isEmpty()) {
            hapusApplicantDb(applicantId);
        }

        notifikasiManager().kirimNotifikasi(p,
                "Selamat datang di Kamar " + roomNo + "! Akun penghuni kamu sudah aktif (@" + username + ").");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("message", nama + " berhasil dibuatkan akun & ditempatkan di Kamar " + roomNo + ".");
        body.put("createdAccount", mapCreatedAccount(p, password, roomNo));
        body.put("state", bangunState(req));
        kirimJson(resp, HttpServletResponse.SC_OK, body);
    }

    private void handlePenghuniTambah(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Admin admin = wajibAdminApi(req, resp);
        if (admin == null) return;

        String nama = wajibIsi(req, "nama", "Nama lengkap");
        String username = wajibIsi(req, "username", "Username").toLowerCase().replaceAll("[^a-z0-9._]", "");
        if (username.length() < 3) {
            throw new IllegalArgumentException("Username minimal 3 karakter (huruf/angka).");
        }
        String password = teks(req, "password");
        if (password.isEmpty()) {
            password = buatPasswordAwal(username);
        } else if (password.length() < 3) {
            throw new IllegalArgumentException("Kata sandi awal minimal 3 karakter.");
        }
        String noHp = teks(req, "noHp").isEmpty() ? "-" : teks(req, "noHp");
        LocalDate tglMasuk = teks(req, "tanggalMasuk").isEmpty()
                ? LocalDate.now() : LocalDate.parse(teks(req, "tanggalMasuk"));
        int durasiBulan = teks(req, "durasiBulan").isEmpty()
                ? 12 : (int) angka(req, "durasiBulan", "Durasi sewa");
        String roomNo = teks(req, "roomNo");
        String statusAwal = teks(req, "statusAwal").toUpperCase();
        String periode = teks(req, "periode").isEmpty() ? YearMonth.now().toString() : teks(req, "periode");
        String applicantId = teks(req, "applicantId");

        Kamar kamar = null;
        if (!roomNo.isEmpty()) {
            kamar = kamarManager().cariByNomor(roomNo);
            if (kamar == null || !kamar.isTersedia()) {
                kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Kamar " + roomNo + " tidak tersedia.");
                return;
            }
        }

        Penghuni p = new Penghuni(userManager().buatIdPenghuni(), nama, username, password, noHp, tglMasuk, durasiBulan);
        if (!userManager().registrasiPenghuni(p)) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Username @" + username + " sudah dipakai.");
            return;
        }

        if (kamar != null) {
            kamarManager().assignPenghuni(kamar, p);
            terbitkanTagihanAwal(admin, p, periode, statusAwal);
            notifikasiManager().kirimNotifikasi(p,
                    "Selamat datang di Kamar " + roomNo + "! Akun penghuni kamu sudah aktif (@" + username + ").");
        } else {
            notifikasiManager().kirimNotifikasi(p,
                    "Akun penghuni KosKu kamu sudah aktif (@" + username + "). Menunggu penempatan kamar oleh Admin.");
        }

        if (!applicantId.isEmpty()) {
            hapusApplicantDb(applicantId);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("message", kamar != null
                ? "Akun " + nama + " dibuat & ditempatkan di Kamar " + roomNo + "."
                : "Akun penghuni " + nama + " berhasil dibuat.");
        body.put("createdAccount", mapCreatedAccount(p, password, kamar != null ? kamar.getNomorKamar() : null));
        body.put("state", bangunState(req));
        kirimJson(resp, HttpServletResponse.SC_OK, body);
    }

    private void handlePenghuniHapus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Admin admin = wajibAdminApi(req, resp);
        if (admin == null) return;

        String idUser = wajibIsi(req, "idUser", "ID Penghuni");
        User target = userManager().cariById(idUser);
        if (!(target instanceof Penghuni p)) {
            kirimError(resp, HttpServletResponse.SC_NOT_FOUND, "Penghuni tidak ditemukan.");
            return;
        }

        // Jika masih menempati kamar, kosongkan kamar terlebih dulu agar status kamar kembali TERSEDIA
        Kamar kamar = kamarManager().cariKamarPenghuni(p.getIdUser());
        String infoKamar = "";
        if (kamar != null) {
            kamarManager().checkOut(kamar);
            infoKamar = " dan Kamar " + kamar.getNomorKamar() + " dikosongkan";
        }

        if (!userManager().hapusPenghuni(p.getIdUser())) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Gagal menghapus penghuni.");
            return;
        }

        // Sinkronkan semua Manager dari MySQL agar efek FK ON DELETE CASCADE ikut bersih di memori
        AppListener.sinkronkanDariDb(getServletContext());
        User adminSegar = userManager().cariById(admin.getIdUser());
        if (adminSegar != null) {
            simpanLogin(req, adminSegar);
        }

        kirimOk(resp, req, "Penghuni " + p.getNama() + " berhasil dihapus permanen" + infoKamar + ".");
    }

    private void terbitkanTagihanAwal(Admin admin, Penghuni p, String periode, String statusAwal) {
        tagihanManager().buatTagihanBulanan(periode);
        if ("LUNAS".equals(statusAwal)) {
            for (Tagihan t : tagihanManager().getTagihanPenghuni(p.getIdUser())) {
                if (t.getPeriode().equals(periode) && t.getStatus() == StatusTagihan.BELUM_BAYAR) {
                    Pembayaran bayar = tagihanManager().bayarTagihan(t, new Tunai(t.hitungTotal()));
                    if (bayar != null) {
                        tagihanManager().verifikasiPembayaran(admin, bayar.getIdPembayaran());
                    }
                }
            }
        }
    }

    private Map<String, Object> mapCreatedAccount(Penghuni p, String plainPassword, String roomNo) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getIdUser());
        m.put("nama", p.getNama());
        m.put("username", p.getUsername());
        m.put("password", plainPassword);
        m.put("noHp", p.getNoHp());
        m.put("roomNo", roomNo);
        m.put("durasiBulan", p.getDurasiBulan());
        m.put("periodeMulai", FMT_TGL_PANJANG.format(p.getTanggalMasuk()));
        m.put("periodeAkhir", FMT_TGL_PANJANG.format(p.getTanggalBerakhir()));
        return m;
    }

    private static String buatPasswordAwal(String username) {
        int angka = 1000 + Math.abs((username + System.nanoTime()).hashCode() % 9000);
        return "kosku-" + angka;
    }

    private void handleKamarCheckout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (wajibAdminApi(req, resp) == null) return;
        String roomNo = wajibIsi(req, "roomNo", "Nomor kamar");
        Kamar kamar = kamarManager().cariByNomor(roomNo);
        if (kamar == null || kamar.getPenghuni() == null) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Kamar " + roomNo + " sudah kosong.");
            return;
        }
        String nama = kamar.getPenghuni().getNama();
        kamarManager().checkOut(kamar);
        kirimOk(resp, req, "Kamar " + roomNo + " dikosongkan (" + nama + " check-out).");
    }

    // =========================================================================
    // TAGIHAN & PEMBAYARAN
    // =========================================================================

    private void handleTagihanGenerate(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (wajibAdminApi(req, resp) == null) return;
        String periode = teks(req, "periode").isEmpty() ? YearMonth.now().toString() : teks(req, "periode");
        int jumlah = tagihanManager().buatTagihanBulanan(periode);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("created", jumlah);
        body.put("message", jumlah > 0
                ? jumlah + " tagihan periode " + formatPeriode(periode) + " berhasil diterbitkan."
                : "Semua kamar terisi sudah memiliki tagihan untuk " + formatPeriode(periode) + ".");
        body.put("state", bangunState(req));
        kirimJson(resp, HttpServletResponse.SC_OK, body);
    }

    private void handleTagihanBayar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Penghuni p = wajibPenghuniApi(req, resp);
        if (p == null) return;

        String idTagihan = wajibIsi(req, "idTagihan", "ID Tagihan");
        String metode = wajibIsi(req, "metode", "Metode pembayaran").toUpperCase();
        Tagihan t = tagihanManager().cariTagihan(idTagihan);
        if (t == null || !t.getIdPenghuni().equals(p.getIdUser())) {
            kirimError(resp, HttpServletResponse.SC_NOT_FOUND, "Tagihan tidak ditemukan.");
            return;
        }
        if (t.getStatus() != StatusTagihan.BELUM_BAYAR) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Tagihan ini sudah dibayar atau sedang diverifikasi.");
            return;
        }

        PaymentMethod pm = buatMetodeBayar(req, metode, t, p);
        Pembayaran bayar = tagihanManager().bayarTagihan(t, pm);
        if (bayar == null) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Pembayaran gagal diproses. Periksa data pembayaran.");
            return;
        }

        notifikasiManager().kirimNotifikasi(p,
                "Konfirmasi pembayaran " + pm.getNamaMetode() + " untuk " + formatPeriode(t.getPeriode())
                        + " sebesar " + formatRupiah(bayar.getTotalDibayar()) + " sedang menunggu verifikasi Admin.");

        kirimOk(resp, req, "Konfirmasi pembayaran terkirim ke Admin untuk diverifikasi!");
    }

    private PaymentMethod buatMetodeBayar(HttpServletRequest req, String metode, Tagihan t, Penghuni p) {
        return switch (metode) {
            case "TUNAI" -> new Tunai(t.hitungTotal());
            case "TRANSFER_BCA", "TRANSFER" -> {
                Map<String, String> info = bacaKosSettings();
                String bank = teks(req, "namaBank").isEmpty()
                        ? info.getOrDefault("bank_nama", "BCA") : teks(req, "namaBank");
                String rek = teks(req, "noRekening").isEmpty()
                        ? info.getOrDefault("bank_rekening", "8820-1145-90") : teks(req, "noRekening");
                String ref = teks(req, "noReferensi").isEmpty()
                        ? "REF-" + t.getNomorKamar() + "-" + Long.toString(System.currentTimeMillis(), 36).toUpperCase()
                        : teks(req, "noReferensi");
                yield new TransferBank(bank, rek, ref);
            }
            case "QRIS", "EWALLET" -> {
                String provider = teks(req, "provider").isEmpty() ? "QRIS / E-Wallet" : teks(req, "provider");
                String rawHp = teks(req, "noAkun").isEmpty() ? p.getNoHp() : teks(req, "noAkun");
                String digits = rawHp == null ? "" : rawHp.replaceAll("[^0-9]", "");
                if (!digits.matches("08\\d{8,11}")) {
                    digits = "081200000000";
                }
                yield new EWallet(provider, digits);
            }
            default -> throw new IllegalArgumentException("Metode pembayaran tidak dikenal: " + metode);
        };
    }

    private void handleTagihanVerifikasi(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Admin admin = wajibAdminApi(req, resp);
        if (admin == null) return;
        Pembayaran bayar = cariPembayaranDariRequest(req);
        if (bayar == null || !tagihanManager().verifikasiPembayaran(admin, bayar.getIdPembayaran())) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Pembayaran tidak ditemukan atau tidak sedang menunggu verifikasi.");
            return;
        }
        User u = userManager().cariById(bayar.getTagihan().getIdPenghuni());
        if (u != null) {
            notifikasiManager().kirimNotifikasi(u,
                    "Pembayaran sewa kamar " + bayar.getTagihan().getNomorKamar() + " periode "
                            + formatPeriode(bayar.getTagihan().getPeriode()) + " telah diverifikasi LUNAS.");
        }
        kirimOk(resp, req, "Pembayaran kamar " + bayar.getTagihan().getNomorKamar() + " diverifikasi Lunas!");
    }

    private void handleTagihanTolak(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Admin admin = wajibAdminApi(req, resp);
        if (admin == null) return;
        Pembayaran bayar = cariPembayaranDariRequest(req);
        if (bayar == null) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Pembayaran tidak ditemukan.");
            return;
        }
        Tagihan t = bayar.getTagihan();
        if (!tagihanManager().tolakPembayaran(admin, bayar.getIdPembayaran())) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Pembayaran gagal ditolak.");
            return;
        }
        User u = userManager().cariById(t.getIdPenghuni());
        if (u != null) {
            notifikasiManager().kirimNotifikasi(u,
                    "Bukti bayar periode " + formatPeriode(t.getPeriode())
                            + " belum dapat diverifikasi. Mohon konfirmasi ulang.");
        }
        kirimOk(resp, req, "Bukti bayar kamar " + t.getNomorKamar() + " ditolak.");
    }

    private void handleTagihanBayarTunai(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Admin admin = wajibAdminApi(req, resp);
        if (admin == null) return;
        String idTagihan = wajibIsi(req, "idTagihan", "ID Tagihan");
        Tagihan t = tagihanManager().cariTagihan(idTagihan);
        if (t == null || t.getStatus() != StatusTagihan.BELUM_BAYAR) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Tagihan tidak ditemukan atau sudah dibayar.");
            return;
        }
        Pembayaran bayar = tagihanManager().bayarTagihan(t, new Tunai(t.hitungTotal()));
        if (bayar == null || !tagihanManager().verifikasiPembayaran(admin, bayar.getIdPembayaran())) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Gagal mencatat pembayaran tunai.");
            return;
        }
        User u = userManager().cariById(t.getIdPenghuni());
        if (u != null) {
            notifikasiManager().kirimNotifikasi(u,
                    "Pembayaran tunai kamar " + t.getNomorKamar() + " periode "
                            + formatPeriode(t.getPeriode()) + " telah dicatat LUNAS oleh Admin.");
        }
        kirimOk(resp, req, "Pembayaran tunai kamar " + t.getNomorKamar() + " dicatat Lunas!");
    }

    // =========================================================================
    // TIKET KOMPLAIN & LAYANAN
    // =========================================================================

    private void handleTiketKomplain(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Penghuni p = wajibPenghuniApi(req, resp);
        if (p == null) return;
        Kamar k = kamarManager().cariKamarPenghuni(p.getIdUser());
        String judul = wajibIsi(req, "judul", "Judul kerusakan");
        String deskripsi = wajibIsi(req, "deskripsi", "Detail keluhan");
        String prioritas = teks(req, "prioritas").toUpperCase();
        String lokasi = teks(req, "lokasi").isEmpty()
                ? (k != null ? "Kamar " + k.getNomorKamar() : "Area Kos")
                : teks(req, "lokasi");
        int tingkat = "DARURAT".equals(prioritas) ? 5 : 2;

        String id = tiketManager().buatIdTiket();
        tiketManager().buatTiket(new KomplainKerusakan(id, p, judul + " — " + deskripsi, lokasi, tingkat));
        kirimOk(resp, req, "Komplain kerusakan terkirim ke Admin Kos!");
    }

    private void handleTiketLayanan(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Penghuni p = wajibPenghuniApi(req, resp);
        if (p == null) return;
        String jenisLayanan = wajibIsi(req, "jenisLayanan", "Jenis layanan");
        double biaya = teks(req, "biaya").isEmpty() ? 0 : angka(req, "biaya", "Biaya layanan");
        String deskripsi = teks(req, "deskripsi").isEmpty()
                ? "Permintaan layanan " + jenisLayanan : teks(req, "deskripsi");
        String jadwalTeks = teks(req, "jadwal");
        LocalDate jadwal = jadwalTeks.isEmpty() ? LocalDate.now().plusDays(1) : LocalDate.parse(jadwalTeks);

        String id = tiketManager().buatIdTiket();
        tiketManager().buatTiket(new PermintaanLayanan(id, p, deskripsi, jenisLayanan, biaya, jadwal));
        kirimOk(resp, req, "Pesanan \"" + jenisLayanan + "\" terkirim ke Admin Kos!");
    }

    private void handleTiketStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Admin admin = wajibAdminApi(req, resp);
        if (admin == null) return;
        String id = wajibIsi(req, "idTiket", "ID Tiket");
        String status = wajibIsi(req, "status", "Status").toUpperCase();
        Tiket t = tiketManager().cariById(id);
        if (t == null) {
            kirimError(resp, HttpServletResponse.SC_NOT_FOUND, "Tiket tidak ditemukan.");
            return;
        }

        String msg;
        switch (status) {
            case "DIPROSES" -> msg = tiketManager().prosesTiket(id);
            case "SELESAI" -> {
                admin.tutupTiket(t);
                tiketManager().simpan();
                msg = "Tiket " + id + " ditandai selesai.";
            }
            case "DITOLAK" -> {
                if (!tiketManager().ubahStatus(id, StatusTiket.DITOLAK)) {
                    kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Tiket " + id + " tidak dapat ditolak.");
                    return;
                }
                msg = "Tiket " + id + " ditolak.";
            }
            default -> throw new IllegalArgumentException("Status tiket tidak valid: " + status);
        }

        notifikasiManager().kirimNotifikasi(t.getPengaju(),
                "Status tiket " + id + " (" + t.getJenis() + ") diperbarui menjadi " + t.getStatus().getLabel() + ".");
        kirimOk(resp, req, msg);
    }

    private void handleTiketBatal(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Penghuni p = wajibPenghuniApi(req, resp);
        if (p == null) return;
        String id = wajibIsi(req, "idTiket", "ID Tiket");
        Tiket t = tiketManager().cariById(id);
        if (t == null || !t.getPengaju().getIdUser().equals(p.getIdUser())) {
            kirimError(resp, HttpServletResponse.SC_NOT_FOUND, "Tiket tidak ditemukan.");
            return;
        }
        if (t.getStatus() != StatusTiket.DIAJUKAN || !tiketManager().ubahStatus(id, StatusTiket.DITOLAK)) {
            kirimError(resp, HttpServletResponse.SC_BAD_REQUEST, "Hanya tiket berstatus Diajukan yang dapat dibatalkan.");
            return;
        }
        kirimOk(resp, req, "Tiket " + id + " dibatalkan.");
    }

    // =========================================================================
    // NOTIFIKASI
    // =========================================================================

    private void handleBroadcast(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (wajibAdminApi(req, resp) == null) return;
        String judul = wajibIsi(req, "judul", "Judul pengumuman");
        String pesan = wajibIsi(req, "pesan", "Isi pesan");
        List<String> idAktif = userManager().getSemuaPenghuni().stream()
                .filter(Penghuni::isAktif).map(Penghuni::getIdUser).toList();
        int terkirim = notifikasiManager().kirimPengumuman(judul, pesan, idAktif);
        kirimOk(resp, req, "Pengumuman terkirim ke " + terkirim + " penghuni!");
    }

    private void handlePengingat(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (wajibAdminApi(req, resp) == null) return;
        String roomNo = teks(req, "roomNo");
        if (!roomNo.isEmpty()) {
            Kamar k = kamarManager().cariByNomor(roomNo);
            if (k == null || k.getPenghuni() == null) {
                kirimError(resp, HttpServletResponse.SC_NOT_FOUND, "Penghuni kamar " + roomNo + " tidak ditemukan.");
                return;
            }
            String pesan = teks(req, "pesan");
            if (pesan.isEmpty()) {
                pesan = "Halo " + k.getPenghuni().getNama() + ", tagihan sewa kamar " + roomNo + " menunggu pembayaran.";
            }
            notifikasiManager().kirimNotifikasi(k.getPenghuni(), pesan);
            kirimOk(resp, req, "Pengingat terkirim ke " + k.getPenghuni().getNama() + " (Kamar " + roomNo + ").");
            return;
        }
        int n = notifikasiManager().kirimPengingatTagihan(tagihanManager());
        kirimOk(resp, req, n > 0
                ? n + " pengingat tagihan terkirim!"
                : "Tidak ada pengingat baru (tidak ada tunggakan atau sudah dikirim hari ini).");
    }

    private void handleBacaSemua(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Penghuni p = wajibPenghuniApi(req, resp);
        if (p == null) return;
        notifikasiManager().tandaiSemuaDibaca(p.getIdUser());
        kirimOk(resp, req, "Semua notifikasi ditandai sudah dibaca.");
    }

    // =========================================================================
    // RESET DEMO (Admin)
    // =========================================================================

    private void handleResetDemo(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (wajibAdminApi(req, resp) == null) return;
        DatabaseInit.kosongkanSemuaTabel();
        AppListener.muatSemuaManager(getServletContext());
        // Tetap login sebagai admin default setelah reset
        User adminBaru = userManager().cariById("A001");
        if (adminBaru != null) {
            simpanLogin(req, adminBaru);
        }
        kirimOk(resp, req, "Data demo KosKu dikembalikan ke awal.");
    }

    // =========================================================================
    // SERIALISASI STATE (Role-Scoped)
    // =========================================================================

    private Map<String, Object> bangunState(HttpServletRequest req) {
        User login = userLogin(req);
        YearMonth sekarang = YearMonth.now();
        String periodeAktifKey = sekarang.toString();

        Map<String, Object> state = new LinkedHashMap<>();
        state.put("periodeAktif", formatPeriode(periodeAktifKey));
        state.put("activePeriodKey", periodeAktifKey);
        state.put("activeYear", sekarang.getYear());
        state.put("activeMonth", sekarang.getMonthValue() - 1);

        // Info kos & master data dari MySQL (bukan tempelan HTML/JS)
        Map<String, String> kosInfo = bacaKosSettings();
        state.put("kosInfo", kosInfo);
        state.put("serviceCatalog", bacaLayananKatalog());
        state.put("paymentMethods", bacaMetodePembayaran());

        // Info kontak admin (tanpa password)
        User adminUser = userManager().cariById("A001");
        Map<String, Object> adminInfo = new LinkedHashMap<>();
        adminInfo.put("nama", adminUser != null ? adminUser.getNama() : "Admin KosKu");
        adminInfo.put("username", adminUser != null ? adminUser.getUsername() : "admin");
        adminInfo.put("noHp", adminUser != null ? adminUser.getNoHp() : "080000000000");
        adminInfo.put("jabatan", "Pemilik & Pengelola " + kosInfo.getOrDefault("nama_kos", "KosKu"));
        state.put("adminAccount", adminInfo);

        // Session info
        if (login == null) {
            state.put("session", null);
            state.put("rooms", kamarKosongPublik());
            state.put("notifications", List.of());
            state.put("pendingApplicants", List.of());
            state.put("tenants", List.of());
            state.put("demoAccounts", demoAccountsPublik());
            return state;
        }

        Map<String, Object> sess = new LinkedHashMap<>();
        sess.put("role", login.getRole());
        sess.put("idUser", login.getIdUser());
        sess.put("nama", login.getNama());
        sess.put("username", login.getUsername());
        sess.put("noHp", login.getNoHp());
        sess.put("menu", login.tampilkanMenu());
        if (login instanceof Penghuni p) {
            Kamar k = kamarManager().cariKamarPenghuni(p.getIdUser());
            sess.put("roomNo", k != null ? k.getNomorKamar() : null);
        }
        state.put("session", sess);

        // Daftar kamar sesuai role
        List<Kamar> sumberKamar;
        if (login instanceof Admin) {
            sumberKamar = kamarManager().getSemuaKamar();
            sumberKamar.sort(Comparator.comparingInt(Kamar::getLantai).thenComparing(Kamar::getNomorKamar));
        } else {
            Kamar milik = kamarManager().cariKamarPenghuni(login.getIdUser());
            sumberKamar = milik != null ? List.of(milik) : List.of();
        }

        // Indeks pembayaran per idTagihan supaya cepat
        Map<String, Pembayaran> bayarByTagihan = new LinkedHashMap<>();
        for (Pembayaran b : tagihanManager().getSemuaPembayaran()) {
            bayarByTagihan.put(b.getTagihan().getIdTagihan(), b);
        }

        List<Map<String, Object>> roomsJson = new ArrayList<>();
        for (Kamar k : sumberKamar) {
            roomsJson.add(mapKamar(k, periodeAktifKey, bayarByTagihan));
        }
        state.put("rooms", roomsJson);

        // Notifikasi
        if (login instanceof Penghuni p) {
            Kamar milik = kamarManager().cariKamarPenghuni(p.getIdUser());
            String roomNo = milik != null ? milik.getNomorKamar() : "";
            List<Map<String, Object>> notifJson = new ArrayList<>();
            for (Notifikasi n : notifikasiManager().getNotifikasi(p)) {
                Map<String, Object> nm = new LinkedHashMap<>();
                nm.put("id", n.getId());
                nm.put("targetRoom", roomNo);
                nm.put("kategori", n.getJenis().getLabel());
                nm.put("judul", n.getJudul());
                nm.put("pesan", n.getPesan());
                nm.put("waktu", FMT_WAKTU.format(n.getWaktu()));
                nm.put("isRead", n.isSudahDibaca());
                notifJson.add(nm);
            }
            state.put("notifications", notifJson);
            state.put("pendingApplicants", List.of());
            state.put("tenants", List.of());
        } else {
            state.put("notifications", List.of());
            state.put("pendingApplicants", mapApplicants());
            state.put("tenants", mapSemuaPenghuni());
        }

        state.put("demoAccounts", demoAccountsPublik());
        return state;
    }

    private Map<String, Object> mapKamar(Kamar k, String periodeAktifKey, Map<String, Pembayaran> bayarByTagihan) {
        Map<String, Object> rm = new LinkedHashMap<>();
        rm.put("nomor", k.getNomorKamar());
        rm.put("lantai", k.getLantai());
        rm.put("tipe", k.getTipe());
        rm.put("statusKamar", k.getStatus().name());
        rm.put("hargaDasar", k.getHargaDasar());
        rm.put("hargaSewa", k.hitungHargaSewa());
        rm.put("fasilitas", Arrays.stream(k.getFasilitas().split(",")).map(String::trim).toList());

        Penghuni p = k.getPenghuni();
        if (p == null) {
            rm.put("penghuni", null);
            rm.put("tickets", List.of());
            rm.put("tagihan", null);
            rm.put("riwayatTagihan", List.of());
            rm.put("extraBills", List.of());
            return rm;
        }

        Map<String, Object> pm = new LinkedHashMap<>();
        pm.put("id", p.getIdUser());
        pm.put("nama", p.getNama());
        pm.put("username", p.getUsername());
        pm.put("noHp", p.getNoHp());
        pm.put("durasiBulan", p.getDurasiBulan());
        pm.put("periodeMulai", FMT_TGL_PANJANG.format(p.getTanggalMasuk()));
        pm.put("periodeAkhir", FMT_TGL_PANJANG.format(p.getTanggalBerakhir()));
        rm.put("penghuni", pm);

        // Tiket milik penghuni
        List<Map<String, Object>> ticketsJson = new ArrayList<>();
        for (Tiket t : tiketManager().getTiketByPenghuni(p)) {
            ticketsJson.add(mapTiket(t));
        }
        rm.put("tickets", ticketsJson);

        // Semua tagihan penghuni: pisahkan tagihan bulan aktif vs lainnya
        List<Tagihan> semuaTagihan = new ArrayList<>(tagihanManager().getTagihanPenghuni(p.getIdUser()));
        semuaTagihan.sort(Comparator.comparing(Tagihan::getPeriode).reversed());

        Map<String, Object> tagihanAktif = null;
        List<Map<String, Object>> riwayatLunas = new ArrayList<>();
        List<Map<String, Object>> extraBills = new ArrayList<>();

        for (Tagihan t : semuaTagihan) {
            Map<String, Object> tm = mapTagihan(t, bayarByTagihan.get(t.getIdTagihan()));
            if (tagihanAktif == null && t.getPeriode().equals(periodeAktifKey)) {
                tagihanAktif = tm;
            } else {
                extraBills.add(tm);
                if (t.getStatus() == StatusTagihan.LUNAS) {
                    riwayatLunas.add(tm);
                }
            }
        }
        // Kalau bulan aktif belum terbit tapi ada tagihan lain, jangan paksa tagihanAktif ke bulan lain
        rm.put("tagihan", tagihanAktif);
        rm.put("riwayatTagihan", riwayatLunas);
        rm.put("extraBills", extraBills);
        return rm;
    }

    private Map<String, Object> mapTiket(Tiket t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getIdTiket());
        m.put("kategori", t.getJenis());
        m.put("status", t.getStatus().name());
        m.put("waktu", FMT_TGL_PENDEK.format(t.getTanggalBuat()));

        if (t instanceof KomplainKerusakan kk) {
            String desc = kk.getDeskripsi();
            String judul = desc;
            String detail = desc;
            int sep = desc.indexOf(" — ");
            if (sep > 0) {
                judul = desc.substring(0, sep);
                detail = desc.substring(sep + 3);
            }
            m.put("judul", judul);
            m.put("deskripsi", detail);
            m.put("lokasi", kk.getLokasi());
            m.put("tingkatKerusakan", kk.getTingkatKerusakan());
            m.put("prioritas", kk.getTingkatKerusakan() >= 4 ? "DARURAT" : "NORMAL");
            m.put("biaya", 0);
        } else if (t instanceof PermintaanLayanan pl) {
            m.put("judul", pl.getJenisLayanan());
            m.put("deskripsi", pl.getDeskripsi());
            m.put("jadwal", FMT_TGL_PENDEK.format(pl.getJadwal()));
            m.put("prioritas", "NORMAL");
            m.put("biaya", pl.getBiaya());
        } else {
            m.put("judul", t.getJenis());
            m.put("deskripsi", t.getDeskripsi());
            m.put("prioritas", "NORMAL");
            m.put("biaya", 0);
        }
        return m;
    }

    private Map<String, Object> mapTagihan(Tagihan t, Pembayaran bayar) {
        YearMonth ym = YearMonth.parse(t.getPeriode());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getIdTagihan());
        m.put("idPembayaran", bayar != null ? bayar.getIdPembayaran() : null);
        m.put("periodKey", t.getPeriode());
        m.put("year", ym.getYear());
        m.put("monthIdx", ym.getMonthValue() - 1);
        m.put("periode", formatPeriode(t.getPeriode()));
        m.put("jatuhTempo", FMT_TGL_PENDEK.format(t.getJatuhTempo()));
        m.put("nominal", t.getNominalSewa());
        m.put("denda", t.hitungDenda());
        m.put("totalTagihan", t.hitungTotal());
        m.put("terlambat", t.isTerlambat());
        m.put("biayaAdmin", bayar != null ? bayar.getBiayaAdmin() : 0);
        m.put("totalDibayar", bayar != null ? bayar.getTotalDibayar() : t.hitungTotal());
        m.put("status", t.getStatus() == StatusTagihan.MENUNGGU_VERIFIKASI
                ? "PERLU_VERIFIKASI" : t.getStatus().name());
        m.put("metode", bayar != null ? bayar.getMetode() : null);
        m.put("detailMetode", bayar != null ? bayar.getDetail() : null);
        m.put("tanggalBayar", bayar != null ? FMT_TGL_PENDEK.format(bayar.getTanggalBayar()) : null);
        m.put("kodeBayar", bayar != null ? bayar.getIdPembayaran() : null);
        m.put("struk", bayar != null ? bayar.cetakStruk() : null);
        return m;
    }

    private List<Map<String, Object>> kamarKosongPublik() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Kamar k : kamarManager().cariKamarKosong()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("nomor", k.getNomorKamar());
            m.put("lantai", k.getLantai());
            m.put("tipe", k.getTipe());
            m.put("hargaSewa", k.hitungHargaSewa());
            m.put("penghuni", null);
            list.add(m);
        }
        return list;
    }

    private List<Map<String, Object>> demoAccountsPublik() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Penghuni p : userManager().getSemuaPenghuni()) {
            if (!p.isAktif()) continue;
            Kamar k = kamarManager().cariKamarPenghuni(p.getIdUser());
            if (k != null) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("username", p.getUsername());
                m.put("nama", p.getNama());
                m.put("roomNo", k.getNomorKamar());
                m.put("tipe", k.getTipe());
                list.add(m);
                if (list.size() >= 3) break;
            }
        }
        return list;
    }

    private List<Map<String, Object>> mapSemuaPenghuni() {
        List<Map<String, Object>> list = new ArrayList<>();
        List<Penghuni> semua = new ArrayList<>(userManager().getSemuaPenghuni());
        semua.sort(Comparator.comparing(Penghuni::isAktif).reversed().thenComparing(Penghuni::getNama));
        for (Penghuni p : semua) {
            Kamar k = kamarManager().cariKamarPenghuni(p.getIdUser());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.getIdUser());
            m.put("nama", p.getNama());
            m.put("username", p.getUsername());
            m.put("noHp", p.getNoHp());
            m.put("aktif", p.isAktif());
            m.put("roomNo", k != null ? k.getNomorKamar() : null);
            m.put("roomTipe", k != null ? k.getTipe() : null);
            m.put("durasiBulan", p.getDurasiBulan());
            m.put("tanggalMasuk", p.getTanggalMasuk().toString());
            m.put("tanggalKeluar", p.getTanggalKeluar() != null ? FMT_TGL_PENDEK.format(p.getTanggalKeluar()) : null);
            m.put("periodeMulai", FMT_TGL_PANJANG.format(p.getTanggalMasuk()));
            m.put("periodeAkhir", FMT_TGL_PANJANG.format(p.getTanggalBerakhir()));
            list.add(m);
        }
        return list;
    }

    private List<Map<String, Object>> bacaLayananKatalog() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, nama, harga, estimasi, icon FROM layanan_katalog WHERE aktif = TRUE ORDER BY urutan, id";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", rs.getString("id"));
                m.put("nama", rs.getString("nama"));
                m.put("harga", rs.getDouble("harga"));
                m.put("estimasi", rs.getString("estimasi"));
                m.put("icon", rs.getString("icon"));
                list.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Gagal membaca layanan_katalog: " + e.getMessage());
        }
        return list;
    }

    private List<Map<String, Object>> bacaMetodePembayaran() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, nama, short_name, detail, tipe_biaya, biaya_nilai, biaya_min "
                + "FROM metode_pembayaran WHERE aktif = TRUE ORDER BY urutan, id";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", rs.getString("id"));
                m.put("nama", rs.getString("nama"));
                m.put("shortName", rs.getString("short_name"));
                m.put("detail", rs.getString("detail"));
                m.put("tipeBiaya", rs.getString("tipe_biaya"));
                m.put("biayaNilai", rs.getDouble("biaya_nilai"));
                m.put("biayaMin", rs.getDouble("biaya_min"));
                list.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Gagal membaca metode_pembayaran: " + e.getMessage());
        }
        return list;
    }

    private Map<String, String> bacaKosSettings() {
        Map<String, String> map = new LinkedHashMap<>();
        String sql = "SELECT kunci, nilai FROM kos_settings";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("kunci"), rs.getString("nilai"));
            }
        } catch (SQLException e) {
            System.err.println("Gagal membaca kos_settings: " + e.getMessage());
        }
        return map;
    }

    // =========================================================================
    // HELPER APPLICANTS (MySQL), AUTH API & JSON RESPONSE
    // =========================================================================

    private void tambahApplicantDb(String id, String nama, String username, String noHp, String catatan) {
        String sql = "INSERT INTO applicants (id, nama, username, no_hp, catatan) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, username);
            ps.setString(4, noHp);
            ps.setString(5, catatan);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan pengajuan calon penghuni", e);
        }
    }

    private void hapusApplicantDb(String id) {
        String sql = "DELETE FROM applicants WHERE id = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Gagal menghapus applicant " + id + ": " + e.getMessage());
        }
    }

    private List<Map<String, Object>> mapApplicants() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT id, nama, username, no_hp, catatan FROM applicants ORDER BY dibuat_pada DESC";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", rs.getString("id"));
                m.put("nama", rs.getString("nama"));
                m.put("username", rs.getString("username"));
                m.put("noHp", rs.getString("no_hp"));
                m.put("catatan", rs.getString("catatan"));
                list.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Gagal membaca tabel applicants: " + e.getMessage());
        }
        return list;
    }

    private Pembayaran cariPembayaranDariRequest(HttpServletRequest req) {
        String idBayar = teks(req, "idPembayaran");
        if (!idBayar.isEmpty()) {
            return tagihanManager().cariPembayaran(idBayar);
        }
        String idTagihan = teks(req, "idTagihan");
        if (!idTagihan.isEmpty()) {
            for (Pembayaran b : tagihanManager().getSemuaPembayaran()) {
                if (b.getTagihan().getIdTagihan().equals(idTagihan)) {
                    return b;
                }
            }
        }
        return null;
    }

    private User wajibLoginApi(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = userLogin(req);
        if (u == null) {
            kirimError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Silakan login terlebih dahulu.");
        }
        return u;
    }

    private Admin wajibAdminApi(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = wajibLoginApi(req, resp);
        if (u == null) return null;
        if (!(u instanceof Admin a)) {
            kirimError(resp, HttpServletResponse.SC_FORBIDDEN, "Aksi ini khusus Admin.");
            return null;
        }
        return a;
    }

    private Penghuni wajibPenghuniApi(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = wajibLoginApi(req, resp);
        if (u == null) return null;
        if (!(u instanceof Penghuni p)) {
            kirimError(resp, HttpServletResponse.SC_FORBIDDEN, "Aksi ini khusus Penghuni.");
            return null;
        }
        return p;
    }

    private void kirimOk(HttpServletResponse resp, HttpServletRequest req, String message) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("message", message);
        body.put("state", bangunState(req));
        kirimJson(resp, HttpServletResponse.SC_OK, body);
    }

    private void kirimError(HttpServletResponse resp, int status, String message) throws IOException {
        kirimJson(resp, status, Map.of("ok", false, "error", message == null ? "Terjadi kesalahan." : message));
    }

    private void kirimJson(HttpServletResponse resp, int status, Object payload) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json; charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.getWriter().write(JsonUtil.toJson(payload));
    }

    private static String pathInfo(HttpServletRequest req) {
        String p = req.getPathInfo();
        return p == null ? "" : p;
    }

    private static String formatPeriode(String yyyyMm) {
        YearMonth ym = YearMonth.parse(yyyyMm);
        return NAMA_BULAN[ym.getMonthValue() - 1] + " " + ym.getYear();
    }

    private static String formatRupiah(double nilai) {
        return "Rp" + java.text.NumberFormat.getInstance(ID_LOCALE).format(Math.round(nilai));
    }
}
