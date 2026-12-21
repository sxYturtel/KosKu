# KosKu

Aplikasi web manajemen kos (Java Servlet + JSP, Maven, Tomcat). Data disimpan di file CSV, tanpa database (sesuai proposal).

## Yang perlu di-install

| Software | Versi | Catatan |
|---|---|---|
| JDK | 21 | samakan di semua laptop |
| Apache NetBeans | 20 ke atas | |
| Apache Tomcat | 10.1 atau 11 | **jangan Tomcat 9**, karena proyek ini pakai `jakarta.servlet` |

## Setup di NetBeans

1. **Clone repo**: Team > Git > Clone, URL `https://github.com/sxYturtel/KosKu.git`. Atau clone dari terminal lalu File > Open Project.
2. **Daftarkan Tomcat**: tab Services > klik kanan Servers > Add Server > Apache Tomcat or TomEE.
   Pilih folder instalasi Tomcat, isi username/password manager (bebas, misalnya `admin`/`admin`), lalu Finish.
3. **Pilih server untuk proyek**: klik kanan proyek KosKu > Properties > Run > Server: pilih Tomcat tadi.
   Context Path: `/KosKu`.
4. **Pilih JDK 21**: Properties > Build > Compile > Java Platform: JDK 21.
5. **Run**: klik kanan proyek > Clean and Build, lalu Run.
   Browser akan terbuka di `http://localhost:8080/KosKu/` dan langsung diarahkan ke halaman login.

Akun admin bawaan (dibuat otomatis kalau belum ada data): username `admin`, password `admin123`.

## Penyimpanan data

Semua data disimpan sebagai file CSV di folder `kosku-data` di home user
(misalnya `C:\Users\<nama>\kosku-data`). Folder dan file dibuat otomatis saat aplikasi pertama jalan.

| File | Dikelola oleh |
|---|---|
| `users.csv` | `UserManager` |
| `kamar.csv` | `KamarManager` |
| `tagihan.csv`, `pembayaran.csv` | `TagihanManager` |
| `tiket.csv` | `TiketManager` |
| `notifikasi.csv` | `NotifikasiManager` |

Hanya class manager yang boleh membaca/menulis file-nya sendiri. Semua manager dibuat sekali di
`web/AppListener.java` dan diambil servlet lewat `getServletContext().getAttribute(AppListener.XXX_MANAGER)`.
Untuk mengulang dari data kosong, hapus saja folder `kosku-data`.

## Alur tagihan

1. Admin klik "Buat tagihan bulan ini" → `TagihanManager.buatTagihanBulanan("2026-12")`.
   Tagihan dibuat untuk setiap kamar yang terisi, nominal dari `Kamar.hitungHargaSewa()`, jatuh tempo tanggal 10.
2. Lewat jatuh tempo kena denda Rp10.000/hari (maks. 30 hari) → `Tagihan.hitungDenda()`.
3. Penghuni bayar (Tunai / Transfer Bank +Rp2.500 / E-Wallet +1%) → `bayarTagihan(...)`, status jadi **Menunggu Verifikasi**.
4. Admin verifikasi → **Lunas**, atau tolak → kembali **Belum Bayar**.
5. Struk: `Pembayaran.cetakStruk()`.

## Struktur folder

```
src/main/java/com/kosku/
├── auth/      User, Admin, Penghuni, UserManager
├── kamar/     Kamar, KamarReguler, KamarVIP, KamarManager
├── tagihan/   Tagihan, Pembayaran, metode bayar, TagihanManager
├── tiket/     Tiket, Komplain, Layanan, TiketManager
├── laporan/   Laporan keuangan & okupansi, Notifikasi
├── util/      CsvStorage (baca/tulis CSV, dipakai bersama)
└── web/       Servlet (controller) + AppListener
src/main/webapp/
├── index.jsp
└── WEB-INF/
    ├── web.xml
    └── views/   halaman JSP (tidak bisa dibuka langsung dari browser, harus lewat servlet)
```

## Cara menambah servlet untuk modul kamu

Contohnya ada di `web/LoginServlet.java` dan `web/BerandaServlet.java`. Polanya:

1. Ambil manager modul kamu yang sudah dibuat di `AppListener`, contoh:
   `(KamarManager) getServletContext().getAttribute(AppListener.KAMAR_MANAGER)`.
2. Buat class `XxxServlet extends HttpServlet` di package `com.kosku.web` dengan `@WebServlet("/xxx")`.
3. `doGet`: ambil data dari manager, `req.setAttribute(...)`, lalu forward ke `/WEB-INF/views/xxx.jsp`.
4. `doPost`: proses form, lalu `resp.sendRedirect(...)` (jangan forward, supaya form tidak terkirim dua kali saat refresh).
5. Cek login di awal servlet: ambil `session.getAttribute("user")`, redirect ke `/login` kalau null.
6. Di JSP pakai JSTL `<c:forEach>` dan `<c:out>` (bukan `<%= %>`) supaya input user aman ditampilkan.
