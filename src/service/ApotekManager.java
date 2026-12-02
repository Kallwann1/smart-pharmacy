package service;

import exception.JumlahTidakValidException;
import exception.ResepDokterDiperlukanException;
import exception.StokHabisException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import model.ItemTransaksi;
import model.Obat;
import model.ObatBebas;
import model.ObatKerasResep;
import model.Pasien;

/**
 * Koordinator katalog obat, registrasi pasien, pencarian berbasis Stream API,
 * delegasi transaksi ke {@link KeranjangKasir}, serta ekspor fakta otomatis ke SWI-Prolog.
 */
public class ApotekManager {

    public static final int BATAS_STOK_KRITIS = 5;

    private final Map<String, Obat> katalogObat = new LinkedHashMap<>();
    private final Map<String, Pasien> daftarPasien = new LinkedHashMap<>();
    private final KeranjangKasir keranjangAktif = new KeranjangKasir();

    /**
     * Memuat seed data awal (OB001-OB008, P001-P003) yang sinkron dengan Knowledge Base Prolog.
     */
    public void muatDataAwal() {
        katalogObat.clear();
        daftarPasien.clear();
        keranjangAktif.batalkanSemua();

        tambahObat(new ObatBebas("OB001", "Paracetamol", 10000L, 20, List.of("demam", "sakit_kepala")));
        tambahObat(new ObatBebas("OB002", "Ibuprofen", 15000L, 4, List.of("demam", "nyeri_sendi")));
        tambahObat(new ObatBebas("OB003", "Aspirin", 12000L, 10, List.of("demam")));
        tambahObat(new ObatKerasResep("OB004", "Amoxicillin", 25000L, 15, List.of("infeksi_bakteri"), "DKL12345004", 4000L));
        tambahObat(new ObatBebas("OB005", "Cetirizine", 18000L, 3, List.of("gatal_alergi")));
        tambahObat(new ObatBebas("OB006", "Antasida", 8000L, 25, List.of("nyeri_lambung")));
        tambahObat(new ObatKerasResep("OB007", "Asam Mefenamat", 20000L, 12, List.of("nyeri_sendi"), "DKL12345007", 3500L));
        tambahObat(new ObatKerasResep("OB008", "Warfarin", 45000L, 5, List.of(), "DKL12345008", 5000L));

        daftarPasienBaru(new Pasien("P001", "Budi", List.of("maag")));
        daftarPasienBaru(new Pasien("P002", "Siti", List.of("hipertensi")));
        daftarPasienBaru(new Pasien("P003", "Ani", List.of()));
    }

    public void tambahObat(Obat obat) {
        if (obat == null) {
            throw new IllegalArgumentException("Obat tidak boleh null.");
        }
        String kode = obat.getKodeObat();
        if (katalogObat.containsKey(kode)) {
            throw new IllegalArgumentException("Kode obat sudah terdaftar: " + kode);
        }
        katalogObat.put(kode, obat);
    }

    public void perbaruiStokObat(String kodeObat, int tambahanStok) {
        Obat obat = cariObat(kodeObat);
        obat.tambahStok(tambahanStok);
    }

    public void daftarPasienBaru(Pasien pasien) {
        if (pasien == null) {
            throw new IllegalArgumentException("Pasien tidak boleh null.");
        }
        String id = pasien.getIdPasien();
        if (daftarPasien.containsKey(id)) {
            throw new IllegalArgumentException("ID pasien sudah terdaftar: " + id);
        }
        daftarPasien.put(id, pasien);
    }

    public Obat cariObat(String kodeObat) {
        if (kodeObat == null || kodeObat.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode obat tidak boleh kosong.");
        }
        String key = kodeObat.trim().toUpperCase(Locale.ROOT);
        Obat obat = katalogObat.get(key);
        if (obat == null) {
            throw new IllegalArgumentException("Kode obat tidak ditemukan: " + key);
        }
        return obat;
    }

    public Pasien cariPasien(String idPasien) {
        if (idPasien == null || idPasien.trim().isEmpty()) {
            throw new IllegalArgumentException("ID pasien tidak boleh kosong.");
        }
        String key = idPasien.trim().toUpperCase(Locale.ROOT);
        Pasien pasien = daftarPasien.get(key);
        if (pasien == null) {
            throw new IllegalArgumentException("ID pasien tidak ditemukan: " + key);
        }
        return pasien;
    }

