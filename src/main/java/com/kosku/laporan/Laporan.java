package com.kosku.laporan;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Kelas abstrak laporan. Anak kelas wajib mengimplementasikan generate() dan getJenis(). */
public abstract class Laporan {
    protected static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID"));
    protected static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", new Locale("id", "ID"));

    private final String judul;
    private final LocalDate periodeMulai;
    private final LocalDate periodeAkhir;
    private final LocalDateTime dibuatPada;

    protected Laporan(String judul, LocalDate periodeMulai, LocalDate periodeAkhir) {
        if (periodeMulai == null || periodeAkhir == null || periodeAkhir.isBefore(periodeMulai)) {
            throw new IllegalArgumentException("Periode laporan tidak valid.");
        }
        this.judul = judul;
        this.periodeMulai = periodeMulai;
        this.periodeAkhir = periodeAkhir;
        this.dibuatPada = LocalDateTime.now();
    }

    /** Menghasilkan isi laporan dalam bentuk teks. */
    public abstract String generate();

    /** Jenis laporan, misalnya "Keuangan" atau "Okupansi". */
    public abstract String getJenis();

    /** Menampilkan isi laporan ke console. */
    public void cetak() {
        System.out.println(generate());
    }

    /**
     * Menyimpan laporan ke file teks. Pada aplikasi web, path hanya dipakai di sisi server;
     * controller kemudian mengirim file tersebut sebagai unduhan ke browser.
     * Return false kalau file gagal ditulis.
     */
    public boolean exportKeFile(String path) {
        try {
            Path file = Path.of(path);
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, generate(), StandardCharsets.UTF_8);
            return true;
        } catch (IOException | RuntimeException e) {
            System.err.println("Gagal menyimpan laporan: " + e.getMessage());
            return false;
        }
    }

    /** Nama file yang disarankan untuk unduhan, misalnya laporan-keuangan_2026-06-01_2026-06-30.txt */
    public String getNamaFile() {
        return "laporan-" + getJenis().toLowerCase() + "_" + periodeMulai + "_" + periodeAkhir + ".txt";
    }

    protected String kepalaLaporan() {
        return "=".repeat(52) + "\n"
                + judul.toUpperCase() + "\n"
                + "Periode : " + FORMAT_TANGGAL.format(periodeMulai) + " s.d. " + FORMAT_TANGGAL.format(periodeAkhir) + "\n"
                + "Dibuat  : " + FORMAT_WAKTU.format(dibuatPada) + "\n"
                + "=".repeat(52) + "\n";
    }

    protected static String rupiah(double nilai) {
        return "Rp" + NumberFormat.getInstance(new Locale("id", "ID")).format(nilai);
    }

    protected boolean dalamPeriode(LocalDate tanggal) {
        return tanggal != null && !tanggal.isBefore(periodeMulai) && !tanggal.isAfter(periodeAkhir);
    }

    public String getJudul() { return judul; }
    public LocalDate getPeriodeMulai() { return periodeMulai; }
    public LocalDate getPeriodeAkhir() { return periodeAkhir; }
    public LocalDateTime getDibuatPada() { return dibuatPada; }
}
