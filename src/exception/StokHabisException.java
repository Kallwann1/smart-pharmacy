package exception;

/**
 * Checked exception yang dilempar ketika jumlah pembelian melebihi
 * stok fisik obat yang tersedia di katalog apotek.
 */
public class StokHabisException extends Exception {

    private static final long serialVersionUID = 1L;

    public StokHabisException(String pesan) {
        super(pesan);
    }
}
