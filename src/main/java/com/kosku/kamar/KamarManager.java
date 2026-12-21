package com.kosku.kamar;

import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.auth.UserManager;
import com.kosku.util.CsvStorage;

import java.util.ArrayList;
import java.util.List;

public class KamarManager {
    private static final String FILE_DEFAULT = "data/kamar.csv";
    private final String filePath;
    private List<Kamar> daftarKamar;
    private UserManager userManager;

    public KamarManager(UserManager userManager) {
        this(FILE_DEFAULT, userManager);
    }

    // versi web: lokasi file ditentukan AppListener
    public KamarManager(String filePath, UserManager userManager) {
        this.filePath = filePath;
        this.userManager = userManager;
        this.daftarKamar = new ArrayList<>();
        loadFromCsv();
    }

    public synchronized void tambahKamar(Kamar k) {
        if (k == null || cariByNomor(k.getNomorKamar()) != null) {
            return;
        }
        daftarKamar.add(k);
        saveToCsv();
    }

    public synchronized boolean hapusKamar(String no) {
        for (int i = 0; i < daftarKamar.size(); i++) {
            Kamar k = daftarKamar.get(i);
            if (k.getNomorKamar().equalsIgnoreCase(no)) {
                if (k.getStatus() == StatusKamar.TERISI || k.getPenghuni() != null) {
                    return false; // Aturan bisnis: kamar TERISI tidak boleh dihapus
                }
                daftarKamar.remove(i);
                saveToCsv();
                return true;
            }
        }
        return false;
    }

    public synchronized List<Kamar> cariKamarKosong() {
        List<Kamar> kosong = new ArrayList<>();
        for (Kamar k : daftarKamar) {
            if (k.isTersedia()) {
                kosong.add(k);
            }
        }
        return kosong;
    }

    public synchronized boolean assignPenghuni(Kamar k, Penghuni p) {
        if (k == null || p == null) return false;
        if (!k.isTersedia() || !p.isAktif() || cariKamarPenghuni(p.getIdUser()) != null) {
            return false;
        }
        k.setPenghuni(p);
        k.setStatus(StatusKamar.TERISI);
        saveToCsv();
        return true;
    }

    // kamar yang sedang ditempati penghuni ini, null kalau belum punya kamar
    public synchronized Kamar cariKamarPenghuni(String idPenghuni) {
        for (Kamar k : daftarKamar) {
            if (k.getPenghuni() != null && k.getPenghuni().getIdUser().equals(idPenghuni)) {
                return k;
            }
        }
        return null;
    }

    public synchronized void checkOut(Kamar k) {
        if (k == null) return;
        Penghuni p = k.getPenghuni();
        if (p != null) {
            p.checkOut();
        }
        k.setPenghuni(null);
        k.setStatus(StatusKamar.TERSEDIA);
        saveToCsv();
        userManager.simpan();
    }

    public synchronized boolean ubahStatus(String no, StatusKamar statusBaru) {
        Kamar k = cariByNomor(no);
        if (k == null || statusBaru == null) return false;
        if (k.getPenghuni() != null && statusBaru != StatusKamar.TERISI) {
            return false; // harus check-out dulu
        }
        if (k.getPenghuni() == null && statusBaru == StatusKamar.TERISI) {
            return false; // harus lewat assignPenghuni
        }
        k.setStatus(statusBaru);
        saveToCsv();
        return true;
    }

    // filter daftar kamar berdasarkan tipe ("REGULER" / "VIP"); null atau kosong = semua
    public synchronized List<Kamar> filterByTipe(String tipe) {
        List<Kamar> hasil = new ArrayList<>();
        for (Kamar k : daftarKamar) {
            if (tipe == null || tipe.isBlank() || k.getTipeKamar().equalsIgnoreCase(tipe)) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public synchronized Kamar cariByNomor(String no) {
        if (no == null) return null;
        for (Kamar k : daftarKamar) {
            if (k.getNomorKamar().equalsIgnoreCase(no)) return k;
        }
        return null;
    }

    public synchronized List<Kamar> getSemuaKamar() {
        return new ArrayList<>(daftarKamar);
    }

    public synchronized void saveToCsv() {
        List<String[]> rows = new ArrayList<>();
        for (Kamar k : daftarKamar) {
            String penghuniId = k.getPenghuni() != null ? k.getPenghuni().getIdUser() : "";
            if (k instanceof KamarReguler) {
                KamarReguler kr = (KamarReguler) k;
                rows.add(new String[]{
                        "REGULER", kr.getNomorKamar(), String.valueOf(kr.getLantai()),
                        String.valueOf(kr.getHargaDasar()), kr.getStatus().name(),
                        String.valueOf(kr.isKipasAngin()), "false", "false", "0", penghuniId
                });
            } else if (k instanceof KamarVIP) {
                KamarVIP kv = (KamarVIP) k;
                rows.add(new String[]{
                        "VIP", kv.getNomorKamar(), String.valueOf(kv.getLantai()),
                        String.valueOf(kv.getHargaDasar()), kv.getStatus().name(),
                        "false", String.valueOf(kv.isAdaAC()), String.valueOf(kv.isKamarMandiDalam()),
                        String.valueOf(kv.getBiayaFasilitas()), penghuniId
                });
            }
        }
        CsvStorage.writeRows(filePath,
                "tipe;nomorKamar;lantai;hargaDasar;status;kipasAngin;adaAC;kamarMandiDalam;biayaFasilitas;idPenghuni", rows);
    }

    public synchronized void loadFromCsv() {
        daftarKamar.clear();
        List<String[]> rows = CsvStorage.readRows(filePath);
        for (String[] r : rows) {
            if (r.length < 10) continue;
            String tipe = r[0];
            String no = r[1];
            int lantai = Integer.parseInt(r[2]);
            double harga = Double.parseDouble(r[3]);
            StatusKamar status = StatusKamar.valueOf(r[4]);
            Kamar k;
            if ("VIP".equals(tipe)) {
                k = new KamarVIP(no, lantai, harga, status,
                        Boolean.parseBoolean(r[6]), Boolean.parseBoolean(r[7]), Double.parseDouble(r[8]));
            } else {
                k = new KamarReguler(no, lantai, harga, status, Boolean.parseBoolean(r[5]));
            }
            if (!r[9].isEmpty() && userManager != null) {
                User u = userManager.cariById(r[9]);
                if (u instanceof Penghuni p) {
                    k.setPenghuni(p);
                }
            }
            daftarKamar.add(k);
        }
    }
}
