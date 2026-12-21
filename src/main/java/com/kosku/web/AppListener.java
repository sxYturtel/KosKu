package com.kosku.web;

import com.kosku.auth.UserManager;
import com.kosku.kamar.KamarManager;
import com.kosku.laporan.NotifikasiManager;
import com.kosku.tagihan.TagihanManager;
import com.kosku.tiket.TiketManager;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Dijalankan Tomcat sekali saat aplikasi start.
 * Manager dibuat di sini supaya semua servlet memakai objek yang sama.
 * Servlet lain ambil lewat: (UserManager) getServletContext().getAttribute(AppListener.USER_MANAGER)
 */
@WebListener
public class AppListener implements ServletContextListener {
    public static final String USER_MANAGER = "userManager";
    public static final String KAMAR_MANAGER = "kamarManager";
    public static final String TAGIHAN_MANAGER = "tagihanManager";
    public static final String TIKET_MANAGER = "tiketManager";
    public static final String NOTIFIKASI_MANAGER = "notifikasiManager";
    public static final String FOLDER_DATA = "folderData";

    @Override
    public void contextInitialized(ServletContextEvent e) {
        ServletContext ctx = e.getServletContext();
        // semua data (CSV) disimpan di satu folder di luar project, supaya tidak hilang saat redeploy
        Path folderData = Paths.get(System.getProperty("user.home"), "kosku-data");

        UserManager userManager = new UserManager(folderData.resolve("users.csv").toString());
        KamarManager kamarManager = new KamarManager(folderData.resolve("kamar.csv").toString(), userManager);
        TagihanManager tagihanManager = new TagihanManager(folderData.toString(), kamarManager);
        TiketManager tiketManager = new TiketManager(folderData.resolve("tiket.csv").toString(), userManager);
        NotifikasiManager notifikasiManager;
        try {
            notifikasiManager = new NotifikasiManager(folderData.resolve("notifikasi.csv"));
        } catch (IOException ex) {
            throw new IllegalStateException("Gagal membaca data notifikasi", ex);
        }

        ctx.setAttribute(FOLDER_DATA, folderData.toString());
        ctx.setAttribute(USER_MANAGER, userManager);
        ctx.setAttribute(KAMAR_MANAGER, kamarManager);
        ctx.setAttribute(TAGIHAN_MANAGER, tagihanManager);
        ctx.setAttribute(TIKET_MANAGER, tiketManager);
        ctx.setAttribute(NOTIFIKASI_MANAGER, notifikasiManager);
    }
}
