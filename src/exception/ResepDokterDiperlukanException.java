package exception;

/**
 * Checked exception yang dilempar ketika transaksi pembelian obat keras
 * ({@link model.ObatKerasResep}) diproses tanpa nomor resep dokter yang valid.
 */
public class ResepDokterDiperlukanException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Membuat instance ResepDokterDiperlukanException dengan pesan kesalahan spesifik.
     *
     * @param pesan penjelasan penyebab wajib resep dokter
     */
    public ResepDokterDiperlukanException(String pesan) {
        super(pesan);
    }
}
