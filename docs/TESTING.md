# Laporan & Hasil Pengujian — Smart Pharmacy Advisor & Inventory System (v2.0)

**Kelompok 2 (Offering TI - A)**  
**Lingkungan Uji:**
- **Java**: OpenJDK `21.0.13` (`javac -Xlint:all -Werror -encoding UTF-8`) — **0 warning, 0 error**
- **Prolog**: SWI-Prolog `10.0.2` (x64-win64)

---

## 1. Ringkasan Pengujian Java (8 Skenario — `test.SmartPharmacyTest`)

Syarat minimum Pertemuan 13 adalah 5 pengujian Java; proyek ini menjalankan **8 skenario pengujian otomatis (`J-T1` s/d `J-T8`)** sesuai tabel rencana uji revisi LKM M12:

| ID | Kategori & Fitur | Skenario & Input Uji | Hasil Aktual | Status |
|---|---|---|---|---|
| **J-T1** | Positif — Polimorfisme, Checkout & Pasien | Cek `hitungHargaAkhir()` & `isWajibResep()`, beli `OB001` (qty 2) + `OB004` (qty 1, resep `"RSP-2026-01"`) atas nama `P001` | Total tepat `51200L`; stok `OB001=18`, `OB004=14`; `riwayatTransaksi` `P001` bertambah `1` | **PASS** |
| **J-T2** | Boundary — Stok Tepat Habis | Beli `OB002` `qty=4` saat stok awal tepat `4`, lalu cek `getObatStokKritis()` | Stok `OB002` menjadi `0`; Stream `<= 5` terurut `[OB002(0), OB005(3), OB008(5)]` | **PASS** |
| **J-T3** | Negatif — `StokHabisException` | Beli `OB005` `qty=4` saat stok awal `3` | Melempar `StokHabisException`; stok `OB005` tetap `3` | **PASS** |
| **J-T4** | Negatif — `ResepDokterDiperlukanException` | Beli `OB004` (`isWajibResep() == true`) dengan resep kosong `"   "` | Melempar `ResepDokterDiperlukanException`; stok `OB004` tetap `15`; keranjang kosong | **PASS** |
| **J-T5** | Negatif — `JumlahTidakValidException` | Beli `OB001` dengan `qty=0` dan `qty=-3` | Melempar `JumlahTidakValidException` (terpisah dari `StokHabisException`); stok tetap `20` | **PASS** |
| **J-T6** | Positif — J4 Rollback Stok | Tambah `OB001` (`qty=5`, stok turun ke `15`), lalu panggil `batalkanSemua()` | Mengembalikan `1` item; stok `OB001` kembali utuh `20`; keranjang kosong | **PASS** |
| **J-T7** | Stream & Sync — Gejala, Kritis, & Ekspor | `cariObatByGejala("demam")`, `getObatStokKritis()`, dan `exportKeProlog()` | 3 obat demam; kritis awal `[OB005(3), OB002(4), OB008(5)]`; file `kb_sync.pl` valid | **PASS** |
| **J-T8** | Validasi & Stage 5 Query | `ObatBebas` harga `0L` ditolak; `getQueryResepProlog()` untuk `OB001` & `OB006` | Melempar `IllegalArgumentException`; query `"resep_aman([ob001, ob006])."` | **PASS** |

### Bukti Keluaran Aktual `SmartPharmacyTest`
```text
====================================================================
  AUTOMATED JAVA TEST SUITE - SMART PHARMACY v2.0 (8 TEST CASES)
====================================================================
[PASS] J-T1 [Positif] Polimorfisme, checkout campuran Rp51.200 & riwayat Pasien
[PASS] J-T2 [Boundary] Pembelian tepat menghabiskan stok (qty == stok) -> 0
[PASS] J-T3 [Negatif] Pembelian melebihi stok melempar StokHabisException
[PASS] J-T4 [Negatif] Obat keras tanpa resep melempar ResepDokterDiperlukanException
[PASS] J-T5 [Negatif] Kuantitas 0 / negatif melempar JumlahTidakValidException
[PASS] J-T6 [Positif] Pembatalan transaksi rollback stok utuh & kosongkan keranjang
[PASS] J-T7 [Stream & Sync] Filter gejala, stok kritis & exportKeProlog()
[PASS] J-T8 [Validasi & Query] Input negatif ditolak & generator query Prolog
--------------------------------------------------------------------
Ringkasan: 8 PASSED, 0 FAILED (Total: 8)
====================================================================
```

