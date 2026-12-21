package com.kosku.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Satu pintu untuk koneksi ke database MySQL.
 * Default: database "kosku" di localhost, user root tanpa password (setelan XAMPP).
 * Bisa diganti tanpa ubah kode lewat environment variable
 * KOSKU_DB_URL, KOSKU_DB_USER, KOSKU_DB_PASS.
 */
public final class Koneksi {
    private static final String URL = env("KOSKU_DB_URL",
            "jdbc:mysql://localhost:3306/kosku?serverTimezone=Asia/Jakarta");
    private static final String USER = env("KOSKU_DB_USER", "root");
    private static final String PASS = env("KOSKU_DB_PASS", "");

    static {
        try {
            // di Tomcat driver perlu didaftarkan manual
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Driver MySQL tidak ditemukan, cek dependency di pom.xml");
        }
    }

    private Koneksi() {}

    // panggil di try-with-resources supaya koneksi selalu ditutup
    public static Connection buka() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static String env(String nama, String bawaan) {
        String nilai = System.getenv(nama);
        return nilai == null || nilai.isBlank() ? bawaan : nilai;
    }
}
