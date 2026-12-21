package com.kosku.web;

import com.kosku.auth.Admin;
import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.auth.UserManager;
import com.kosku.kamar.KamarManager;
import com.kosku.laporan.NotifikasiManager;
import com.kosku.tagihan.TagihanManager;
import com.kosku.tiket.TiketManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Induk semua servlet KosKu (inheritance).
 * Isinya hal yang dipakai berulang di tiap servlet: cek login & role, ambil manager,
 * pesan sukses/error, menu navigasi, dan forward ke JSP.
 */
public abstract class BaseServlet extends HttpServlet {
    private static final String SESSION_USER = "user";
    private static final String FLASH_PESAN = "flashPesan";
    private static final String FLASH_ERROR = "flashError";

    // label menu dari User.tampilkanMenu() -> URL halaman
    private static final Map<String, String> URL_MENU = Map.ofEntries(
            Map.entry("Beranda", "/beranda"),
            Map.entry("Data Penghuni", "/penghuni"),
            Map.entry("Data Kamar", "/kamar"),
            Map.entry("Tagihan", "/tagihan"),
            Map.entry("Tagihan Saya", "/tagihan"),
            Map.entry("Riwayat Pembayaran", "/tagihan#riwayat"),
            Map.entry("Tiket", "/tiket"),
            Map.entry("Ajukan Tiket", "/tiket"),
            Map.entry("Laporan", "/laporan"),
            Map.entry("Pengumuman", "/pengumuman"),
            Map.entry("Notifikasi", "/notifikasi"),
            Map.entry("Ubah Password", "/password"),
            Map.entry("Logout", "/logout"));

    // ---------- Login & role ----------

    protected User userLogin(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (User) s.getAttribute(SESSION_USER);
    }

    protected void simpanLogin(HttpServletRequest req, User user) {
        HttpSession lama = req.getSession(false);
        if (lama != null) {
            lama.invalidate(); // id session baru setelah login
        }
        req.getSession(true).setAttribute(SESSION_USER, user);
    }

    // return user yang login, atau redirect ke /login dan return null
    protected User wajibLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = userLogin(req);
        if (u == null) {
            arahkan(req, resp, "/login");
        }
        return u;
    }

    // halaman khusus admin; penghuni yang mencoba membuka dapat error 403
    protected Admin wajibAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = wajibLogin(req, resp);
        if (u == null) {
            return null;
        }
        if (!(u instanceof Admin a)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Halaman ini khusus admin");
            return null;
        }
        return a;
    }

    protected Penghuni wajibPenghuni(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = wajibLogin(req, resp);
        if (u == null) {
            return null;
        }
        if (!(u instanceof Penghuni p)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Halaman ini khusus penghuni");
            return null;
        }
        return p;
    }

    // ---------- Manager (dibuat sekali di AppListener) ----------

    protected UserManager userManager() {
        return (UserManager) getServletContext().getAttribute(AppListener.USER_MANAGER);
    }

    protected KamarManager kamarManager() {
        return (KamarManager) getServletContext().getAttribute(AppListener.KAMAR_MANAGER);
    }

    protected TagihanManager tagihanManager() {
        return (TagihanManager) getServletContext().getAttribute(AppListener.TAGIHAN_MANAGER);
    }

    protected TiketManager tiketManager() {
        return (TiketManager) getServletContext().getAttribute(AppListener.TIKET_MANAGER);
    }

    protected NotifikasiManager notifikasiManager() {
        return (NotifikasiManager) getServletContext().getAttribute(AppListener.NOTIFIKASI_MANAGER);
    }

    protected String folderData() {
        return (String) getServletContext().getAttribute(AppListener.FOLDER_DATA);
    }

    // ---------- Pesan sukses / error (bertahan satu kali redirect) ----------

    protected void pesan(HttpServletRequest req, String isi) {
        req.getSession().setAttribute(FLASH_PESAN, isi);
    }

    protected void error(HttpServletRequest req, String isi) {
        req.getSession().setAttribute(FLASH_ERROR, isi);
    }

    // ---------- Navigasi ----------

    protected void arahkan(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /**
     * Forward ke /WEB-INF/views/{view}. Sekalian menyiapkan menu navigasi sesuai role
     * (dari tampilkanMenu) dan memindahkan pesan sukses/error ke request.
     */
    protected void tampilkan(HttpServletRequest req, HttpServletResponse resp, String judul, String view)
            throws ServletException, IOException {
        User u = userLogin(req);
        if (u != null) {
            int belumDibaca = u instanceof Penghuni ? notifikasiManager().getBelumDibaca(u) : 0;
            List<String[]> menu = new ArrayList<>();
            // tiap item: {label, url, angka badge}; angka badge hanya untuk notifikasi belum dibaca
            for (String label : u.tampilkanMenu()) {
                String badge = label.equals("Notifikasi") && belumDibaca > 0 ? String.valueOf(belumDibaca) : "";
                menu.add(new String[]{label, req.getContextPath() + URL_MENU.getOrDefault(label, "/beranda"), badge});
            }
            req.setAttribute("menu", menu);
        }
        HttpSession s = req.getSession(false);
        if (s != null) {
            req.setAttribute("pesan", s.getAttribute(FLASH_PESAN));
            req.setAttribute("error", s.getAttribute(FLASH_ERROR));
            s.removeAttribute(FLASH_PESAN);
            s.removeAttribute(FLASH_ERROR);
        }
        req.setAttribute("judul", judul);
        req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
    }

    // ---------- Baca input form ----------

    protected static String teks(HttpServletRequest req, String nama) {
        String v = req.getParameter(nama);
        return v == null ? "" : v.trim();
    }

    protected static String wajibIsi(HttpServletRequest req, String nama, String label) {
        String v = teks(req, nama);
        if (v.isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi");
        }
        return v;
    }

    // angka rupiah/bulat; titik ribuan boleh ("800.000")
    protected static long angka(HttpServletRequest req, String nama, String label) {
        String v = teks(req, nama).replace(".", "").replace(",", "");
        try {
            return Long.parseLong(v);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka");
        }
    }
}
