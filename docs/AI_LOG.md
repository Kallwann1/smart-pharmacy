# Log Penggunaan Generative AI (AI Assessment Scale - AIAS)

**Proyek:** Smart Pharmacy Advisor & Inventory System (v2.0)  
**Kelompok 2 (TI - A):** Fahri Haikal Ridwan, Al Zahra Ramadhani, Gennia Juneva Eka Putri  

| Tahap | Bagian yang Dibantu AI | Peran AI | Verifikasi & Validasi oleh Kelompok |
|---|---|---|---|
| **Minggu 12 (Desain & Revisi)** | Audit arsitektur OOP & Prolog, penambahan hierarki golongan (`kelas_obat/2`), penghapusan *God Class* (`KeranjangKasir`), perbaikan *choice point* ganda `resep_aman/1`, dan pembuatan diagram UML & Peta Penalaran. | Mitra *design review* & penyusun struktur dokumen. | Seluruh anggota meninjau kecocokan dengan rubrik LKM M12, memverifikasi fakta farmasi terhadap PIONAS BPOM RI & Fornas, serta mengetes rule langsung di SWI-Prolog. |
| **Minggu 13 (Implementasi Java v2.0)** | Refactoring & implementasi `Obat` (`long`, `isWajibResep()`, `daftarGejala`), `KeranjangKasir`, `ApotekManager.exportKeProlog()`, `JumlahTidakValidException`, `Main` CLI, dan `SmartPharmacyTest`. | Asisten penulisan & refactoring kode Java. | Kompilasi ketat `javac -Xlint:all -Werror -encoding UTF-8` (0 error, 0 warning), eksekusi 8 test case `SmartPharmacyTest` (8/8 PASS), dan uji smoke CLI interaktif termasuk ekspor `kb_sync.pl`. |
| **Minggu 13 (Implementasi Prolog v2.0)** | Pemisahan `kb_sync.pl` dan `smart_pharmacy.pl` (38 fakta + rules `termasuk_kelas/2`, `alasan_ditolak/3`, `obat_aman_untuk/3`, `resep_aman/1`) serta `test_queries.pl`. | Asisten penulisan & verifikasi Knowledge Base Prolog. | Dieksekusi langsung di SWI-Prolog 10.0.2 pada 8 query (`Q1`–`Q8`) dengan hasil 8/8 PASS, termasuk pembuktian `findall(true, resep_aman([ob001,ob005,ob006]), [true])` tanpa *choice point* ganda. |
| **Minggu 13 (Dokumentasi)** | Pembaruan `README.md` (termasuk perbaikan syntax compile PowerShell `$files`), `docs/TESTING.md`, dan pembaruan diagram UML/Penalaran. | Asisten penyusunan dokumentasi. | Seluruh perintah terminal diuji langsung agar kelompok reviewer Pertemuan 14 dapat menjalankan aplikasi dan pengujian tanpa kendala. |
