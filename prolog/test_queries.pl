% =====================================================================
% Automated Query Test Runner - Smart Pharmacy Advisor (SWI-Prolog v2.0)
% Menjalankan 5 query utama (Q1-Q5 sesuai revisi M12) + 3 uji ekstra.
% Jalankan dari root proyek:
%   swipl -q -s prolog/test_queries.pl -g "run_tests, halt."
% =====================================================================

:- prolog_load_context(directory, Dir),
   atom_concat(Dir, '/smart_pharmacy.pl', KBPath),
   consult(KBPath).

run_tests :-
    writeln('===================================================================='),
    writeln('  AUTOMATED PROLOG TEST SUITE - SMART PHARMACY v2.0 (8 QUERIES)'),
    writeln('===================================================================='),

    % Q1: Rekomendasi bebas p001 (maag) -> hanya ob001 lolos, NSAID ditolak
    findall(O1, rekomendasi_bebas(p001, demam, O1), R1),
    format('Q1 rekomendasi_bebas(p001, demam, Obat) => ~w~n', [R1]),
    (R1 == [ob001] -> writeln('[PASS] Q1 Filter kontraindikasi golongan NSAID pada p001')
    ; writeln('[FAIL] Q1'), halt(1)),

    % Q2: Negative queries (false)
    (obat_aman_untuk(p001, nyeri_sendi, _) ->
        writeln('[FAIL] Q2a seharusnya false'), halt(1)
    ; rekomendasi_bebas(p003, infeksi_bakteri, _) ->
        writeln('[FAIL] Q2b seharusnya false (ob004 adalah obat keras)'), halt(1)
    ;
        writeln('Q2 obat_aman_untuk(p001, nyeri_sendi, _) & rekomendasi_bebas(p003, infeksi_bakteri, _) => false'),
        writeln('[PASS] Q2 Query gagal (kontraindikasi NSAID & obat keras ditolak swamedikasi)')
    ),

    % Q3: Penjelasan penolakan hipertensi (p002) & interaksi antikoagulan + NSAID (ob008 + ob007)
    findall(P3, alasan_ditolak(p002, ob007, P3), R3a),
    (R3a == [hipertensi], \+ resep_aman([ob008, ob007, ob006]) ->
        format('Q3 alasan_ditolak(p002, ob007, P) => ~w | resep_aman([ob008,ob007,ob006]) => false~n', [R3a]),
        writeln('[PASS] Q3 Penjelasan alasan_ditolak p002 (hipertensi) & interaksi Warfarin+Asam Mefenamat')
    ;
        writeln('[FAIL] Q3'), halt(1)
    ),

    % Q4: Multi-solusi backtracking untuk pasien tanpa riwayat (p003)
    findall(O4, obat_aman_untuk(p003, demam, O4), R4),
    format('Q4 obat_aman_untuk(p003, demam, Obat) => ~w~n', [R4]),
    (R4 == [ob001, ob002, ob003] -> writeln('[PASS] Q4 Backtracking multi-solusi p003 (3 obat demam)')
    ; writeln('[FAIL] Q4'), halt(1)),

    % Q5: Rekursi transitif termasuk_kelas/2 & rekursi list resep_aman/1 (1 solusi bersih tanpa choice point ganda)
    findall(K5, termasuk_kelas(ob002, K5), R5a),
    findall(true, resep_aman([ob001, ob005, ob006]), R5b),
    format('Q5 termasuk_kelas(ob002, K) => ~w | resep_aman([ob001,ob005,ob006]) => ~w~n', [R5a, R5b]),
    (R5a == [nsaid, antiinflamasi, obat_sistemik], R5b == [true] ->
        writeln('[PASS] Q5 Rekursi transitif golongan & resep_aman 1 solusi bersih (no duplicate choice point)')
    ;
        writeln('[FAIL] Q5'), halt(1)
    ),

    % Q6 (Ekstra): Deteksi duplikasi terapi sesama NSAID (ob002 Ibuprofen + ob007 Asam Mefenamat)
    (resep_aman([ob002, ob007]) ->
        writeln('[FAIL] Q6 seharusnya false (duplikasi NSAID)'), halt(1)
    ;
        writeln('Q6 resep_aman([ob002, ob007]) => false'),
        writeln('[PASS] Q6 Deteksi interaksi duplikasi sesama golongan NSAID')
    ),

    % Q7 (Ekstra): Penolakan kode obat fiktif pada resep_aman/1
    (resep_aman([ob999, ob001]) ->
        writeln('[FAIL] Q7 seharusnya false (ob999 tidak terdaftar)'), halt(1)
    ;
        writeln('Q7 resep_aman([ob999, ob001]) => false'),
        writeln('[PASS] Q7 Kode obat fiktif ob999 ditolak oleh resep_aman/1')
    ),

    % Q8 (Ekstra): Backtracking semua obat yang ditolak untuk p001 (maag)
    findall(Ob, alasan_ditolak(p001, Ob, maag), R8),
    format('Q8 alasan_ditolak(p001, Obat, maag) => ~w~n', [R8]),
    (R8 == [ob002, ob003, ob007] -> writeln('[PASS] Q8 Backtracking daftar seluruh NSAID yang ditolak untuk p001')
    ; writeln('[FAIL] Q8'), halt(1)),

    writeln('--------------------------------------------------------------------'),
    writeln('Ringkasan: 8 PASSED, 0 FAILED (Total: 8)'),
    writeln('====================================================================').
