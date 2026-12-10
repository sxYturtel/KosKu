package com.kosku.tagihan;

import com.kosku.auth.Penghuni;
import com.kosku.db.Koneksi;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class TagihanManager {
    private static final String PILIH_TAGIHAN =
            "SELECT t.*, p.id AS id_bayar, p.tanggal_bayar, p.metode, p.detail "
            + "FROM tagihan t LEFT JOIN pembayaran p ON p.id_tagihan = t.id ";

    // return null kalau data tidak valid atau tagihan periode itu sudah ada
    public Tagihan buatTagihan(Penghuni p, YearMonth periode, long jumlah, LocalDate jatuhTempo) {
        if (p == null || !p.isAktif() || periode == null || jumlah <= 0 || jatuhTempo == null) {
            return null;
        }
        String sql = "INSERT INTO tagihan (id_penghuni, periode, jumlah, jatuh_tempo) VALUES (?,?,?,?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, p.getIdUser());
            s.setString(2, periode.toString());
            s.setLong(3, jumlah);
            s.setDate(4, Date.valueOf(jatuhTempo));
            s.executeUpdate();
            try (ResultSet r = s.getGeneratedKeys()) {
                r.next();
                return new Tagihan(String.valueOf(r.getInt(1)), p.getIdUser(), periode, jumlah, jatuhTempo);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan tagihan", e);
        }
    }

    // pembayaran harus penuh; return null kalau gagal
    public Pembayaran bayar(String idTagihan, PaymentMethod metode) {
        Tagihan t = cariTagihan(idTagihan);
        if (t == null || metode == null || t.getStatus() == StatusTagihan.LUNAS
                || !metode.proses(t.getJumlah())) {
            return null;
        }
        String sql = "INSERT INTO pembayaran (id_tagihan, tanggal_bayar, metode, detail) VALUES (?,?,?,?)";
        try (Connection c = Koneksi.buka();
             PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            LocalDate hariIni = LocalDate.now();
            s.setString(1, t.getIdTagihan());
            s.setDate(2, Date.valueOf(hariIni));
            s.setString(3, metode.getNama());
            s.setString(4, metode.getDetail());
            s.executeUpdate();
            t.tandaiLunas();
            try (ResultSet r = s.getGeneratedKeys()) {
                r.next();
                return new Pembayaran(String.valueOf(r.getInt(1)), t, hariIni,
                        metode.getNama(), metode.getDetail());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            return null; // sudah dibayar lewat permintaan lain
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan pembayaran", e);
        }
    }

    public Tagihan cariTagihan(String idTagihan) {
        return getSemuaTagihan().stream()
                .filter(t -> t.getIdTagihan().equals(idTagihan))
                .findFirst().orElse(null);
    }

    public List<Tagihan> getSemuaTagihan() {
        List<Tagihan> hasil = new ArrayList<>();
        muat(hasil, new ArrayList<>());
        return hasil;
    }

    public List<Tagihan> getTagihanPenghuni(String idPenghuni) {
        return getSemuaTagihan().stream()
                .filter(t -> t.getIdPenghuni().equals(idPenghuni)).toList();
    }

    public List<Tagihan> getTunggakan() {
        return getSemuaTagihan().stream()
                .filter(t -> t.getStatus() != StatusTagihan.LUNAS).toList();
    }

    public List<Pembayaran> getSemuaPembayaran() {
        List<Pembayaran> hasil = new ArrayList<>();
        muat(new ArrayList<>(), hasil);
        return hasil;
    }

    public List<Pembayaran> getRiwayatPembayaran(String idPenghuni) {
        return getSemuaPembayaran().stream()
                .filter(b -> b.getTagihan().getIdPenghuni().equals(idPenghuni)).toList();
    }

    public long getTotalPemasukan(YearMonth bulan) {
        return getSemuaPembayaran().stream()
                .filter(b -> YearMonth.from(b.getTanggalBayar()).equals(bulan))
                .mapToLong(Pembayaran::getJumlah).sum();
    }

    private void muat(List<Tagihan> tagihan, List<Pembayaran> pembayaran) {
        try (Connection c = Koneksi.buka();
             PreparedStatement s = c.prepareStatement(PILIH_TAGIHAN + "ORDER BY t.id DESC");
             ResultSet r = s.executeQuery()) {
            while (r.next()) {
                Tagihan t = new Tagihan(r.getString("id"), r.getString("id_penghuni"),
                        YearMonth.parse(r.getString("periode")), r.getLong("jumlah"),
                        r.getDate("jatuh_tempo").toLocalDate());
                tagihan.add(t);
                String idBayar = r.getString("id_bayar");
                if (idBayar != null) {
                    t.tandaiLunas();
                    pembayaran.add(new Pembayaran(idBayar, t, r.getDate("tanggal_bayar").toLocalDate(),
                            r.getString("metode"), r.getString("detail")));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca data tagihan", e);
        }
    }
}
