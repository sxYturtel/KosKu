# KosKu

Aplikasi web manajemen kos (Java Servlet + JSP, Maven, Tomcat, MySQL).

## Yang perlu di-install

| Software | Versi | Catatan |
|---|---|---|
| JDK | 21 | samakan di semua laptop |
| Apache NetBeans | 20 ke atas | |
| Apache Tomcat | 10.1 atau 11 | **jangan Tomcat 9**, karena proyek ini pakai `jakarta.servlet` |
| MySQL | 8 | bisa lewat XAMPP |

## Setup di NetBeans

1. **Clone repo**: Team > Git > Clone, URL `https://github.com/sxYturtel/KosKu.git`. Atau clone dari terminal lalu File > Open Project.
2. **Daftarkan Tomcat**: tab Services > klik kanan Servers > Add Server > Apache Tomcat or TomEE.
   Pilih folder instalasi Tomcat, isi username/password manager (bebas, misalnya `admin`/`admin`), lalu Finish.
3. **Pilih server untuk proyek**: klik kanan proyek KosKu > Properties > Run > Server: pilih Tomcat tadi.
   Context Path: `/KosKu`.
4. **Pilih JDK 21**: Properties > Build > Compile > Java Platform: JDK 21.
5. **Siapkan database**: nyalakan MySQL, lalu jalankan isi `database.sql` (phpMyAdmin > tab SQL > paste > Go).
   Koneksi default: `localhost:3306`, database `kosku`, user `root`, password kosong.
   Kalau setelan MySQL kamu beda, isi environment variable `KOSKU_DB_URL`, `KOSKU_DB_USER`, `KOSKU_DB_PASS`.
6. **Run**: klik kanan proyek > Clean and Build, lalu Run.
   Browser akan terbuka di `http://localhost:8080/KosKu/` dan langsung diarahkan ke halaman login.

Akun admin bawaan (dibuat otomatis kalau belum ada data): username `admin`, password `admin123`.
Data user disimpan di folder `kosku-data` di home user (misalnya `C:\Users\<nama>\kosku-data`).

## Struktur folder

```
src/main/java/com/kosku/
├── auth/      User, Admin, Penghuni, UserManager
├── kamar/     Kamar, KamarReguler, KamarVIP, KamarManager
├── tagihan/   Tagihan, Pembayaran, metode bayar, TagihanManager (pakai database)
├── tiket/     Tiket, Komplain, Layanan, TiketManager
├── laporan/   Laporan keuangan & okupansi, Notifikasi
├── db/        Koneksi ke MySQL
└── web/       Servlet (controller) + AppListener
src/main/webapp/
├── index.jsp
└── WEB-INF/
    ├── web.xml
    └── views/   halaman JSP (tidak bisa dibuka langsung dari browser, harus lewat servlet)
```

## Cara menambah servlet untuk modul kamu

Contohnya ada di `web/LoginServlet.java` dan `web/BerandaServlet.java`. Polanya:

1. Buat manager modul kamu sekali di `AppListener.contextInitialized`, simpan dengan `ctx.setAttribute(...)`.
2. Buat class `XxxServlet extends HttpServlet` di package `com.kosku.web` dengan `@WebServlet("/xxx")`.
3. `doGet`: ambil data dari manager, `req.setAttribute(...)`, lalu forward ke `/WEB-INF/views/xxx.jsp`.
4. `doPost`: proses form, lalu `resp.sendRedirect(...)` (jangan forward, supaya form tidak terkirim dua kali saat refresh).
5. Cek login di awal servlet: ambil `session.getAttribute("user")`, redirect ke `/login` kalau null.
6. Di JSP pakai JSTL `<c:forEach>` dan `<c:out>` (bukan `<%= %>`) supaya input user aman ditampilkan.
