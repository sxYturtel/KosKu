package com.kosku.web;

import com.kosku.auth.UserManager;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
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

    @Override
    public void contextInitialized(ServletContextEvent e) {
        ServletContext ctx = e.getServletContext();
        Path folderData = Paths.get(System.getProperty("user.home"), "kosku-data");
        ctx.setAttribute(USER_MANAGER, new UserManager(folderData.resolve("users.csv").toString()));
        // tambahkan manager modul lain di sini (KamarManager, TiketManager, TagihanManager, ...)
    }
}
