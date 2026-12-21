-- Skema database KosKu. Jalankan sekali di phpMyAdmin / MySQL Workbench / mysql CLI.
-- Saat ini dipakai modul tagihan (TagihanManager). Modul lain masih simpan data di file
-- dan bisa ditambahkan tabelnya di sini saat pindah ke database.

CREATE DATABASE IF NOT EXISTS kosku CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE kosku;

CREATE TABLE IF NOT EXISTS tagihan (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_penghuni  VARCHAR(10) NOT NULL,          -- id dari modul auth, contoh P001
    periode      CHAR(7)     NOT NULL,          -- format YYYY-MM, contoh 2026-12
    jumlah       BIGINT      NOT NULL,          -- rupiah
    jatuh_tempo  DATE        NOT NULL,
    UNIQUE KEY uk_tagihan_periode (id_penghuni, periode)  -- satu tagihan per penghuni per bulan
);

CREATE TABLE IF NOT EXISTS pembayaran (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    id_tagihan     INT          NOT NULL,
    tanggal_bayar  DATE         NOT NULL,
    metode         VARCHAR(30)  NOT NULL,       -- Tunai / Transfer Bank / E-Wallet
    detail         VARCHAR(100),
    UNIQUE KEY uk_pembayaran_tagihan (id_tagihan),         -- satu tagihan cuma bisa dibayar sekali
    CONSTRAINT fk_pembayaran_tagihan FOREIGN KEY (id_tagihan) REFERENCES tagihan(id)
);
