# Smart Pharmacy Advisor & Inventory System (v2.0)

**Mata Kuliah:** Pemrograman Lanjut (S1 Teknik Informatika)  
**Offering / Kelas:** TI - A  
**Kelompok 2:**
1. Fahri Haikal Ridwan (`250535624586`)
2. Al Zahra Ramadhani (`250535623785`)
3. Gennia Juneva Eka Putri (`250535623767`)

---

## Deskripsi Singkat Proyek
**Smart Pharmacy Advisor & Inventory System** adalah aplikasi kolaboratif berbasis **Java (OOP)** dan **SWI-Prolog (Logic Programming)** untuk mendukung operasional apotek yang aman:
- **Modul Java (CLI)**: Mengelola katalog obat (`ObatBebas` dan `ObatKerasResep`) dengan polimorfisme murni (`hitungHargaAkhir()` bertipe `long` dan `isWajibResep()` tanpa `instanceof`), pemisahan layanan katalog (`ApotekManager`) dan sesi kasir (`KeranjangKasir`), pencatatan riwayat transaksi per `Pasien`, pencarian obat berdasarkan indikasi gejala & stok kritis via Stream API, validasi dengan 3 custom exception, serta ekspor fakta otomatis ke Prolog (`exportKeProlog()`).
- **Modul Prolog (Expert System)**: Melakukan penalaran berbasis taksonomi golongan obat (`kelas_obat/2`) dengan rekursi transitif (`termasuk_kelas/2`), menjelaskan alasan penolakan kontraindikasi (`alasan_ditolak/3`), menyaring rekomendasi obat aman (`obat_aman_untuk/3`, `rekomendasi_bebas/3`), serta memeriksa keamanan interaksi seluruh pasangan obat (termasuk interaksi antar-golongan seperti Antikoagulan + NSAID dan duplikasi sesama NSAID) secara rekursif (`resep_aman/1`).

> **Disclaimer (Closed-World Assumption):** Sistem ini bersifat pendukung keputusan awal (*decision support*) bagi apoteker dan bukan pengganti diagnosis klinis dokter. Status "aman" pada Prolog bermakna tidak ditemukan catatan kontraindikasi/interaksi pada Knowledge Base saat ini.

---

## Struktur Proyek
```text
M13_Kelompok02_SmartPharmacy/
├── README.md
├── src/
│   ├── Main.java                                  # Entry point CLI interaktif (Menu 0-7)
│   ├── exception/
│   │   ├── JumlahTidakValidException.java         # Custom checked exception qty <= 0
│   │   ├── StokHabisException.java                # Custom checked exception qty > stok
│   │   └── ResepDokterDiperlukanException.java    # Custom checked exception wajib resep dokter
│   ├── model/
│   │   ├── Obat.java                              # Abstract class induk obat (+ daftarGejala, long)
│   │   ├── ObatBebas.java                         # Subclass OTC (PPN 11%, isWajibResep=false)
│   │   ├── ObatKerasResep.java                    # Subclass obat keras (+ biaya racik/unit, wajib resep)
│   │   ├── ValidatableTransaksi.java              # Interface kontrak validasi kelayakan item
│   │   ├── Pasien.java                            # Model pasien (+ riwayatPenyakit & riwayatTransaksi)
│   │   └── ItemTransaksi.java                     # Implementasi ValidatableTransaksi (polimorfik)
│   ├── service/
│   │   ├── KeranjangKasir.java                    # Pengelola sesi keranjang, Stream total, & rollback
│   │   └── ApotekManager.java                     # Pengelola katalog, Stream gejala/stok, & exportKeProlog
│   └── test/
│       └── SmartPharmacyTest.java                 # Test runner Pure Java (8 skenario uji: J-T1 s/d J-T8)
├── prolog/
│   ├── kb_sync.pl                                 # Fakta obat/3, mengobati/2, pasien/2 (hasil export Java)
│   ├── smart_pharmacy.pl                          # Taksonomi kelas_obat/2, aturan medis, & rules R1-R4
│   └── test_queries.pl                            # Test runner otomatis SWI-Prolog (8 query: Q1-Q8)
└── docs/
    ├── TESTING.md                                 # Laporan hasil pengujian Java & Prolog
    ├── AI_LOG.md                                  # Log penggunaan & verifikasi AI (AIAS)
    ├── UML_Smart_Pharmacy.png                     # Diagram UML Class Java (v2.0)
    └── Peta_Penalaran_Prolog_Smart_Pharmacy.png   # Peta penalaran golongan & rekursi Prolog (v2.0)
```

---

## Fitur Aplikasi

