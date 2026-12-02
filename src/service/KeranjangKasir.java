package service;

import exception.JumlahTidakValidException;
import exception.ResepDokterDiperlukanException;
import exception.StokHabisException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import model.ItemTransaksi;
import model.Pasien;

/**
 * Mengelola sesi keranjang kasir aktif untuk satu pasien:
 * validasi item, pengurangan stok, kalkulasi total Stream API (long),
 * pencatatan riwayat transaksi pasien saat checkout, serta rollback pembatalan.
 */
public class KeranjangKasir {

    private Pasien pasienAktif;
    private final List<ItemTransaksi> daftarItem = new ArrayList<>();

    public void setPasienAktif(Pasien pasien) {
        if (pasien == null) {
            throw new IllegalArgumentException("Pasien aktif tidak boleh null.");
        }
        if (!daftarItem.isEmpty() && pasienAktif != null
                && !pasienAktif.getIdPasien().equals(pasien.getIdPasien())) {
            throw new IllegalStateException(
                "Selesaikan atau batalkan keranjang pasien " + pasienAktif.getIdPasien()
                + " terlebih dahulu sebelum mengganti pasien."
            );
        }
        this.pasienAktif = pasien;
    }

    /**
     * Memvalidasi item secara polimorfik, mengurangi stok obat, lalu memasukkannya ke keranjang.
     */
    public void tambahItem(ItemTransaksi item)
            throws JumlahTidakValidException, StokHabisException, ResepDokterDiperlukanException {
        if (item == null) {
            throw new IllegalArgumentException("Item transaksi tidak boleh null.");
        }
        if (pasienAktif == null) {
            setPasienAktif(item.getPasien());
        } else if (!pasienAktif.getIdPasien().equals(item.getPasien().getIdPasien())) {
            throw new IllegalStateException(
                "Item milik pasien " + item.getPasien().getIdPasien()
                + " tidak cocok dengan pasien aktif keranjang " + pasienAktif.getIdPasien() + "."
            );
        }

        item.validasiKelayakan();
        item.getObat().kurangiStok(item.getJumlah());
        daftarItem.add(item);
    }

    /**
     * Fitur J3 (Stream API 2): Mengagregasi total tagihan rupiah bulat (long) secara polimorfik.
     */
    public long hitungTotalBayar() {
        return daftarItem.stream()
                .mapToLong(ItemTransaksi::hitungSubtotal)
                .sum();
    }

    /**
     * Menyelesaikan transaksi, mencatat ringkasan ke riwayatTransaksi Pasien, dan mengosongkan keranjang.
     */
    public long checkout() {
        if (daftarItem.isEmpty()) {
            throw new IllegalStateException("Keranjang masih kosong, tidak ada transaksi untuk di-checkout.");
        }
        long total = hitungTotalBayar();
        String daftarRingkas = daftarItem.stream()
                .map(i -> i.getObat().getKodeObat() + " x" + i.getJumlah())
                .collect(Collectors.joining(", "));
        if (pasienAktif != null) {
            pasienAktif.catatTransaksi(
                String.format(Locale.US, "Items: [%s] | Total: Rp%,d", daftarRingkas, total)
            );
        }
        daftarItem.clear();
        return total;
    }

    /**
     * Fitur J4: Membatalkan seluruh item di keranjang dan mengembalikan stok fisik obat ke katalog.
     */
    public int batalkanSemua() {
        int jumlahItem = daftarItem.size();
        for (ItemTransaksi item : daftarItem) {
            item.getObat().tambahStok(item.getJumlah());
        }
        daftarItem.clear();
        return jumlahItem;
    }

    /**
     * Stage 5 Helper: Menghasilkan query resep_aman([...]). siap uji di SWI-Prolog.
     */
    public String getQueryResepProlog() {
        String daftarKode = daftarItem.stream()
                .map(item -> item.getObat().getKodeObat().toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(", "));
        return "resep_aman([" + daftarKode + "]).";
    }

    public Pasien getPasienAktif() {
        return pasienAktif;
    }

    public List<ItemTransaksi> getDaftarItem() {
        return Collections.unmodifiableList(daftarItem);
    }

    public boolean isKosong() {
        return daftarItem.isEmpty();
    }
}
