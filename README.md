---
title: KosKu
emoji: 🏠
colorFrom: green
colorTo: yellow
sdk: docker
app_port: 7860
pinned: false
---

# KosKu

Aplikasi web manajemen kos berbasis Object-Oriented Programming (Java Servlet + JSP + Organic UI, Maven, Apache Tomcat 10.1/11) dengan penyimpanan database **MySQL / MariaDB** (XAMPP phpMyAdmin untuk lokal, atau MySQL Cloud untuk deploy).

## Yang perlu di-install

| Software | Versi | Catatan |
|---|---|---|
| JDK | 21 atau 22 | target kompilasi `--release 21` |
| Apache NetBeans | 20 ke atas | sudah membawa Maven bawaan |
| Apache Tomcat | 10.1 atau 11 | **jangan Tomcat 8.5 / 9**, karena proyek ini memakai `jakarta.servlet` |
| XAMPP (MySQL + Apache) | terbaru | untuk MySQL lokal & phpMyAdmin |

## Setup di Laptop (NetBeans + XAMPP)

1. **Nyalakan MySQL & Apache di XAMPP Control Panel** *(jangan nyalakan Tomcat bawaan XAMPP)*.
2. **Database MySQL:**
   * Secara otomatis aplikasi akan membuat database `kosku` beserta 7 tabel dan data demo awal saat pertama dijalankan.
   * Alternatif manual: buka `http://localhost/phpmyadmin` lalu **Import** file `sql/kosku.sql`.
   * Koneksi default lokal: host `localhost`, port `3306`, database `kosku`, user `root`, password kosong `""`.
3. **Daftarkan Tomcat 10.1 / 11 di NetBeans:**
   * Tab **Services → Servers → Add Server → Apache Tomcat or TomEE**, pilih folder Tomcat 10.1 / 11.
4. **Konfigurasi proyek:**
   * Klik kanan proyek **KosKu → Properties → Run** → pilih **Server: Apache Tomcat 10.1 / 11**, **Context Path: `/KosKu`**.
5. **Jalankan:**
   * Klik kanan proyek **KosKu → Clean and Build**, lalu **Run**.
   * Buka `http://localhost:8080/KosKu/`.

### Akun Demo Bawaan
Dibuat otomatis saat tabel `kamar` masih kosong:
* **Admin:** username `admin`, sandi `admin123`
* **Penghuni:** username `raissa`, `dina`, `brama`, `fathul`, atau `bima` dengan sandi `123`

## Penyimpanan Data (MySQL)

Konfigurasi koneksi berada di `com.kosku.db.Koneksi` dan inisialisasi otomatis di `com.kosku.db.DatabaseInit`.

| Tabel | Dikelola oleh |
|---|---|
| `users` | `UserManager` |
| `kamar` | `KamarManager` |
| `tagihan`, `pembayaran` | `TagihanManager` |
| `tiket` | `TiketManager` |
| `notifikasi` | `NotifikasiManager` |
| `applicants` | `ApiServlet` (pengajuan sewa dari halaman Login) |

*(Mode CSV lama di konstruktor berparameter path tetap dipertahankan untuk uji console offline seperti `TiketConsoleTest` dan `laporan.Main`.)*

## Deploy Online (Docker — Render / Railway / VPS)

Proyek sudah dilengkapi `Dockerfile` (Maven + JDK 21 + Apache Tomcat 10.1).
Untuk deploy ke cloud, sambungkan ke **MySQL Cloud** (misalnya Aiven Free MySQL, TiDB Cloud, atau Railway MySQL) lalu atur 3 Environment Variables:

| Variable | Contoh Nilai |
|---|---|
| `DB_URL` | `jdbc:mysql://<host>:<port>/<nama_db>?useSSL=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8` |
| `DB_USER` | `<username_db>` |
| `DB_PASS` | `<password_db>` |

## Struktur Folder

```
sql/
└── kosku.sql          Schema 7 tabel MySQL (siap import di phpMyAdmin)
src/main/java/com/kosku/
├── auth/              User, Admin, Penghuni, UserManager
├── kamar/             Kamar, KamarReguler, KamarVIP, StatusKamar, KamarManager
├── tagihan/           Tagihan, Pembayaran, PaymentMethod (Tunai, TransferBank, EWallet), TagihanManager
├── tiket/             Tiket, KomplainKerusakan, PermintaanLayanan, StatusTiket, TiketManager
├── laporan/           Laporan, LaporanKeuangan, LaporanOkupansi, Notifikasi, NotifikasiManager
├── db/                Koneksi (JDBC MySQL) & DatabaseInit
├── util/              CsvStorage
└── web/               AppListener, ApiServlet (/api/*), BaseServlet, dan servlet per fitur
src/main/webapp/
├── index.jsp          Organic UI (Admin & Penghuni)
├── css/organic.css    Stylesheet Organic UI
├── js/                data.js (API client) & app.js (UI logic)
└── WEB-INF/           web.xml & views/ (JSP)
```