### Modul Java (J1 – J4)
- **J1 — Manajemen Katalog, Registrasi Pasien, & Ekspor Prolog**: Tambah `ObatBebas` / `ObatKerasResep`, restock, daftarkan `Pasien`, dan ekspor fakta otomatis ke `prolog/kb_sync.pl` lewat `exportKeProlog()`.
- **J2 — Transaksi Kasir Terhubung Pasien & Validasi Polimorfik**: Menampilkan peringatan riwayat penyakit pasien + saran query Prolog; memvalidasi `qty <= 0` (`JumlahTidakValidException`), `qty > stok` (`StokHabisException`), dan `obat.isWajibResep()` (`ResepDokterDiperlukanException`) tanpa `instanceof`.
- **J3 — Stream API & Lambda**:
  1. `cariObatByGejala(String)`: menyaring katalog berdasarkan indikasi gejala.
  2. `getObatStokKritis()`: menyaring obat dengan `stok <= 5` dan mengurutkannya dari stok terkecil.
  3. `KeranjangKasir.hitungTotalBayar()`: menghitung total tagihan rupiah bulat (`long`) secara polimorfik dengan `mapToLong(ItemTransaksi::hitungSubtotal).sum()`.
- **J4 — Pembatalan Transaksi (Rollback Stok)**: `KeranjangKasir.batalkanSemua()` mengembalikan seluruh kuantitas stok ke katalog dan mengosongkan keranjang.

### Modul Prolog (P1 – P4)
- **P1 — Rekursi Transitif Hierarki Golongan (`termasuk_kelas/2`)**: Menelusuri golongan farmakologi obat secara bertingkat (`ob002 -> nsaid -> antiinflamasi -> obat_sistemik`).
- **P2 — Penjelasan Penolakan (`alasan_ditolak/3`)**: Menjelaskan penyakit bawaan penyebab kontraindikasi (baik langsung maupun lewat golongan seperti `nsaid` pada `maag` / `hipertensi`) dengan *backtracking*.
- **P3 — Rekomendasi Obat Aman (`obat_aman_untuk/3` & `rekomendasi_bebas/3`)**: Menggunakan negasi `\+ alasan_ditolak/3` untuk menyaring kandidat aman dan swamedikasi bebas.
- **P4 — Interaksi Golongan & Rekursi List (`ada_interaksi/2` & `resep_aman/1`)**: Mendeteksi interaksi antikoagulan + NSAID serta duplikasi sesama NSAID, dan memvalidasi list resep dengan base case tunggal `resep_aman([]).` (tanpa *choice point* ganda) serta validasi keberadaan obat di katalog.

---

## Prasyarat Perangkat Lunak
- **JDK 17+** (diuji dengan OpenJDK `21.0.13`, tanpa dependency eksternal)
- **SWI-Prolog** (diuji dengan SWI-Prolog `10.0.2`)

---

## Langkah Menjalankan Program

Pastikan terminal berada di dalam folder root proyek `M13_Kelompok02_SmartPharmacy/`.

### 1. Kompilasi Source Code Java
**Windows (PowerShell):**
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = (Get-ChildItem -Path src -Filter "*.java" -Recurse).FullName
javac -Xlint:all -Werror -encoding UTF-8 -d out $files
```

**Linux / macOS / Git Bash:**
```bash
mkdir -p out
javac -Xlint:all -Werror -encoding UTF-8 -d out $(find src -name "*.java")
```

### 2. Menjalankan Aplikasi CLI Java
```bash
java -cp out Main
```

### 3. Menjalankan Pengujian Otomatis Java (8 Test Cases: J-T1 s/d J-T8)
```bash
java -cp out test.SmartPharmacyTest
```

### 4. Menjalankan Pengujian Otomatis Prolog (8 Queries: Q1–Q8)
```bash
swipl -q -s prolog/test_queries.pl -g "run_tests, halt."
```

### 5. Menjalankan SWI-Prolog Secara Interaktif
```bash
swipl prolog/smart_pharmacy.pl
```
Contoh query di prompt `?-`:
```prolog
?- termasuk_kelas(ob002, Kelas).
?- alasan_ditolak(p002, ob007, Penyakit).
?- rekomendasi_bebas(p001, demam, Obat).
?- obat_aman_untuk(p003, demam, Obat).
?- resep_aman([ob001, ob005, ob006]).
?- resep_aman([ob008, ob007, ob006]).
```
Ketik `;` untuk melihat solusi *backtracking* berikutnya, dan `halt.` untuk keluar.

---

## Dokumentasi Tambahan & Panduan Review (Pertemuan 14)
- **Laporan Hasil Uji Lengkap**: [docs/TESTING.md](docs/TESTING.md)
- **Diagram UML Class Java**: [docs/UML_Smart_Pharmacy.png](docs/UML_Smart_Pharmacy.png)
- **Peta Penalaran Prolog**: [docs/Peta_Penalaran_Prolog_Smart_Pharmacy.png](docs/Peta_Penalaran_Prolog_Smart_Pharmacy.png)
- **Log Penggunaan AI (AIAS)**: [docs/AI_LOG.md](docs/AI_LOG.md)
- **Rujukan Domain Medis**: PIONAS BPOM RI (`pionas.pom.go.id`), Formularium Nasional Kemenkes RI, dan Drugs.com Drug Interactions Checker.
