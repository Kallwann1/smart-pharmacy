package model;

import exception.JumlahTidakValidException;
import exception.ResepDokterDiperlukanException;
import exception.StokHabisException;

/**
 * Kontrak standar untuk memvalidasi kelayakan transaksi item sebelum
 * stok dikurangi dan item dimasukkan ke keranjang kasir.
 */
public interface ValidatableTransaksi {

    /**
     * Memvalidasi kuantitas, kecukupan stok, dan kewajiban resep dokter secara polimorfik.
     *
     * @throws JumlahTidakValidException      jika kuantitas <= 0
     * @throws StokHabisException             jika kuantitas melebihi stok tersedia
     * @throws ResepDokterDiperlukanException jika obat wajib resep dibeli tanpa nomor resep
     */
    void validasiKelayakan()
            throws JumlahTidakValidException, StokHabisException, ResepDokterDiperlukanException;
}
