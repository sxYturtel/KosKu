package com.kosku.web;

import com.kosku.laporan.Laporan;
import com.kosku.laporan.LaporanKeuangan;
import com.kosku.laporan.LaporanOkupansi;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Fitur 5 (Bima): laporan keuangan dan okupansi per periode.
 * Tombol "Unduh" membuat file di server lewat exportKeFile(), lalu dikirim ke browser.
 */
@WebServlet("/laporan")
public class LaporanServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (wajibAdmin(req, resp) == null) {
            return;
        }
        LocalDate hariIni = LocalDate.now();
        String jenis = teks(req, "jenis").isEmpty() ? "keuangan" : teks(req, "jenis");
        String mulai = teks(req, "mulai").isEmpty() ? hariIni.withDayOfMonth(1).toString() : teks(req, "mulai");
        String akhir = teks(req, "akhir").isEmpty() ? hariIni.toString() : teks(req, "akhir");
        req.setAttribute("jenis", jenis);
        req.setAttribute("mulai", mulai);
        req.setAttribute("akhir", akhir);

        if (req.getParameter("lihat") != null || req.getParameter("unduh") != null) {
            Laporan laporan;
            try {
                laporan = buatLaporan(jenis, LocalDate.parse(mulai), LocalDate.parse(akhir));
            } catch (DateTimeParseException | IllegalArgumentException e) {
                req.setAttribute("errorLaporan", "Periode laporan tidak valid");
                tampilkan(req, resp, "Laporan", "laporan.jsp");
                return;
            }
            if (req.getParameter("unduh") != null) {
                unduh(laporan, resp);
                return;
            }
            req.setAttribute("hasil", laporan.generate());
        }
        tampilkan(req, resp, "Laporan", "laporan.jsp");
    }

    // polymorphism: dua jenis laporan, dipakai lewat tipe induk Laporan
    private Laporan buatLaporan(String jenis, LocalDate mulai, LocalDate akhir) {
        if ("okupansi".equals(jenis)) {
            return new LaporanOkupansi(mulai, akhir, kamarManager().getSemuaKamar());
        }
        return new LaporanKeuangan(mulai, akhir,
                tagihanManager().getSemuaPembayaran(), tagihanManager().getSemuaTagihan());
    }

    private void unduh(Laporan laporan, HttpServletResponse resp) throws IOException {
        Path file = Paths.get(folderData(), "laporan", laporan.getNamaFile());
        if (!laporan.exportKeFile(file.toString())) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Laporan gagal disimpan");
            return;
        }
        resp.setContentType("text/plain; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + laporan.getNamaFile() + "\"");
        resp.setContentLengthLong(Files.size(file));
        Files.copy(file, resp.getOutputStream());
    }
}
