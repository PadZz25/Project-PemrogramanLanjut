% Jalankan: swipl -s prolog/uji_servis_laptop.pl -g run_tests -t halt
:- use_module(library(plunit)).
:- consult(servis_laptop).

:- begin_tests(servis_laptop).

test(pu01_layak_garansi_t003, [nondet]) :-
    layak_garansi(t003).

test(pu02_tolak_kelalaian_t004, [fail]) :-
    layak_garansi(t004).

test(pu03_tolak_lewat_30_hari_t005, [fail]) :-
    layak_garansi(t005).

test(pu04_diagnosis_mati_total_backtracking) :-
    findall(A, diagnosis_akar(mati_total, A), Hasil),
    Hasil == [adaptor_putus, lonjakan_listrik, debu_menumpuk, tumpahan_cairan].

test(pu05_penyebab_berantai_4_langkah, [nondet]) :-
    penyebab_berantai(debu_menumpuk, mati_total).

test(pu06_diagnosis_overheat_anti_siklus) :-
    findall(A, diagnosis_akar(overheat, A), Hasil),
    Hasil == [debu_menumpuk].

test(pu07_batas_30_hari_layak, [
    nondet,
    setup(assertz(user:klaim_garansi(t090, debu_menumpuk, 30, utuh))),
    cleanup(retractall(user:klaim_garansi(t090, _, _, _)))
]) :-
    layak_garansi(t090).

test(pu08_batas_31_hari_ditolak, [
    fail,
    setup(assertz(user:klaim_garansi(t091, debu_menumpuk, 31, utuh))),
    cleanup(retractall(user:klaim_garansi(t091, _, _, _)))
]) :-
    layak_garansi(t091).

test(pu09_gejala_tidak_terdaftar, [fail]) :-
    diagnosis_akar(layar_blank, _).

test(stage5_keluhan_dan_sparepart) :-
    findall(G-SP, (penyebab_berantai(debu_menumpuk, G), perlu_komponen(G, SP)), Hasil),
    Hasil == [kipas_macet-sp02, ic_power_rusak-sp01],
    once(keluhan(t001, mati_total)).

test(f02_anti_refleksif_siklus_overheat, [fail]) :-
    penyebab_berantai(overheat, overheat).

test(f02_tanpa_duplikat_siklus_overheat) :-
    findall(true, penyebab_berantai(overheat, mati_total), Hasil),
    Hasil == [true].

test(f01_f04_tolak_akar_salah_ketik, [fail]) :-
    cek_layak_garansi(tumpahan_cairann, 12, utuh).

test(f03_f04_tolak_segel_rusak, [fail]) :-
    cek_layak_garansi(debu_menumpuk, 12, rusak).

:- end_tests(servis_laptop).