### Bukti Uji Smoke CLI Interaktif (`Main`)
Skenario uji CLI: menu `1` (katalog + filter gejala `demam`), `abc` (uji ketahanan input non-angka), `4` (stok kritis), `3` (`P001` + `OB001` qty 2 + peringatan riwayat `[maag]`), `3` (`P001` + `OB004` tanpa resep -> ditolak), `3` (`P001` + `OB004` resep `"RSP-2026-01"` -> diterima), `5` (checkout `Rp51,200`), `7` (ekspor `prolog/kb_sync.pl`), dan `0` (keluar). Cuplikan aktual:
```text
Pilih menu [0-7]: [PERINGATAN] Pilihan 'abc' tidak valid. Masukkan angka 0-7.
...
Masukkan ID Pasien (mis. P001): [PERINGATAN MEDIS] Pasien Budi memiliki riwayat: [maag]
[TIPS PROLOG] Uji kontraindikasi di SWI-Prolog: ?- alasan_ditolak(p001, Obat, Penyakit).
...
--- CHECKOUT TRANSAKSI KASIR [J3 STREAM] ---
Pasien: P001 - Budi
Rincian Belanja:
  - OB001 - Paracetamol x2 | Harga Unit: Rp11,100 | Subtotal: Rp22,200 | Resep: -
  - OB004 - Amoxicillin x1 | Harga Unit: Rp29,000 | Subtotal: Rp29,000 | Resep: RSP-2026-01
TOTAL BAYAR: Rp51,200
Validasi Interaksi Prolog (Stage 5): ?- resep_aman([ob001, ob004]).
[OK] Transaksi selesai, dicatat ke riwayat pasien, dan keranjang dikosongkan.
...
--- EKSPOR FAKTA KE PROLOG [J1 & STAGE 5] ---
[OK] Fakta obat/3, mengobati/2, dan pasien/2 berhasil diekspor ke: ...\prolog\kb_sync.pl
```

---

## 2. Ringkasan Pengujian Prolog (8 Query — `prolog/test_queries.pl`)

Seluruh pengujian Prolog dijalankan setelah memuat `prolog/kb_sync.pl` hasil ekspor langsung dari modul Java:

| No. | Query | Jenis Uji | Hasil Aktual SWI-Prolog | Status |
|---|---|---|---|---|
| **Q1** | `rekomendasi_bebas(p001, demam, Obat)` | Filter golongan NSAID (`maag`) | `[ob001]` | **PASS** |
| **Q2** | `obat_aman_untuk(p001, nyeri_sendi, _)` & `rekomendasi_bebas(p003, infeksi_bakteri, _)` | Query gagal (`false`) | `false` & `false` | **PASS** |
| **Q3** | `alasan_ditolak(p002, ob007, P)` & `resep_aman([ob008, ob007, ob006])` | Penjelasan penolakan `p002` (hipertensi) & interaksi Antikoagulan+NSAID | `[hipertensi]` & `false` | **PASS** |
| **Q4** | `obat_aman_untuk(p003, demam, Obat)` | Backtracking multi-solusi | `[ob001, ob002, ob003]` | **PASS** |
| **Q5** | `termasuk_kelas(ob002, K)` & `findall(true, resep_aman([ob001, ob005, ob006]), R)` | Rekursi transitif golongan & rekursi list 1 solusi bersih | `[nsaid, antiinflamasi, obat_sistemik]` & `[true]` | **PASS** |
| **Q6** | `resep_aman([ob002, ob007])` | Interaksi duplikasi sesama golongan NSAID | `false` | **PASS** |
| **Q7** | `resep_aman([ob999, ob001])` | Penolakan kode obat fiktif tidak terdaftar | `false` | **PASS** |
| **Q8** | `alasan_ditolak(p001, Obat, maag)` | Backtracking daftar seluruh obat yang ditolak | `[ob002, ob003, ob007]` | **PASS** |

### Bukti Keluaran Aktual SWI-Prolog
Perintah: `swipl -q -s prolog/test_queries.pl -g "run_tests, halt."`
```text
====================================================================
  AUTOMATED PROLOG TEST SUITE - SMART PHARMACY v2.0 (8 QUERIES)
====================================================================
Q1 rekomendasi_bebas(p001, demam, Obat) => [ob001]
[PASS] Q1 Filter kontraindikasi golongan NSAID pada p001
Q2 obat_aman_untuk(p001, nyeri_sendi, _) & rekomendasi_bebas(p003, infeksi_bakteri, _) => false
[PASS] Q2 Query gagal (kontraindikasi NSAID & obat keras ditolak swamedikasi)
Q3 alasan_ditolak(p002, ob007, P) => [hipertensi] | resep_aman([ob008,ob007,ob006]) => false
[PASS] Q3 Penjelasan alasan_ditolak p002 (hipertensi) & interaksi Warfarin+Asam Mefenamat
Q4 obat_aman_untuk(p003, demam, Obat) => [ob001,ob002,ob003]
[PASS] Q4 Backtracking multi-solusi p003 (3 obat demam)
Q5 termasuk_kelas(ob002, K) => [nsaid,antiinflamasi,obat_sistemik] | resep_aman([ob001,ob005,ob006]) => [true]
[PASS] Q5 Rekursi transitif golongan & resep_aman 1 solusi bersih (no duplicate choice point)
Q6 resep_aman([ob002, ob007]) => false
[PASS] Q6 Deteksi interaksi duplikasi sesama golongan NSAID
Q7 resep_aman([ob999, ob001]) => false
[PASS] Q7 Kode obat fiktif ob999 ditolak oleh resep_aman/1
Q8 alasan_ditolak(p001, Obat, maag) => [ob002,ob003,ob007]
[PASS] Q8 Backtracking daftar seluruh NSAID yang ditolak untuk p001
--------------------------------------------------------------------
Ringkasan: 8 PASSED, 0 FAILED (Total: 8)
====================================================================
```
