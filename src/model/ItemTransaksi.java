package model;

import exception.JumlahTidakValidException;
import exception.ResepDokterDiperlukanException;
import exception.StokHabisException;
import java.util.Locale;

/**
 * Merepresentasikan satu baris item pembelian obat oleh seorang Pasien.
 * Menggunakan validasi polimorfik {@link Obat#isWajibResep()} tanpa instanceof.
 */
public class ItemTransaksi implements ValidatableTransaksi {

    private final Pasien pasien;
    private final Obat obat;
    private final int jumlah;
    private final String nomorResep;

    public ItemTransaksi(Pasien pasien, Obat obat, int jumlah, String nomorResep) {
        if (pasien == null) {
            throw new IllegalArgumentException("Objek pasien tidak boleh null.");
        }
        if (obat == null) {
            throw new IllegalArgumentException("Objek obat tidak boleh null.");
        }
        this.pasien = pasien;
        this.obat = obat;
        this.jumlah = jumlah;
        this.nomorResep = (nomorResep == null) ? "" : nomorResep.trim();
    }

    @Override
    public void validasiKelayakan()
            throws JumlahTidakValidException, StokHabisException, ResepDokterDiperlukanException {
        if (jumlah <= 0) {
            throw new JumlahTidakValidException(
                "Jumlah pembelian harus lebih dari 0 (diterima: " + jumlah + ")."
            );
        }
        if (jumlah > obat.getStok()) {
            throw new StokHabisException(
                "Stok " + obat.getNama() + " tidak mencukupi (tersedia: "
                + obat.getStok() + ", diminta: " + jumlah + ")."
            );
        }
        if (obat.isWajibResep() && nomorResep.isEmpty()) {
            throw new ResepDokterDiperlukanException(
                obat.getNama() + " adalah obat keras, nomor resep dokter wajib diisi!"
            );
        }
    }

    public long hitungSubtotal() {
        return obat.hitungHargaAkhir() * jumlah;
    }

    public Pasien getPasien() {
        return pasien;
    }

    public Obat getObat() {
        return obat;
    }

    public int getJumlah() {
        return jumlah;
    }

    public String getNomorResep() {
        return nomorResep;
    }

    @Override
    public String toString() {
        String infoResep = nomorResep.isEmpty() ? "-" : nomorResep;
        return String.format(
            Locale.US,
            "%s - %s x%d | Harga Unit: Rp%,d | Subtotal: Rp%,d | Resep: %s",
            obat.getKodeObat(), obat.getNama(), jumlah,
            obat.hitungHargaAkhir(), hitungSubtotal(), infoResep
        );
    }
}
