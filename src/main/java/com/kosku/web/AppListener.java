package com.kosku.web;

import com.kosku.auth.UserManager;
import com.kosku.db.DatabaseInit;
import com.kosku.kamar.KamarManager;
import com.kosku.laporan.NotifikasiManager;
import com.kosku.tagihan.TagihanManager;
import com.kosku.tiket.TiketManager;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Dijalankan Tomcat sekali saat aplikasi start.
 * Menginisialisasi tabel MySQL dan membuat semua Manager sekali di ServletContext.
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
        muatSemuaManager(e.getServletContext());
    }

    static synchronized void muatSemuaManager(ServletContext ctx) {
        // Folder sementara untuk export file laporan .txt (diunduh browser)
        String envDir = System.getenv("KOSKU_DATA_DIR");
        Path folderData = (envDir != null && !envDir.isBlank())
                ? Paths.get(envDir.trim())
                : Paths.get(System.getProperty("user.home"), "kosku-data");

        // Pastikan database & semua tabel MySQL sudah siap
        DatabaseInit.inisialisasi();

        sinkronkanDariDb(ctx, folderData, true);
    }

    /** Muat ulang semua Manager dari MySQL agar data di memori selalu sinkron dengan FK CASCADE. */
    static synchronized void sinkronkanDariDb(ServletContext ctx) {
        String folder = (String) ctx.getAttribute(FOLDER_DATA);
        Path folderData = folder != null
                ? Paths.get(folder)
                : Paths.get(System.getProperty("user.home"), "kosku-data");
        sinkronkanDariDb(ctx, folderData, false);
    }

    private static void sinkronkanDariDb(ServletContext ctx, Path folderData, boolean bolehSeed) {
        UserManager userManager = new UserManager();
        KamarManager kamarManager = new KamarManager(userManager);
        TagihanManager tagihanManager = new TagihanManager(kamarManager);
        TiketManager tiketManager = new TiketManager(userManager);
        NotifikasiManager notifikasiManager = new NotifikasiManager();

        if (bolehSeed) {
            DemoDataSeeder.seedJikaKosong(userManager, kamarManager,
                    tagihanManager, tiketManager, notifikasiManager);
        }

        ctx.setAttribute(FOLDER_DATA, folderData.toString());
        ctx.setAttribute(USER_MANAGER, userManager);
        ctx.setAttribute(KAMAR_MANAGER, kamarManager);
        ctx.setAttribute(TAGIHAN_MANAGER, tagihanManager);
        ctx.setAttribute(TIKET_MANAGER, tiketManager);
        ctx.setAttribute(NOTIFIKASI_MANAGER, notifikasiManager);
    }
}
