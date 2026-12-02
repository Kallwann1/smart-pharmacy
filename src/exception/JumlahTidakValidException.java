package exception;

/**
 * Checked exception yang dilempar ketika jumlah/kuantitas pembelian tidak valid
 * (bernilai 0 atau negatif).
 */
public class JumlahTidakValidException extends Exception {

    private static final long serialVersionUID = 1L;

    public JumlahTidakValidException(String pesan) {
        super(pesan);
    }
}
