package com.kosku.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Baca/tulis file CSV sederhana dengan pemisah ';' dan satu baris header.
 * Dipakai bersama oleh class manager (KamarManager, TagihanManager).
 */
public final class CsvStorage {
    private static final String PEMISAH = ";";

    private CsvStorage() {}

    public static void writeRows(String pathFile, String header, List<String[]> rows) {
        Path file = Paths.get(pathFile);
        List<String> baris = new ArrayList<>();
        baris.add(header);
        for (String[] r : rows) {
            baris.add(String.join(PEMISAH, r));
        }
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.write(file, baris, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan " + pathFile + ": " + e.getMessage());
        }
    }

    // baris header dilewati; return list kosong kalau file belum ada
    public static List<String[]> readRows(String pathFile) {
        Path file = Paths.get(pathFile);
        List<String[]> hasil = new ArrayList<>();
        if (!Files.exists(file)) {
            return hasil;
        }
        try {
            List<String> baris = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 1; i < baris.size(); i++) {
                if (!baris.get(i).isBlank()) {
                    hasil.add(baris.get(i).split(PEMISAH, -1));
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca " + pathFile + ": " + e.getMessage());
        }
        return hasil;
    }

    // teks bebas (nama, keterangan) dibersihkan supaya tidak merusak format satu-baris-satu-data
    public static String bersihkan(String s) {
        return s == null ? "" : s.replace(PEMISAH, ",").replace("\r", " ").replace("\n", " ");
    }
}
