% =====================================================================
% File ini di-generate otomatis oleh ApotekManager.exportKeProlog()
% Jangan ubah aturan penalaran di sini; aturan ada di smart_pharmacy.pl
% =====================================================================

% 1. Fakta Katalog Obat: obat(KodeObat, NamaZat, Kategori)
obat(ob001, paracetamol, bebas).
obat(ob002, ibuprofen, bebas).
obat(ob003, aspirin, bebas).
obat(ob004, amoxicillin, keras_resep).
obat(ob005, cetirizine, bebas).
obat(ob006, antasida, bebas).
obat(ob007, asam_mefenamat, keras_resep).
obat(ob008, warfarin, keras_resep).

% 2. Fakta Khasiat Obat: mengobati(KodeObat, Gejala)
mengobati(ob001, demam).
mengobati(ob001, sakit_kepala).
mengobati(ob002, demam).
mengobati(ob002, nyeri_sendi).
mengobati(ob003, demam).
mengobati(ob004, infeksi_bakteri).
mengobati(ob005, gatal_alergi).
mengobati(ob006, nyeri_lambung).
mengobati(ob007, nyeri_sendi).

% 3. Fakta Riwayat Medis Pasien: pasien(IdPasien, ListPenyakit)
pasien(p001, [maag]).
pasien(p002, [hipertensi]).
pasien(p003, []).
