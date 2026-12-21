package com.kosku.kamar;

import com.kosku.auth.Penghuni;
import com.kosku.auth.User;
import com.kosku.auth.UserManager;
import com.kosku.db.Koneksi;
import com.kosku.util.CsvStorage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class KamarManager {
    private final String filePath;
    private final boolean useDatabase;
    private final List<Kamar> daftarKamar;
    private final UserManager userManager;

    // Mode web / produksi: tersimpan di database MySQL
    public KamarManager(UserManager userManager) {
        this.filePath = null;
        this.useDatabase = true;
        this.userManager = userManager;
        this.daftarKamar = new ArrayList<>();
        loadFromCsv();
    }

    // Mode file CSV (untuk uji console tanpa MySQL)
    public KamarManager(String filePath, UserManager userManager) {
        this.filePath = filePath;
        this.useDatabase = false;
        this.userManager = userManager;
        this.daftarKamar = new ArrayList<>();
        loadFromCsv();
    }

    public synchronized void tambahKamar(Kamar k) {
        if (k == null || cariByNomor(k.getNomorKamar()) != null) {
            return;
        }
        daftarKamar.add(k);
        if (useDatabase) {
            upsertKamarDb(k);
        } else {
            saveToCsv();
        }
    }

    public synchronized boolean hapusKamar(String no) {
        for (int i = 0; i < daftarKamar.size(); i++) {
            Kamar k = daftarKamar.get(i);
            if (k.getNomorKamar().equalsIgnoreCase(no)) {
                if (k.getStatus() == StatusKamar.TERISI || k.getPenghuni() != null) {
                    return false; // Aturan bisnis: kamar TERISI tidak boleh dihapus
                }
                daftarKamar.remove(i);
                if (useDatabase) {
                    hapusKamarDb(k.getNomorKamar());
                } else {
                    saveToCsv();
                }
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
        if (useDatabase) {
            upsertKamarDb(k);
        } else {
            saveToCsv();
        }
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
        if (useDatabase) {
            upsertKamarDb(k);
        } else {
            saveToCsv();
        }
        if (userManager != null) {
            userManager.simpan();
        }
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
        if (useDatabase) {
            upsertKamarDb(k);
        } else {
            saveToCsv();
        }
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
        if (useDatabase) {
            for (Kamar k : daftarKamar) {
                upsertKamarDb(k);
            }
            return;
        }
        List<String[]> rows = new ArrayList<>();
        for (Kamar k : daftarKamar) {
            String penghuniId = k.getPenghuni() != null ? k.getPenghuni().getIdUser() : "";
            if (k instanceof KamarReguler kr) {
                rows.add(new String[]{
                        "REGULER", kr.getNomorKamar(), String.valueOf(kr.getLantai()),
                        String.valueOf(kr.getHargaDasar()), kr.getStatus().name(),
                        String.valueOf(kr.isKipasAngin()), "false", "false", "0", penghuniId
                });
            } else if (k instanceof KamarVIP kv) {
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
        if (useDatabase) {
            muatDariDb();
            return;
        }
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

    private void muatDariDb() {
        String sql = "SELECT tipe, nomor_kamar, lantai, harga_dasar, status, kipas_angin, "
                + "ada_ac, kamar_mandi_dalam, biaya_fasilitas, id_penghuni "
                + "FROM kamar ORDER BY lantai, nomor_kamar";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String tipe = rs.getString("tipe");
                String no = rs.getString("nomor_kamar");
                int lantai = rs.getInt("lantai");
                double harga = rs.getDouble("harga_dasar");
                StatusKamar status = StatusKamar.valueOf(rs.getString("status"));
                Kamar k;
                if ("VIP".equals(tipe)) {
                    k = new KamarVIP(no, lantai, harga, status,
                            rs.getBoolean("ada_ac"), rs.getBoolean("kamar_mandi_dalam"),
                            rs.getDouble("biaya_fasilitas"));
                } else {
                    k = new KamarReguler(no, lantai, harga, status, rs.getBoolean("kipas_angin"));
                }
                String idPenghuni = rs.getString("id_penghuni");
                if (idPenghuni != null && !idPenghuni.isEmpty() && userManager != null) {
                    User u = userManager.cariById(idPenghuni);
                    if (u instanceof Penghuni p) {
                        k.setPenghuni(p);
                    }
                }
                daftarKamar.add(k);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca tabel kamar dari MySQL", e);
        }
    }

    private void upsertKamarDb(Kamar k) {
        String sql = """
                INSERT INTO kamar (nomor_kamar, tipe, lantai, harga_dasar, status, kipas_angin, ada_ac, kamar_mandi_dalam, biaya_fasilitas, id_penghuni)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                  tipe = VALUES(tipe),
                  lantai = VALUES(lantai),
                  harga_dasar = VALUES(harga_dasar),
                  status = VALUES(status),
                  kipas_angin = VALUES(kipas_angin),
                  ada_ac = VALUES(ada_ac),
                  kamar_mandi_dalam = VALUES(kamar_mandi_dalam),
                  biaya_fasilitas = VALUES(biaya_fasilitas),
                  id_penghuni = VALUES(id_penghuni)
                """;
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNomorKamar());
            ps.setString(2, k.getTipeKamar());
            ps.setInt(3, k.getLantai());
            ps.setDouble(4, k.getHargaDasar());
            ps.setString(5, k.getStatus().name());
            if (k instanceof KamarReguler kr) {
                ps.setBoolean(6, kr.isKipasAngin());
                ps.setBoolean(7, false);
                ps.setBoolean(8, false);
                ps.setDouble(9, 0);
            } else if (k instanceof KamarVIP kv) {
                ps.setBoolean(6, false);
                ps.setBoolean(7, kv.isAdaAC());
                ps.setBoolean(8, kv.isKamarMandiDalam());
                ps.setDouble(9, kv.getBiayaFasilitas());
            } else {
                ps.setBoolean(6, false);
                ps.setBoolean(7, false);
                ps.setBoolean(8, false);
                ps.setDouble(9, 0);
            }
            if (k.getPenghuni() != null) {
                ps.setString(10, k.getPenghuni().getIdUser());
            } else {
                ps.setNull(10, Types.VARCHAR);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan kamar ke MySQL: " + k.getNomorKamar(), e);
        }
    }

    private void hapusKamarDb(String nomorKamar) {
        String sql = "DELETE FROM kamar WHERE nomor_kamar = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomorKamar);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menghapus kamar dari MySQL: " + nomorKamar, e);
        }
    }
}
