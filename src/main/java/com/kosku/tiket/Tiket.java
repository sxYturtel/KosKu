package com.kosku.tiket;

import com.kosku.auth.Penghuni;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

public abstract class Tiket {
    protected String idTiket;
    protected String deskripsi;
    protected LocalDate tanggalBuat;
    protected StatusTiket status;
    private final Penghuni pengaju;

    // dipakai saat penghuni membuat tiket baru
    protected Tiket(String idTiket, Penghuni pengaju, String deskripsi) {
        this(idTiket, pengaju, deskripsi, LocalDate.now(), StatusTiket.DIAJUKAN);
    }

    // dipakai saat data dibaca dari file
    protected Tiket(String idTiket, Penghuni pengaju, String deskripsi,
                    LocalDate tanggalBuat, StatusTiket status) {
        if (idTiket == null || idTiket.isBlank()) {
            throw new IllegalArgumentException("ID tiket tidak boleh kosong");
        }
        if (pengaju == null) {
            throw new IllegalArgumentException("Tiket harus punya penghuni pengaju");
        }
        if (deskripsi == null || deskripsi.isBlank()) {
            throw new IllegalArgumentException("Deskripsi tiket tidak boleh kosong");
        }
        this.idTiket = idTiket;
        this.pengaju = pengaju;
        this.deskripsi = deskripsi.trim();
        this.tanggalBuat = tanggalBuat;
        this.status = status;
    }

    public String getIdTiket() { return idTiket; }
    public String getDeskripsi() { return deskripsi; }
    public LocalDate getTanggalBuat() { return tanggalBuat; }
    public StatusTiket getStatus() { return status; }
    public Penghuni getPengaju() { return pengaju; }

    // melempar IllegalStateException kalau perubahan status tidak sesuai alur
    public void updateStatus(StatusTiket s) {
        if (!status.bolehBerubahKe(s)) {
            throw new IllegalStateException("Status tiket tidak bisa diubah dari "
                    + status.getLabel() + " ke " + (s == null ? "null" : s.getLabel()));
        }
        this.status = s;
    }

    public String getDetail() {
        return "[" + idTiket + "] " + getJenis()
                + " | Pengaju: " + pengaju.getNama()
                + " | Tanggal: " + tanggalBuat
                + " | Status: " + status.getLabel()
                + " | Deskripsi: " + deskripsi;
    }

    // aturan proses tiket berbeda tiap jenis; mengembalikan keterangan hasil proses
    public abstract String prosesTiket();

    public abstract String getJenis();

    abstract String toCsv();

    // true kalau tiket masuk ke status DIPROSES (atau memang sedang diproses)
    protected boolean mulaiProses() {
        if (status == StatusTiket.DIAJUKAN) {
            updateStatus(StatusTiket.DIPROSES);
            return true;
        }
        return status == StatusTiket.DIPROSES;
    }

    protected String pesanTidakBisaDiproses() {
        return "Tiket " + idTiket + " berstatus " + status.getLabel() + ", tidak bisa diproses lagi";
    }

    // bagian awal baris CSV yang sama untuk semua jenis tiket
    protected String dasarCsv(String kodeJenis) {
        return String.join(",", kodeJenis, idTiket, pengaju.getIdUser(),
                enkode(deskripsi), tanggalBuat.toString(), status.name());
    }

    // teks bebas di-encode supaya koma dan baris baru tidak merusak format CSV
    static String enkode(String s) {
        return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8);
    }

    static String dekode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }
}
