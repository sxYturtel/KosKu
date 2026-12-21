package com.kosku.auth;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private List<User> daftarUser = new ArrayList<>();
    private final Path fileData;

    public UserManager(String pathFile) {
        this.fileData = Paths.get(pathFile);
        muat();
    }

    // return user kalau username dan password benar, null kalau salah
    public User autentikasi(String username, String password) {
        for (User u : daftarUser) {
            if (u.login(username, password)) {
                return u;
            }
        }
        return null;
    }

    public boolean registrasiPenghuni(Penghuni p) {
        if (p == null || cariUsername(p.getUsername()) != null) {
            return false;
        }
        daftarUser.add(p);
        simpan();
        return true;
    }

    public boolean hapusPenghuni(String id) {
        boolean terhapus = daftarUser.removeIf(
                u -> u instanceof Penghuni && u.getIdUser().equals(id));
        if (terhapus) {
            simpan();
        }
        return terhapus;
    }

    public List<Penghuni> cariPenghuni(String keyword) {
        String kata = keyword == null ? "" : keyword.toLowerCase();
        List<Penghuni> hasil = new ArrayList<>();
        for (Penghuni p : getSemuaPenghuni()) {
            if (p.getNama().toLowerCase().contains(kata)
                    || p.getUsername().toLowerCase().contains(kata)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public List<Penghuni> getSemuaPenghuni() {
        List<Penghuni> hasil = new ArrayList<>();
        for (User u : daftarUser) {
            if (u instanceof Penghuni) {
                hasil.add((Penghuni) u);
            }
        }
        return hasil;
    }

    public boolean ubahPassword(User user, String lama, String baru) {
        boolean berhasil = user.ubahPassword(lama, baru);
        if (berhasil) {
            simpan();
        }
        return berhasil;
    }

    public String buatIdPenghuni() {
        int maks = 0;
        for (Penghuni p : getSemuaPenghuni()) {
            try {
                maks = Math.max(maks, Integer.parseInt(p.getIdUser().substring(1)));
            } catch (NumberFormatException e) {
                // abaikan id yang formatnya beda
            }
        }
        return String.format("P%03d", maks + 1);
    }

    // dipanggil setelah ada perubahan di objek, misalnya Penghuni.checkOut()
    public void simpan() {
        List<String> baris = new ArrayList<>();
        for (User u : daftarUser) {
            baris.add(u.toCsv());
        }
        try {
            if (fileData.getParent() != null) {
                Files.createDirectories(fileData.getParent());
            }
            Files.write(fileData, baris);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data user: " + e.getMessage());
        }
    }

    private void muat() {
        if (!Files.exists(fileData)) {
            // data awal: satu akun admin default
            daftarUser.add(new Admin("A001", "Admin KosKu", "admin", "admin123",
                    "080000000000", "ADM-001"));
            simpan();
            return;
        }
        try {
            for (String baris : Files.readAllLines(fileData)) {
                if (baris.isBlank()) continue;
                String[] k = baris.split(",", -1);
                if (k[0].equals("ADMIN")) {
                    daftarUser.add(new Admin(k[1], k[2], k[3], k[4], k[5], k[6]));
                } else if (k[0].equals("PENGHUNI")) {
                    LocalDate keluar = k[7].isEmpty() ? null : LocalDate.parse(k[7]);
                    daftarUser.add(new Penghuni(k[1], k[2], k[3], k[4], k[5],
                            LocalDate.parse(k[6]), keluar, Boolean.parseBoolean(k[8])));
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca data user: " + e.getMessage());
        }
    }

    public User cariById(String idUser) {
        for (User u : daftarUser) {
            if (u.getIdUser().equals(idUser)) {
                return u;
            }
        }
        return null;
    }

    private User cariUsername(String username) {
        for (User u : daftarUser) {
            if (u.getUsername().equals(username)) {
                return u;
            }
        }
        return null;
    }
}
