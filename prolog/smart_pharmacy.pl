% =====================================================================
% Smart Pharmacy Advisor - Knowledge Base & Rules (SWI-Prolog)
% Kelompok 2 (TI-A) | Pemrograman Lanjut - Pertemuan 13 (v2.0)
%
% Referensi Data Medis:
%   - PIONAS BPOM RI (pionas.pom.go.id)
%   - Formularium Nasional (Fornas) Kemenkes RI
%   - Drugs.com Drug Interactions Checker
%
% Catatan Closed-World Assumption (CWA):
%   Status "aman" pada obat_aman_untuk/3 bermakna tidak ditemukan
%   kontraindikasi tercatat di Knowledge Base saat ini (decision support).
% =====================================================================

% Muat fakta katalog obat/3, mengobati/2, dan pasien/2 hasil ekspor Java (kb_sync.pl)
:- prolog_load_context(directory, Dir),
   atom_concat(Dir, '/kb_sync.pl', SyncPath),
   consult(SyncPath).

% ---------------------------------------------------------------------
% 1. TAKSONOMI / HIERARKI GOLONGAN OBAT: kelas_obat(Entitas, Induk) [11 fakta]
% ---------------------------------------------------------------------
kelas_obat(ob001, analgesik_non_nsaid).
kelas_obat(ob002, nsaid).
kelas_obat(ob003, nsaid).
kelas_obat(ob004, antibiotik_penisilin).
kelas_obat(ob005, antihistamin).
kelas_obat(ob006, antasida_lambung).
kelas_obat(ob007, nsaid).
kelas_obat(ob008, antikoagulan).

kelas_obat(nsaid, antiinflamasi).
kelas_obat(analgesik_non_nsaid, analgesik).
kelas_obat(antiinflamasi, obat_sistemik).

% ---------------------------------------------------------------------
% 2. KONTRAINDIKASI GOLONGAN & SPESIFIK [4 fakta]
% ---------------------------------------------------------------------
kontraindikasi_kelas(nsaid, maag).
kontraindikasi_kelas(nsaid, tukak_lambung).
kontraindikasi_kelas(nsaid, hipertensi).
kontraindikasi(ob008, tukak_lambung).

% ---------------------------------------------------------------------
% 3. INTERAKSI BERBAHAYA GOLONGAN & SPESIFIK [3 fakta]
% Total keseluruhan Knowledge Base (kb_sync.pl + smart_pharmacy.pl) = 38 fakta
% ---------------------------------------------------------------------
interaksi_kelas(antikoagulan, nsaid). % Warfarin + seluruh NSAID (Ibuprofen, Aspirin, Asam Mefenamat)
interaksi_kelas(nsaid, nsaid).        % Duplikasi terapi sesama NSAID (risiko pendarahan GI)
interaksi_bahaya(ob008, ob003).       % Penegasan interaksi mayor Warfarin + Aspirin

% =====================================================================
% RULES PENALARAN (R1 - R4)
% =====================================================================

% R1 (Rekursif Transitif): Menelusuri hierarki golongan farmakologi obat.
termasuk_kelas(X, Y) :-
    kelas_obat(X, Y).
termasuk_kelas(X, Y) :-
    kelas_obat(X, Z),
    termasuk_kelas(Z, Y).

% R2 (Multi-kondisi & Backtracking): Menjelaskan penyakit penyebab penolakan obat.
alasan_ditolak(Pasien, KodeObat, Penyakit) :-
    pasien(Pasien, Riwayat),
    member(Penyakit, Riwayat),
    ( kontraindikasi(KodeObat, Penyakit)
    ; (termasuk_kelas(KodeObat, Kelas), kontraindikasi_kelas(Kelas, Penyakit))
    ).

% R3 (Multi-kondisi + Negasi CWA): Rekomendasi obat aman & obat swamedikasi bebas.
obat_aman_untuk(Pasien, Gejala, KodeObat) :-
    obat(KodeObat, _, _),
    mengobati(KodeObat, Gejala),
    pasien(Pasien, _),
    \+ alasan_ditolak(Pasien, KodeObat, _).

rekomendasi_bebas(Pasien, Gejala, KodeObat) :-
    obat(KodeObat, _, bebas),
    obat_aman_untuk(Pasien, Gejala, KodeObat).

% R4 (Deteksi Interaksi Simetris Golongan & Rekursi List Tanpa Choice Point Ganda)
ada_interaksi(A, B) :-
    A \= B,
    ( interaksi_bahaya(A, B)
    ; interaksi_bahaya(B, A)
    ; (termasuk_kelas(A, KA), termasuk_kelas(B, KB),
       (interaksi_kelas(KA, KB) ; interaksi_kelas(KB, KA)))
    ).

% Base case tunggal [] (tanpa klausa redundan [_] agar tidak ada choice point ganda)
resep_aman([]).
resep_aman([Obat | Sisa]) :-
    obat(Obat, _, _),
    \+ (member(Lain, Sisa), ada_interaksi(Obat, Lain)),
    resep_aman(Sisa).