    /**
     * Fitur J2: Menambahkan item pembelian untuk pasien tertentu melalui KeranjangKasir.
     */
    public ItemTransaksi tambahKeKeranjang(String idPasien, String kodeObat, int qty, String nomorResep)
            throws JumlahTidakValidException, StokHabisException, ResepDokterDiperlukanException {
        Pasien pasien = cariPasien(idPasien);
        Obat obat = cariObat(kodeObat);
        keranjangAktif.setPasienAktif(pasien);
        ItemTransaksi item = new ItemTransaksi(pasien, obat, qty, nomorResep);
        keranjangAktif.tambahItem(item);
        return item;
    }

    /**
     * Fitur J3 (Stream API - Filter Gejala): Mencari obat berdasarkan indikasi gejala.
     */
    public List<Obat> cariObatByGejala(String gejala) {
        if (gejala == null || gejala.trim().isEmpty()) {
            return List.of();
        }
        return katalogObat.values().stream()
                .filter(o -> o.memilikiGejala(gejala))
                .toList();
    }

    /**
     * Fitur J3 (Stream API 1): Menyaring obat dengan stok kritis (<= 5) terurut dari stok terkecil.
     */
    public List<Obat> getObatStokKritis() {
        return katalogObat.values().stream()
                .filter(o -> o.getStok() <= BATAS_STOK_KRITIS)
                .sorted(Comparator.comparingInt(Obat::getStok))
                .toList();
    }

    /**
     * Fitur J1 & Stage 5: Mengekspor fakta katalog obat, indikasi gejala, dan data pasien
     * ke file Prolog (kb_sync.pl) agar sinkron otomatis tanpa JNI.
     */
    public void exportKeProlog(Path outputFile) throws IOException {
        if (outputFile.getParent() != null) {
            Files.createDirectories(outputFile.getParent());
        }
        StringBuilder sb = new StringBuilder();
        sb.append("% =====================================================================\n");
        sb.append("% File ini di-generate otomatis oleh ApotekManager.exportKeProlog()\n");
        sb.append("% Jangan ubah aturan penalaran di sini; aturan ada di smart_pharmacy.pl\n");
        sb.append("% =====================================================================\n\n");

        sb.append("% 1. Fakta Katalog Obat: obat(KodeObat, NamaZat, Kategori)\n");
        for (Obat o : katalogObat.values()) {
            String kode = o.getKodeObat().toLowerCase(Locale.ROOT);
            String namaAtom = o.getNama().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
            String kategori = o.isWajibResep() ? "keras_resep" : "bebas";
            sb.append(String.format("obat(%s, %s, %s).%n", kode, namaAtom, kategori));
        }

        sb.append("\n% 2. Fakta Khasiat Obat: mengobati(KodeObat, Gejala)\n");
        for (Obat o : katalogObat.values()) {
            String kode = o.getKodeObat().toLowerCase(Locale.ROOT);
            for (String gejala : o.getDaftarGejala()) {
                sb.append(String.format("mengobati(%s, %s).%n", kode, gejala));
            }
        }

        sb.append("\n% 3. Fakta Riwayat Medis Pasien: pasien(IdPasien, ListPenyakit)\n");
        for (Pasien p : daftarPasien.values()) {
            String id = p.getIdPasien().toLowerCase(Locale.ROOT);
            String riwayat = p.getRiwayatPenyakit().stream().collect(Collectors.joining(", "));
            sb.append(String.format("pasien(%s, [%s]).%n", id, riwayat));
        }

        Files.writeString(outputFile, sb.toString(), StandardCharsets.UTF_8);
    }

    public KeranjangKasir getKeranjangAktif() {
        return keranjangAktif;
    }

    public Map<String, Obat> getKatalogObat() {
        return Collections.unmodifiableMap(katalogObat);
    }

    public Map<String, Pasien> getDaftarPasien() {
        return Collections.unmodifiableMap(daftarPasien);
    }
}
