import exception.JumlahTidakValidException;
import exception.ResepDokterDiperlukanException;
import exception.StokHabisException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import model.ItemTransaksi;
import model.Obat;
import model.ObatBebas;
import model.ObatKerasResep;
import model.Pasien;
import service.ApotekManager;
import service.KeranjangKasir;

/**
 * Entry point aplikasi CLI Smart Pharmacy Advisor & Inventory System (Pertemuan 13 - v2.0).
 * Menggunakan perulangan menu interaktif dengan pembacaan baris defensif.
 */
public class Main {

    private static final Path DEFAULT_PROLOG_SYNC = Path.of("prolog", "kb_sync.pl");

    public static void main(String[] args) {
        ApotekManager manager = new ApotekManager();
        manager.muatDataAwal();

        Scanner scanner = new Scanner(System.in);
        boolean berjalan = true;

        System.out.println("====================================================================");
        System.out.println("  SMART PHARMACY ADVISOR & INVENTORY SYSTEM (v2.0 - Kelompok 2)");
        System.out.println("  [!] Disclaimer: Sistem pendukung keputusan awal apoteker (CWA),");
        System.out.println("      bukan pengganti diagnosis klinis dokter.");
        System.out.println("====================================================================");

        while (berjalan) {
            tampilkanMenu(manager.getKeranjangAktif());
            System.out.print("Pilih menu [0-7]: ");
            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1" -> menuKatalogDanCariGejala(scanner, manager);
                case "2" -> menuManajemenData(scanner, manager);
                case "3" -> menuTambahKeranjang(scanner, manager);
                case "4" -> tampilkanStokKritis(manager);
                case "5" -> menuCheckout(manager);
                case "6" -> menuBatalkanTransaksi(manager);
                case "7" -> menuExportProlog(manager);
                case "0" -> {
                    berjalan = false;
                    System.out.println("Terima kasih telah menggunakan Smart Pharmacy System.");
                }
                default -> System.out.println("[PERINGATAN] Pilihan '" + pilihan + "' tidak valid. Masukkan angka 0-7.");
            }
        }
        scanner.close();
    }

    private static void tampilkanMenu(KeranjangKasir keranjang) {
        String infoPasien = (keranjang.getPasienAktif() == null)
                ? "Belum dipilih"
                : keranjang.getPasienAktif().getIdPasien() + " - " + keranjang.getPasienAktif().getNama()
                  + " " + keranjang.getPasienAktif().getRiwayatPenyakit();
        System.out.println("\n--------------------------- MENU UTAMA ---------------------------");
        System.out.println("Pasien Aktif: " + infoPasien + " | Item Keranjang: " + keranjang.getDaftarItem().size());
        System.out.println("------------------------------------------------------------------");
        System.out.println("1. Lihat Katalog Obat, Cari by Gejala [Stream] & Data Pasien");
        System.out.println("2. Manajemen Data: Tambah Obat / Restock / Pasien Baru   [J1]");
        System.out.println("3. Pilih Pasien & Tambah Item ke Keranjang Kasir         [J2]");
        System.out.println("4. Cek Obat Stok Kritis (Stream Filter <= 5)             [J3]");
        System.out.println("5. Checkout & Hitung Total Bayar + Query Prolog          [J3]");
        System.out.println("6. Batalkan Transaksi Aktif (Rollback Stok)              [J4]");
        System.out.println("7. Ekspor Sinkronisasi Data ke Prolog (prolog/kb_sync.pl)[J1]");
        System.out.println("0. Keluar");
        System.out.println("------------------------------------------------------------------");
    }

    private static void menuKatalogDanCariGejala(Scanner scanner, ApotekManager manager) {
        System.out.println("\n--- KATALOG OBAT APOTEK ---");
        for (Obat obat : manager.getKatalogObat().values()) {
            System.out.println("  " + obat);
        }
        System.out.println("\n--- DAFTAR PASIEN TERDAFTAR ---");
        for (Pasien pasien : manager.getDaftarPasien().values()) {
            System.out.println("  " + pasien);
        }
        System.out.print("\nFilter obat berdasarkan gejala? (ketik gejala mis. demam, atau Enter untuk lewati): ");
        String gejala = scanner.nextLine().trim();
        if (!gejala.isEmpty()) {
            List<Obat> hasil = manager.cariObatByGejala(gejala);
            System.out.println("--- HASIL FILTER STREAM GEJALA '" + gejala + "' ---");
            if (hasil.isEmpty()) {
                System.out.println("  Tidak ditemukan obat untuk gejala '" + gejala + "'.");
            } else {
                for (Obat o : hasil) {
                    System.out.println("  [COCOK] " + o);
                }
            }
        }
    }

    private static void menuManajemenData(Scanner scanner, ApotekManager manager) {
        System.out.println("\n--- MANAJEMEN DATA [J1] ---");
        System.out.println("a. Tambah Obat Baru");
        System.out.println("b. Tambah Stok Obat");
        System.out.println("c. Daftar Pasien Baru");
        System.out.print("Pilih sub-menu [a/b/c]: ");
        String sub = scanner.nextLine().trim().toLowerCase(Locale.ROOT);

        try {
            switch (sub) {
                case "a" -> {
                    System.out.print("Kode Obat (mis. OB009): ");
                    String kode = scanner.nextLine().trim();
                    System.out.print("Nama Obat: ");
                    String nama = scanner.nextLine().trim();
                    long harga = bacaLong(scanner, "Harga Dasar (Rp, bilangan bulat): ");
                    int stok = bacaInt(scanner, "Stok Awal: ");
                    System.out.print("Daftar Gejala (pisahkan koma, mis. demam, sakit_kepala): ");
                    List<String> gejala = parseDaftarKoma(scanner.nextLine());
                    System.out.print("Kategori (1=Obat Bebas, 2=Obat Keras Resep): ");
                    String kat = scanner.nextLine().trim();

                    if ("1".equals(kat)) {
                        Obat baru = new ObatBebas(kode, nama, harga, stok, gejala);
                        manager.tambahObat(baru);
                        System.out.println("[OK] Obat bebas ditambahkan: " + baru);
                    } else if ("2".equals(kat)) {
                        System.out.print("Nomor Izin Edar: ");
                        String izin = scanner.nextLine().trim();
                        long racik = bacaLong(scanner, "Biaya Racik per unit (Rp): ");
                        Obat baru = new ObatKerasResep(kode, nama, harga, stok, gejala, izin, racik);
                        manager.tambahObat(baru);
                        System.out.println("[OK] Obat keras ditambahkan: " + baru);
                    } else {
                        System.out.println("[PERINGATAN] Kategori harus 1 atau 2.");
                    }
                }
                case "b" -> {
                    System.out.print("Masukkan Kode Obat: ");
                    String kode = scanner.nextLine().trim();
                    int qty = bacaInt(scanner, "Jumlah penambahan stok: ");
                    manager.perbaruiStokObat(kode, qty);
                    System.out.println("[OK] Stok diperbarui: " + manager.cariObat(kode));
                }
                case "c" -> {
                    System.out.print("ID Pasien (mis. P004): ");
                    String id = scanner.nextLine().trim();
                    System.out.print("Nama Pasien: ");
                    String nama = scanner.nextLine().trim();
                    System.out.print("Riwayat penyakit (pisahkan koma, kosongkan bila tidak ada): ");
                    List<String> riwayat = parseDaftarKoma(scanner.nextLine());
                    Pasien baru = new Pasien(id, nama, riwayat);
                    manager.daftarPasienBaru(baru);
                    System.out.println("[OK] Pasien terdaftar: " + baru);
                }
                default -> System.out.println("[PERINGATAN] Sub-menu tidak dikenal.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR INPUT] " + e.getMessage());
        }
    }

    private static void menuTambahKeranjang(Scanner scanner, ApotekManager manager) {
        System.out.println("\n--- TAMBAH ITEM KE KERANJANG [J2] ---");
        try {
            System.out.print("Masukkan ID Pasien (mis. P001): ");
            String idPasien = scanner.nextLine().trim();
            Pasien pasien = manager.cariPasien(idPasien);

            if (!pasien.getRiwayatPenyakit().isEmpty()) {
                System.out.println("[PERINGATAN MEDIS] Pasien " + pasien.getNama()
                        + " memiliki riwayat: " + pasien.getRiwayatPenyakit());
                System.out.println("[TIPS PROLOG] Uji kontraindikasi di SWI-Prolog: ?- alasan_ditolak("
                        + pasien.getIdPasien().toLowerCase(Locale.ROOT) + ", Obat, Penyakit).");
            }

            System.out.print("Masukkan Kode Obat (mis. OB001): ");
            String kode = scanner.nextLine().trim();
            int qty = bacaInt(scanner, "Jumlah beli: ");
            System.out.print("Nomor Resep Dokter (tekan Enter jika obat bebas): ");
            String noResep = scanner.nextLine().trim();

            ItemTransaksi item = manager.tambahKeKeranjang(idPasien, kode, qty, noResep);
            System.out.println("[OK] Item masuk keranjang: " + item);
            System.out.println("[INFO PROLOG] Uji interaksi resep di SWI-Prolog: ?- "
                    + manager.getKeranjangAktif().getQueryResepProlog());
        } catch (JumlahTidakValidException | StokHabisException | ResepDokterDiperlukanException e) {
            System.out.println("[DITOLAK] " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("[ERROR INPUT] " + e.getMessage());
        }
    }

    private static void tampilkanStokKritis(ApotekManager manager) {
        System.out.println("\n--- DAFTAR OBAT STOK KRITIS (STOK <= 5) [J3 STREAM] ---");
        List<Obat> kritis = manager.getObatStokKritis();
        if (kritis.isEmpty()) {
            System.out.println("  Semua stok obat aman (> 5).");
            return;
        }
        for (Obat obat : kritis) {
            System.out.println("  [KRITIS] " + obat);
        }
    }

    private static void menuCheckout(ApotekManager manager) {
        System.out.println("\n--- CHECKOUT TRANSAKSI KASIR [J3 STREAM] ---");
        KeranjangKasir keranjang = manager.getKeranjangAktif();
        if (keranjang.isKosong()) {
            System.out.println("[INFO] Keranjang masih kosong.");
            return;
        }
        System.out.println("Pasien: " + keranjang.getPasienAktif().getIdPasien()
                + " - " + keranjang.getPasienAktif().getNama());
        System.out.println("Rincian Belanja:");
        for (ItemTransaksi item : keranjang.getDaftarItem()) {
            System.out.println("  - " + item);
        }
        String queryProlog = keranjang.getQueryResepProlog();
        long total = keranjang.checkout();
        System.out.printf(Locale.US, "TOTAL BAYAR: Rp%,d%n", total);
        System.out.println("Validasi Interaksi Prolog (Stage 5): ?- " + queryProlog);
        System.out.println("[OK] Transaksi selesai, dicatat ke riwayat pasien, dan keranjang dikosongkan.");
    }

    private static void menuBatalkanTransaksi(ApotekManager manager) {
        System.out.println("\n--- PEMBATALAN TRANSAKSI [J4] ---");
        KeranjangKasir keranjang = manager.getKeranjangAktif();
        if (keranjang.isKosong()) {
            System.out.println("[INFO] Tidak ada item di keranjang untuk dibatalkan.");
            return;
        }
        int jumlah = keranjang.batalkanSemua();
        System.out.println("[OK] " + jumlah + " item transaksi dibatalkan dan seluruh stok telah dikembalikan.");
    }

    private static void menuExportProlog(ApotekManager manager) {
        System.out.println("\n--- EKSPOR FAKTA KE PROLOG [J1 & STAGE 5] ---");
        try {
            manager.exportKeProlog(DEFAULT_PROLOG_SYNC);
            System.out.println("[OK] Fakta obat/3, mengobati/2, dan pasien/2 berhasil diekspor ke: "
                    + DEFAULT_PROLOG_SYNC.toAbsolutePath());
            System.out.println("[INFO] Jalankan di SWI-Prolog: swipl prolog/smart_pharmacy.pl");
        } catch (IOException e) {
            System.out.println("[ERROR IO] Gagal menulis file Prolog: " + e.getMessage());
        }
    }

    private static List<String> parseDaftarKoma(String raw) {
        List<String> hasil = new ArrayList<>();
        if (raw != null && !raw.trim().isEmpty()) {
            for (String s : raw.split(",")) {
                if (!s.trim().isEmpty()) {
                    hasil.add(s.trim());
                }
            }
        }
        return hasil;
    }

    private static int bacaInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String raw = scanner.nextLine().trim();
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Input '" + raw + "' harus berupa bilangan bulat.");
        }
    }

    private static long bacaLong(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String raw = scanner.nextLine().trim();
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Input '" + raw + "' harus berupa bilangan bulat Rupiah.");
        }
    }
}
