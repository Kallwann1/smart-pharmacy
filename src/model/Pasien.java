package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Model data pasien apotek yang terhubung dengan transaksi kasir dan
 * konsisten dengan fakta pasien/2 pada Knowledge Base Prolog.
 */
public class Pasien {

    private final String idPasien;
    private final String nama;
    private final List<String> riwayatPenyakit;
    private final List<String> riwayatTransaksi;

    public Pasien(String idPasien, String nama, List<String> riwayatPenyakit) {
        if (idPasien == null || idPasien.trim().isEmpty()) {
            throw new IllegalArgumentException("ID pasien tidak boleh kosong.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pasien tidak boleh kosong.");
        }
        this.idPasien = idPasien.trim().toUpperCase(Locale.ROOT);
        this.nama = nama.trim();
        this.riwayatPenyakit = new ArrayList<>();
        this.riwayatTransaksi = new ArrayList<>();
        if (riwayatPenyakit != null) {
            for (String penyakit : riwayatPenyakit) {
                if (penyakit != null && !penyakit.trim().isEmpty()) {
                    simpanRiwayat(penyakit);
                }
            }
        }
    }

    public void tambahRiwayatPenyakit(String penyakit) {
        if (penyakit == null || penyakit.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama penyakit tidak boleh kosong.");
        }
        simpanRiwayat(penyakit);
    }

    public void catatTransaksi(String ringkasanTransaksi) {
        if (ringkasanTransaksi != null && !ringkasanTransaksi.trim().isEmpty()) {
            riwayatTransaksi.add(ringkasanTransaksi.trim());
        }
    }

    private void simpanRiwayat(String penyakit) {
        String normalized = penyakit.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "_");
        if (!riwayatPenyakit.contains(normalized)) {
            riwayatPenyakit.add(normalized);
        }
    }

    public String getIdPasien() {
        return idPasien;
    }

    public String getNama() {
        return nama;
    }

    public List<String> getRiwayatPenyakit() {
        return Collections.unmodifiableList(riwayatPenyakit);
    }

    public List<String> getRiwayatTransaksi() {
        return Collections.unmodifiableList(riwayatTransaksi);
    }

    @Override
    public String toString() {
        String riwayat = riwayatPenyakit.isEmpty() ? "[]" : riwayatPenyakit.toString();
        return String.format(
            "[%s] %-12s | Riwayat Penyakit: %-16s | Transaksi Selesai: %d",
            idPasien, nama, riwayat, riwayatTransaksi.size()
        );
    }
}
