package com.kosku.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Pengelola koneksi JDBC ke MySQL / MariaDB.
 * - Lokal (XAMPP / phpMyAdmin): otomatis memakai localhost:3306, database "kosku", user "root", password kosong.
 * - Deploy cloud (Render / Railway / VPS): cukup set env var DB_URL, DB_USER, dan DB_PASS.
 */
public final class Koneksi {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/kosku?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASS = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver MySQL JDBC (mysql-connector-j) tidak ditemukan", e);
        }
    }

    private Koneksi() {}

    public static String getUrl() {
        String env = System.getenv("DB_URL");
        return (env != null && !env.isBlank()) ? env.trim() : DEFAULT_URL;
    }

    public static String getUser() {
        String env = System.getenv("DB_USER");
        return (env != null && !env.isBlank()) ? env.trim() : DEFAULT_USER;
    }

    public static String getPassword() {
        String env = System.getenv("DB_PASS");
        return env != null ? env : DEFAULT_PASS;
    }

    public static Connection buka() throws SQLException {
        return DriverManager.getConnection(getUrl(), getUser(), getPassword());
    }

    /** Membuka koneksi ke URL tertentu (dipakai DatabaseInit untuk CREATE DATABASE lokal). */
    static Connection buka(String url) throws SQLException {
        return DriverManager.getConnection(url, getUser(), getPassword());
    }
}
