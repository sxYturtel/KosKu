package com.kosku.db;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Membuat database (khusus localhost/XAMPP) dan semua tabel KosKu secara otomatis saat aplikasi start.
 */
public final class DatabaseInit {
    private DatabaseInit() {}

    public static void inisialisasi() {
        pastikanDatabaseLokalAda();

        try (Connection c = Koneksi.buka();
             Statement st = c.createStatement()) {

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                      id_user         VARCHAR(20)  PRIMARY KEY,
                      role            VARCHAR(20)  NOT NULL,
                      nama            VARCHAR(120) NOT NULL,
                      username        VARCHAR(60)  NOT NULL UNIQUE,
                      password        VARCHAR(120) NOT NULL,
                      no_hp           VARCHAR(30)  DEFAULT '',
                      kode_admin      VARCHAR(40)  NULL,
                      tanggal_masuk   DATE         NULL,
                      tanggal_keluar  DATE         NULL,
                      durasi_bulan    INT          NOT NULL DEFAULT 12,
                      status_aktif    BOOLEAN      NOT NULL DEFAULT TRUE
                    ) ENGINE=InnoDB
                    """);

            // Migrasi otomatis bila tabel users lama belum punya kolom durasi_bulan
            if (!adaKolom(c, "users", "durasi_bulan")) {
                st.executeUpdate("ALTER TABLE users ADD COLUMN durasi_bulan INT NOT NULL DEFAULT 12 AFTER tanggal_keluar");
            }

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS kamar (
                      nomor_kamar       VARCHAR(20)    PRIMARY KEY,
                      tipe              VARCHAR(20)    NOT NULL,
                      lantai            INT            NOT NULL,
                      harga_dasar       DECIMAL(14, 2) NOT NULL,
                      status            VARCHAR(20)    NOT NULL,
                      kipas_angin       BOOLEAN        NOT NULL DEFAULT FALSE,
                      ada_ac            BOOLEAN        NOT NULL DEFAULT FALSE,
                      kamar_mandi_dalam BOOLEAN        NOT NULL DEFAULT FALSE,
                      biaya_fasilitas   DECIMAL(14, 2) NOT NULL DEFAULT 0,
                      id_penghuni       VARCHAR(20)    NULL UNIQUE,
                      CONSTRAINT fk_kamar_penghuni
                        FOREIGN KEY (id_penghuni) REFERENCES users(id_user)
                        ON DELETE SET NULL
                    ) ENGINE=InnoDB
                    """);

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS tagihan (
                      id_tagihan     VARCHAR(20)    PRIMARY KEY,
                      id_penghuni    VARCHAR(20)    NOT NULL,
                      nama_penghuni  VARCHAR(120)   NOT NULL,
                      nomor_kamar    VARCHAR(20)    NOT NULL,
                      periode        VARCHAR(7)     NOT NULL,
                      nominal_sewa   DECIMAL(14, 2) NOT NULL,
                      jatuh_tempo    DATE           NOT NULL,
                      status         VARCHAR(30)    NOT NULL,
                      tanggal_bayar  DATE           NULL,
                      CONSTRAINT uq_tagihan_penghuni_periode UNIQUE (id_penghuni, periode),
                      CONSTRAINT fk_tagihan_penghuni
                        FOREIGN KEY (id_penghuni) REFERENCES users(id_user)
                        ON DELETE CASCADE
                    ) ENGINE=InnoDB
                    """);

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS pembayaran (
                      id_pembayaran  VARCHAR(20)    PRIMARY KEY,
                      id_tagihan     VARCHAR(20)    NOT NULL UNIQUE,
                      tanggal_bayar  DATE           NOT NULL,
                      metode         VARCHAR(40)    NOT NULL,
                      detail         VARCHAR(255)   DEFAULT '',
                      biaya_admin    DECIMAL(14, 2) NOT NULL DEFAULT 0,
                      total_dibayar  DECIMAL(14, 2) NOT NULL,
                      CONSTRAINT fk_pembayaran_tagihan
                        FOREIGN KEY (id_tagihan) REFERENCES tagihan(id_tagihan)
                        ON DELETE CASCADE
                    ) ENGINE=InnoDB
                    """);

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS tiket (
                      id_tiket          VARCHAR(20)    PRIMARY KEY,
                      jenis             VARCHAR(20)    NOT NULL,
                      id_penghuni       VARCHAR(20)    NOT NULL,
                      deskripsi         TEXT           NOT NULL,
                      tanggal_buat      DATE           NOT NULL,
                      status            VARCHAR(20)    NOT NULL,
                      lokasi            VARCHAR(120)   NULL,
                      tingkat_kerusakan INT            NULL,
                      jenis_layanan     VARCHAR(120)   NULL,
                      biaya             DECIMAL(14, 2) NULL,
                      jadwal            DATE           NULL,
                      CONSTRAINT fk_tiket_penghuni
                        FOREIGN KEY (id_penghuni) REFERENCES users(id_user)
                        ON DELETE CASCADE
                    ) ENGINE=InnoDB
                    """);

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS notifikasi (
                      id_notif     VARCHAR(20)  PRIMARY KEY,
                      id_user      VARCHAR(20)  NOT NULL,
                      jenis        VARCHAR(30)  NOT NULL,
                      judul        VARCHAR(160) NOT NULL,
                      pesan        TEXT         NOT NULL,
                      waktu        DATETIME     NOT NULL,
                      sudah_dibaca BOOLEAN      NOT NULL DEFAULT FALSE,
                      CONSTRAINT fk_notifikasi_user
                        FOREIGN KEY (id_user) REFERENCES users(id_user)
                        ON DELETE CASCADE
                    ) ENGINE=InnoDB
                    """);

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS applicants (
                      id          VARCHAR(30)  PRIMARY KEY,
                      nama        VARCHAR(120) NOT NULL,
                      username    VARCHAR(60)  NOT NULL,
                      no_hp       VARCHAR(30)  DEFAULT '',
                      catatan     VARCHAR(255) DEFAULT '',
                      dibuat_pada TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
                    ) ENGINE=InnoDB
                    """);

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS layanan_katalog (
                      id        VARCHAR(30)    PRIMARY KEY,
                      nama      VARCHAR(120)   NOT NULL,
                      harga     DECIMAL(14, 2) NOT NULL DEFAULT 0,
                      estimasi  VARCHAR(120)   DEFAULT '',
                      icon      VARCHAR(30)    DEFAULT 'spark',
                      aktif     BOOLEAN        NOT NULL DEFAULT TRUE,
                      urutan    INT            NOT NULL DEFAULT 1
                    ) ENGINE=InnoDB
                    """);

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS metode_pembayaran (
                      id          VARCHAR(30)    PRIMARY KEY,
                      nama        VARCHAR(100)   NOT NULL,
                      short_name  VARCHAR(60)    NOT NULL,
                      detail      VARCHAR(255)   DEFAULT '',
                      tipe_biaya  VARCHAR(20)    NOT NULL DEFAULT 'FLAT',
                      biaya_nilai DECIMAL(14, 4) NOT NULL DEFAULT 0,
                      biaya_min   DECIMAL(14, 2) NOT NULL DEFAULT 0,
                      aktif       BOOLEAN        NOT NULL DEFAULT TRUE,
                      urutan      INT            NOT NULL DEFAULT 1
                    ) ENGINE=InnoDB
                    """);

            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS kos_settings (
                      kunci VARCHAR(50)  PRIMARY KEY,
                      nilai VARCHAR(255) NOT NULL
                    ) ENGINE=InnoDB
                    """);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal inisialisasi database MySQL (" + Koneksi.getUrl()
                            + "). Pastikan MySQL di XAMPP sudah menyala atau DB_URL benar.", e);
        }
    }

    /** Menghapus semua baris di semua tabel dengan urutan aman terhadap Foreign Key (untuk reset demo). */
    public static void kosongkanSemuaTabel() {
        try (Connection c = Koneksi.buka();
             Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM pembayaran");
            st.executeUpdate("DELETE FROM tagihan");
            st.executeUpdate("DELETE FROM tiket");
            st.executeUpdate("DELETE FROM notifikasi");
            st.executeUpdate("DELETE FROM kamar");
            st.executeUpdate("DELETE FROM applicants");
            st.executeUpdate("DELETE FROM users");
            st.executeUpdate("DELETE FROM layanan_katalog");
            st.executeUpdate("DELETE FROM metode_pembayaran");
            st.executeUpdate("DELETE FROM kos_settings");
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengosongkan tabel MySQL", e);
        }
    }

    private static boolean adaKolom(Connection c, String tabel, String kolom) throws SQLException {
        DatabaseMetaData meta = c.getMetaData();
        try (ResultSet rs = meta.getColumns(c.getCatalog(), null, tabel, kolom)) {
            return rs.next();
        }
    }

    private static void pastikanDatabaseLokalAda() {
        String url = Koneksi.getUrl();
        if (!url.contains("localhost") && !url.contains("127.0.0.1")) {
            return;
        }
        int afterProto = url.indexOf("://");
        if (afterProto < 0) return;
        int slashDb = url.indexOf('/', afterProto + 3);
        if (slashDb < 0) return;
        int qMark = url.indexOf('?', slashDb);
        String dbName = qMark > 0 ? url.substring(slashDb + 1, qMark) : url.substring(slashDb + 1);
        if (dbName.isBlank() || !dbName.matches("[a-zA-Z0-9_]+")) return;

        String rootUrl = url.substring(0, slashDb + 1) + (qMark > 0 ? url.substring(qMark) : "");
        try (Connection c = Koneksi.buka(rootUrl);
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + dbName
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException e) {
            System.err.println("Lewati CREATE DATABASE otomatis: " + e.getMessage());
        }
    }
}
