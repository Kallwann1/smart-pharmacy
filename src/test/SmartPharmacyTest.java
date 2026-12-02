package test;

import exception.JumlahTidakValidException;
import exception.ResepDokterDiperlukanException;
import exception.StokHabisException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import model.Obat;
import model.ObatBebas;
import model.Pasien;
import service.ApotekManager;
import service.KeranjangKasir;

/**
 * Suite pengujian otomatis Pure Java (tanpa library eksternal) untuk Smart Pharmacy v2.0.
 * Mencakup 8 skenario uji sesuai tabel revisi LKM M12 (J-T1 s/d J-T8).
 */
public class SmartPharmacyTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("====================================================================");
        System.out.println("  AUTOMATED JAVA TEST SUITE - SMART PHARMACY v2.0 (8 TEST CASES)");
        System.out.println("====================================================================");

        jalankanTest("J-T1 [Positif] Polimorfisme, checkout campuran Rp51.200 & riwayat Pasien", SmartPharmacyTest::testCheckoutCampuranDanRiwayat);
        jalankanTest("J-T2 [Boundary] Pembelian tepat menghabiskan stok (qty == stok) -> 0", SmartPharmacyTest::testBoundaryStokTepatHabis);
        jalankanTest("J-T3 [Negatif] Pembelian melebihi stok melempar StokHabisException", SmartPharmacyTest::testStokHabisException);
        jalankanTest("J-T4 [Negatif] Obat keras tanpa resep melempar ResepDokterDiperlukanException", SmartPharmacyTest::testObatKerasTanpaResep);
        jalankanTest("J-T5 [Negatif] Kuantitas 0 / negatif melempar JumlahTidakValidException", SmartPharmacyTest::testJumlahTidakValidException);
        jalankanTest("J-T6 [Positif] Pembatalan transaksi rollback stok utuh & kosongkan keranjang", SmartPharmacyTest::testPembatalanRollback);
        jalankanTest("J-T7 [Stream & Sync] Filter gejala, stok kritis & exportKeProlog()", SmartPharmacyTest::testStreamDanExportProlog);
        jalankanTest("J-T8 [Validasi & Query] Input negatif ditolak & generator query Prolog", SmartPharmacyTest::testValidasiDanQueryProlog);

        System.out.println("--------------------------------------------------------------------");
        System.out.println("Ringkasan: " + passed + " PASSED, " + failed + " FAILED (Total: " + (passed + failed) + ")");
        System.out.println("====================================================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testCheckoutCampuranDanRiwayat() throws Exception {
        ApotekManager manager = new ApotekManager();
        manager.muatDataAwal();

        Obat ob1 = manager.cariObat("ob001");
        Obat ob4 = manager.cariObat("OB004");
        assertEquals(11100L, ob1.hitungHargaAkhir(), "Harga akhir OB001 (PPN 11%)");
        assertEquals(false, ob1.isWajibResep(), "OB001 tidak wajib resep");
        assertEquals(29000L, ob4.hitungHargaAkhir(), "Harga akhir OB004 (dasar + racik)");
        assertEquals(true, ob4.isWajibResep(), "OB004 wajib resep secara polimorfik");

        manager.tambahKeKeranjang("P001", "OB001", 2, "");
        manager.tambahKeKeranjang("P001", "OB004", 1, "RSP-2026-01");

        KeranjangKasir keranjang = manager.getKeranjangAktif();
        assertEquals(18, ob1.getStok(), "Stok OB001 harus berkurang ke 18");
        assertEquals(14, ob4.getStok(), "Stok OB004 harus berkurang ke 14");
        assertEquals(51200L, keranjang.hitungTotalBayar(), "Total bayar sebelum checkout");

        long total = keranjang.checkout();
        assertEquals(51200L, total, "Total checkout harus tepat Rp51.200");
        assertTrue(keranjang.isKosong(), "Keranjang harus kosong setelah checkout");

        Pasien budi = manager.cariPasien("P001");
        assertEquals(1, budi.getRiwayatTransaksi().size(), "Riwayat transaksi P001 harus bertambah 1");
    }

    private static void testBoundaryStokTepatHabis() throws Exception {
        ApotekManager manager = new ApotekManager();
        manager.muatDataAwal();

        manager.tambahKeKeranjang("P003", "OB002", 4, "");
        assertEquals(0, manager.cariObat("OB002").getStok(), "Stok OB002 harus menjadi 0");

        List<Obat> kritis = manager.getObatStokKritis();
        assertEquals(3, kritis.size(), "Jumlah obat stok kritis (<= 5) harus 3");
        assertEquals("OB002", kritis.get(0).getKodeObat(), "Urutan 1 stok kritis adalah OB002 (stok 0)");
        assertEquals("OB005", kritis.get(1).getKodeObat(), "Urutan 2 stok kritis adalah OB005 (stok 3)");
        assertEquals("OB008", kritis.get(2).getKodeObat(), "Urutan 3 stok kritis adalah OB008 (stok 5)");
    }

    private static void testStokHabisException() {
        ApotekManager manager = new ApotekManager();
        manager.muatDataAwal();

        boolean thrown = false;
        try {
            manager.tambahKeKeranjang("P003", "OB005", 4, ""); // stok OB005 = 3
        } catch (StokHabisException e) {
            thrown = true;
        } catch (Exception e) {
            throw new AssertionError("Exception salah: " + e.getClass().getSimpleName());
        }
        assertTrue(thrown, "Harus melempar StokHabisException saat qty > stok");
        assertEquals(3, manager.cariObat("OB005").getStok(), "Stok OB005 tidak boleh berubah");
    }

    private static void testObatKerasTanpaResep() {
        ApotekManager manager = new ApotekManager();
        manager.muatDataAwal();

        boolean thrown = false;
        try {
            manager.tambahKeKeranjang("P001", "OB004", 1, "   ");
        } catch (ResepDokterDiperlukanException e) {
            thrown = true;
        } catch (Exception e) {
            throw new AssertionError("Exception salah: " + e.getClass().getSimpleName());
        }
        assertTrue(thrown, "Harus melempar ResepDokterDiperlukanException");
        assertEquals(15, manager.cariObat("OB004").getStok(), "Stok OB004 tidak boleh berubah");
        assertTrue(manager.getKeranjangAktif().isKosong(), "Keranjang harus tetap kosong");
    }

    private static void testJumlahTidakValidException() {
        ApotekManager manager = new ApotekManager();
        manager.muatDataAwal();

        boolean thrownNol = false;
        try {
            manager.tambahKeKeranjang("P001", "OB001", 0, "");
        } catch (JumlahTidakValidException e) {
            thrownNol = true;
        } catch (Exception e) {
            throw new AssertionError("qty=0 seharusnya JumlahTidakValidException, bukan " + e.getClass().getSimpleName());
        }
        assertTrue(thrownNol, "qty=0 harus melempar JumlahTidakValidException");

        boolean thrownNegatif = false;
        try {
            manager.tambahKeKeranjang("P001", "OB001", -3, "");
        } catch (JumlahTidakValidException e) {
            thrownNegatif = true;
        } catch (Exception e) {
            throw new AssertionError("qty=-3 seharusnya JumlahTidakValidException, bukan " + e.getClass().getSimpleName());
        }
        assertTrue(thrownNegatif, "qty=-3 harus melempar JumlahTidakValidException");
        assertEquals(20, manager.cariObat("OB001").getStok(), "Stok OB001 tetap 20");
    }

    private static void testPembatalanRollback() throws Exception {
        ApotekManager manager = new ApotekManager();
        manager.muatDataAwal();

        manager.tambahKeKeranjang("P001", "OB001", 5, "");
        assertEquals(15, manager.cariObat("OB001").getStok(), "Stok OB001 turun ke 15");

        int dibatalkan = manager.getKeranjangAktif().batalkanSemua();
        assertEquals(1, dibatalkan, "1 item dibatalkan");
        assertEquals(20, manager.cariObat("OB001").getStok(), "Stok OB001 kembali utuh ke 20");
        assertTrue(manager.getKeranjangAktif().isKosong(), "Keranjang kosong setelah rollback");
    }

    private static void testStreamDanExportProlog() throws Exception {
        ApotekManager manager = new ApotekManager();
        manager.muatDataAwal();

        List<Obat> obatDemam = manager.cariObatByGejala("demam");
        assertEquals(3, obatDemam.size(), "Jumlah obat berkhasiat demam harus 3 (OB001, OB002, OB003)");

        List<Obat> kritis = manager.getObatStokKritis();
        assertEquals("OB005", kritis.get(0).getKodeObat(), "Stok kritis awal #1 harus OB005 (3)");
        assertEquals("OB002", kritis.get(1).getKodeObat(), "Stok kritis awal #2 harus OB002 (4)");
        assertEquals("OB008", kritis.get(2).getKodeObat(), "Stok kritis awal #3 harus OB008 (5)");

        Path tempSync = Files.createTempFile("kb_sync_test_", ".pl");
        try {
            manager.exportKeProlog(tempSync);
            String isi = Files.readString(tempSync, StandardCharsets.UTF_8);
            assertTrue(isi.contains("obat(ob001, paracetamol, bebas)."), "File ekspor harus memuat obat(ob001,...)");
            assertTrue(isi.contains("mengobati(ob001, demam)."), "File ekspor harus memuat mengobati(ob001, demam).");
            assertTrue(isi.contains("pasien(p001, [maag])."), "File ekspor harus memuat pasien(p001, [maag]).");
        } finally {
            Files.deleteIfExists(tempSync);
        }
    }

    private static void testValidasiDanQueryProlog() throws Exception {
        ApotekManager manager = new ApotekManager();
        manager.muatDataAwal();

        boolean hargaInvalid = false;
        try {
            new ObatBebas("OB099", "Invalid", 0L, 5, List.of());
        } catch (IllegalArgumentException e) {
            hargaInvalid = true;
        }
        assertTrue(hargaInvalid, "Harga dasar <= 0 harus ditolak");

        manager.tambahKeKeranjang("P001", "OB001", 1, "");
        manager.tambahKeKeranjang("P001", "OB006", 1, "");
        assertEquals("resep_aman([ob001, ob006]).",
                manager.getKeranjangAktif().getQueryResepProlog(),
                "Generator query resep Prolog harus cocok");
    }

    @FunctionalInterface
    private interface TestAction {
        void run() throws Exception;
    }

    private static void jalankanTest(String nama, TestAction action) {
        try {
            action.run();
            passed++;
            System.out.println("[PASS] " + nama);
        } catch (Throwable t) {
            failed++;
            System.out.println("[FAIL] " + nama + " -> " + t.getMessage());
        }
    }

    private static void assertTrue(boolean condition, String msg) {
        if (!condition) {
            throw new AssertionError(msg);
        }
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(msg + " (expected: " + expected + ", actual: " + actual + ")");
        }
    }
}
