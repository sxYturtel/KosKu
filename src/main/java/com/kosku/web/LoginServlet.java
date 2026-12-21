package com.kosku.web;

import com.kosku.auth.User;
import com.kosku.auth.UserManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

// Contoh pola servlet: GET tampilkan halaman, POST proses form lalu redirect.
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        UserManager userManager = (UserManager) getServletContext().getAttribute(AppListener.USER_MANAGER);
        User user = userManager.autentikasi(req.getParameter("username"), req.getParameter("password"));

        if (user == null) {
            req.setAttribute("error", "Username atau password salah");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        // buat session baru supaya id session lama tidak bisa dipakai ulang
        HttpSession lama = req.getSession(false);
        if (lama != null) {
            lama.invalidate();
        }
        req.getSession(true).setAttribute("user", user);
        resp.sendRedirect(req.getContextPath() + "/beranda");
    }
}
