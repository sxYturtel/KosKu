-- ============================================================================
-- Schema Database MySQL / MariaDB untuk KosKu
-- Dapat langsung di-import lewat phpMyAdmin (XAMPP) atau MySQL Cloud.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS kosku
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE kosku;

-- 1. Modul Auth: User (Admin & Penghuni)
CREATE TABLE IF NOT EXISTS users (
  id_user         VARCHAR(20)  PRIMARY KEY,
  role            VARCHAR(20)  NOT NULL, -- ADMIN | PENGHUNI
  nama            VARCHAR(120) NOT NULL,
  username        VARCHAR(60)  NOT NULL UNIQUE,
  password        VARCHAR(120) NOT NULL,
  no_hp           VARCHAR(30)  DEFAULT '',
  kode_admin      VARCHAR(40)  NULL,
  tanggal_masuk   DATE         NULL,
  tanggal_keluar  DATE         NULL,
  durasi_bulan    INT          NOT NULL DEFAULT 12,
  status_aktif    BOOLEAN      NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- 2. Modul Kamar: Kamar (KamarReguler & KamarVIP)
CREATE TABLE IF NOT EXISTS kamar (
  nomor_kamar       VARCHAR(20)    PRIMARY KEY,
  tipe              VARCHAR(20)    NOT NULL, -- REGULER | VIP
  lantai            INT            NOT NULL,
  harga_dasar       DECIMAL(14, 2) NOT NULL,
  status            VARCHAR(20)    NOT NULL, -- TERSEDIA | TERISI | PERBAIKAN
  kipas_angin       BOOLEAN        NOT NULL DEFAULT FALSE,
  ada_ac            BOOLEAN        NOT NULL DEFAULT FALSE,
  kamar_mandi_dalam BOOLEAN        NOT NULL DEFAULT FALSE,
  biaya_fasilitas   DECIMAL(14, 2) NOT NULL DEFAULT 0,
  id_penghuni       VARCHAR(20)    NULL UNIQUE,
  CONSTRAINT fk_kamar_penghuni
    FOREIGN KEY (id_penghuni) REFERENCES users(id_user)
    ON DELETE SET NULL
) ENGINE=InnoDB;

-- 3. Modul Tagihan: Tagihan bulanan
CREATE TABLE IF NOT EXISTS tagihan (
  id_tagihan     VARCHAR(20)    PRIMARY KEY,
  id_penghuni    VARCHAR(20)    NOT NULL,
  nama_penghuni  VARCHAR(120)   NOT NULL,
  nomor_kamar    VARCHAR(20)    NOT NULL,
  periode        VARCHAR(7)     NOT NULL, -- YYYY-MM
  nominal_sewa   DECIMAL(14, 2) NOT NULL,
  jatuh_tempo    DATE           NOT NULL,
  status         VARCHAR(30)    NOT NULL, -- BELUM_BAYAR | MENUNGGU_VERIFIKASI | LUNAS
  tanggal_bayar  DATE           NULL,
  CONSTRAINT uq_tagihan_penghuni_periode UNIQUE (id_penghuni, periode),
  CONSTRAINT fk_tagihan_penghuni
    FOREIGN KEY (id_penghuni) REFERENCES users(id_user)
    ON DELETE CASCADE
) ENGINE=InnoDB;

-- 4. Modul Tagihan: Pembayaran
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
) ENGINE=InnoDB;

-- 5. Modul Tiket: KomplainKerusakan & PermintaanLayanan
CREATE TABLE IF NOT EXISTS tiket (
  id_tiket          VARCHAR(20)    PRIMARY KEY,
  jenis             VARCHAR(20)    NOT NULL, -- KOMPLAIN | LAYANAN
  id_penghuni       VARCHAR(20)    NOT NULL,
  deskripsi         TEXT           NOT NULL,
  tanggal_buat      DATE           NOT NULL,
  status            VARCHAR(20)    NOT NULL, -- DIAJUKAN | DIPROSES | SELESAI | DITOLAK
  lokasi            VARCHAR(120)   NULL,
  tingkat_kerusakan INT            NULL,
  jenis_layanan     VARCHAR(120)   NULL,
  biaya             DECIMAL(14, 2) NULL,
  jadwal            DATE           NULL,
  CONSTRAINT fk_tiket_penghuni
    FOREIGN KEY (id_penghuni) REFERENCES users(id_user)
    ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6. Modul Laporan & Notifikasi: Notifikasi
CREATE TABLE IF NOT EXISTS notifikasi (
  id_notif     VARCHAR(20)  PRIMARY KEY,
  id_user      VARCHAR(20)  NOT NULL,
  jenis        VARCHAR(30)  NOT NULL, -- PENGINGAT_TAGIHAN | PENGUMUMAN | INFO
  judul        VARCHAR(160) NOT NULL,
  pesan        TEXT         NOT NULL,
  waktu        DATETIME     NOT NULL,
  sudah_dibaca BOOLEAN      NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_notifikasi_user
    FOREIGN KEY (id_user) REFERENCES users(id_user)
    ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. Calon penghuni dari form Ajukan Sewa (Halaman Login)
CREATE TABLE IF NOT EXISTS applicants (
  id          VARCHAR(30)  PRIMARY KEY,
  nama        VARCHAR(120) NOT NULL,
  username    VARCHAR(60)  NOT NULL,
  no_hp       VARCHAR(30)  DEFAULT '',
  catatan     VARCHAR(255) DEFAULT '',
  dibuat_pada TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 8. Katalog layanan tambahan (menggantikan data tempelan HTML/JS)
CREATE TABLE IF NOT EXISTS layanan_katalog (
  id        VARCHAR(30)    PRIMARY KEY,
  nama      VARCHAR(120)   NOT NULL,
  harga     DECIMAL(14, 2) NOT NULL DEFAULT 0,
  estimasi  VARCHAR(120)   DEFAULT '',
  icon      VARCHAR(30)    DEFAULT 'spark',
  aktif     BOOLEAN        NOT NULL DEFAULT TRUE,
  urutan    INT            NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- 9. Metode pembayaran & info rekening kos (menggantikan data tempelan HTML/JS)
CREATE TABLE IF NOT EXISTS metode_pembayaran (
  id          VARCHAR(30)    PRIMARY KEY,
  nama        VARCHAR(100)   NOT NULL,
  short_name  VARCHAR(60)    NOT NULL,
  detail      VARCHAR(255)   DEFAULT '',
  tipe_biaya  VARCHAR(20)    NOT NULL DEFAULT 'FLAT', -- FLAT | PERCENT
  biaya_nilai DECIMAL(14, 4) NOT NULL DEFAULT 0,
  biaya_min   DECIMAL(14, 2) NOT NULL DEFAULT 0,
  aktif       BOOLEAN        NOT NULL DEFAULT TRUE,
  urutan      INT            NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- 10. Pengaturan profil kos (nama, alamat, jam layanan, dll.)
CREATE TABLE IF NOT EXISTS kos_settings (
  kunci VARCHAR(50)  PRIMARY KEY,
  nilai VARCHAR(255) NOT NULL
) ENGINE=InnoDB;
