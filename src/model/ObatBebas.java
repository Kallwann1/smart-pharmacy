package model;

import java.util.List;
import java.util.Locale;

/**
 * Merepresentasikan obat bebas (OTC) yang dapat dibeli tanpa resep dokter
 * dengan pengenaan PPN standar 11% (dibulatkan ke Rupiah bulat).
 */
public class ObatBebas extends Obat {

    public static final double DEFAULT_PPN = 0.11;

    private final double tarifPpn;

    public ObatBebas(String kodeObat, String nama, long hargaDasar, int stok, List<String> daftarGejala) {
        this(kodeObat, nama, hargaDasar, stok, daftarGejala, DEFAULT_PPN);
    }

    public ObatBebas(
            String kodeObat,
            String nama,
            long hargaDasar,
            int stok,
            List<String> daftarGejala,
            double tarifPpn) {
        super(kodeObat, nama, hargaDasar, stok, daftarGejala);
        if (tarifPpn < 0) {
            throw new IllegalArgumentException("Tarif PPN tidak boleh negatif.");
        }
        this.tarifPpn = tarifPpn;
    }

    @Override
    public long hitungHargaAkhir() {
        return Math.round(getHargaDasar() * (1.0 + tarifPpn));
    }

    @Override
    public boolean isWajibResep() {
        return false;
    }

    public double getTarifPpn() {
        return tarifPpn;
    }

    public String getInfoKategori() {
        return "Obat Bebas (OTC) - PPN " + Math.round(tarifPpn * 100) + "%";
    }

    @Override
    public String toString() {
        return super.toString() + String.format(Locale.US, " | %s", getInfoKategori());
    }
}
