package model;

import java.util.List;
import java.util.Locale;

/**
 * Merepresentasikan obat keras (lingkaran merah) yang wajib disertai resep dokter
 * dengan tambahan biaya jasa peracikan per unit sediaan.
 */
public class ObatKerasResep extends Obat {

    private final String nomorIzinEdar;
    private final long biayaRacik;

    public ObatKerasResep(
            String kodeObat,
            String nama,
            long hargaDasar,
            int stok,
            List<String> daftarGejala,
            String nomorIzinEdar,
            long biayaRacik) {
        super(kodeObat, nama, hargaDasar, stok, daftarGejala);
        if (nomorIzinEdar == null || nomorIzinEdar.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor izin edar obat keras tidak boleh kosong.");
        }
        if (biayaRacik < 0) {
            throw new IllegalArgumentException("Biaya racik tidak boleh negatif.");
        }
        this.nomorIzinEdar = nomorIzinEdar.trim();
        this.biayaRacik = biayaRacik;
    }

    @Override
    public long hitungHargaAkhir() {
        return getHargaDasar() + biayaRacik;
    }

    @Override
    public boolean isWajibResep() {
        return true;
    }

    public String getNomorIzinEdar() {
        return nomorIzinEdar;
    }

    public long getBiayaRacik() {
        return biayaRacik;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(
            Locale.US,
            " | Obat Keras [Izin: %s, Racik: Rp%,d/unit]",
            nomorIzinEdar, biayaRacik
        );
    }
}
