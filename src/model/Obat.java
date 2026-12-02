package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Abstract class cetak biru seluruh produk obat di Smart Pharmacy.
 * Menyimpan identitas, harga dasar dalam rupiah bulat (long), stok,
 * daftar indikasi gejala, serta kontrak polimorfik harga akhir dan kewajiban resep.
 */
public abstract class Obat {

    private final String kodeObat;
    private final String nama;
    private final long hargaDasar;
    private int stok;
    private final List<String> daftarGejala;

    protected Obat(String kodeObat, String nama, long hargaDasar, int stok, List<String> daftarGejala) {
        if (kodeObat == null || kodeObat.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode obat tidak boleh kosong.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama obat tidak boleh kosong.");
        }
        if (hargaDasar <= 0) {
            throw new IllegalArgumentException("Harga dasar harus lebih dari 0.");
        }
        if (stok < 0) {
            throw new IllegalArgumentException("Stok awal tidak boleh negatif.");
        }
        this.kodeObat = kodeObat.trim().toUpperCase(Locale.ROOT);
        this.nama = nama.trim();
        this.hargaDasar = hargaDasar;
        this.stok = stok;
        this.daftarGejala = new ArrayList<>();
        if (daftarGejala != null) {
            for (String gejala : daftarGejala) {
                if (gejala != null && !gejala.trim().isEmpty()) {
                    String normalized = normalisasiSnakeCase(gejala);
                    if (!this.daftarGejala.contains(normalized)) {
                        this.daftarGejala.add(normalized);
                    }
                }
            }
        }
    }

    /**
     * Menghitung harga jual akhir per unit dalam Rupiah bulat (long).
     */
    public abstract long hitungHargaAkhir();

    /**
     * Menentukan secara polimorfik apakah obat ini wajib disertai resep dokter.
     */
    public abstract boolean isWajibResep();

    public void kurangiStok(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus > 0.");
        }
        if (qty > this.stok) {
            throw new IllegalArgumentException(
                "Stok " + nama + " tidak mencukupi (tersedia: " + this.stok + ", diminta: " + qty + ")."
            );
        }
        this.stok -= qty;
    }

    public void tambahStok(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus > 0.");
        }
        this.stok += qty;
    }

    public boolean memilikiGejala(String gejala) {
        if (gejala == null || gejala.trim().isEmpty()) {
            return false;
        }
        return daftarGejala.contains(normalisasiSnakeCase(gejala));
    }

    private static String normalisasiSnakeCase(String teks) {
        return teks.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "_");
    }

    public String getKodeObat() {
        return kodeObat;
    }

    public String getNama() {
        return nama;
    }

    public long getHargaDasar() {
        return hargaDasar;
    }

    public int getStok() {
        return stok;
    }

    public List<String> getDaftarGejala() {
        return Collections.unmodifiableList(daftarGejala);
    }

    @Override
    public String toString() {
        String gejalaStr = daftarGejala.isEmpty() ? "-" : String.join(", ", daftarGejala);
        return String.format(
            Locale.US,
            "[%s] %-16s | Dasar: Rp%,d | Akhir: Rp%,d | Stok: %-2d | Gejala: [%s]",
            kodeObat, nama, hargaDasar, hitungHargaAkhir(), stok, gejalaStr
        );
    }
}
