% Dynamic agar uji batas (PU-07/PU-08) dan PrologBridge dapat menambah klaim saat runtime.
:- dynamic klaim_garansi/4.

gejala(mati_total).
gejala(overheat).

kelalaian_pengguna(tumpahan_cairan).
kelalaian_pengguna(jatuh_fisik).

menyebabkan(debu_menumpuk, kipas_macet).
menyebabkan(kipas_macet, overheat).
menyebabkan(overheat, ic_power_rusak).
menyebabkan(ic_power_rusak, mati_total).
menyebabkan(lonjakan_listrik, ic_power_rusak).
menyebabkan(adaptor_putus, mati_total).
menyebabkan(tumpahan_cairan, korsleting_board).
menyebabkan(korsleting_board, mati_total).
% Siklus overheat untuk menguji pencegahan infinite loop oleh list Visited.
menyebabkan(overheat, thermal_throttling_gagal).
menyebabkan(thermal_throttling_gagal, tegangan_tidak_stabil).
menyebabkan(tegangan_tidak_stabil, overheat).

% ID sp01-sp03.
perlu_komponen(ic_power_rusak, sp01).
perlu_komponen(kipas_macet, sp02).
perlu_komponen(adaptor_putus, sp03).

keluhan(t001, mati_total).

% Format: klaim_garansi(IdTiket, AkarKerusakan, HariSejakSelesai, StatusSegel).
klaim_garansi(t003, debu_menumpuk, 12, utuh).
klaim_garansi(t004, tumpahan_cairan, 20, utuh).
klaim_garansi(t005, lonjakan_listrik, 45, utuh).

akar_masalah(X) :-
    menyebabkan(X, _),
    \+ menyebabkan(_, X).

% List Visited memutus siklus overheat agar penelusuran mundur tidak infinite loop.
penyebab_berantai(X, Y) :-
    telusur(X, Y, [Y]).

telusur(X, Y, _) :-
    menyebabkan(X, Y).
telusur(X, Y, Visited) :-
    menyebabkan(Z, Y),
    \+ member(Z, Visited),
    telusur(X, Z, [Z|Visited]).

diagnosis_akar(Gejala, Akar) :-
    gejala(Gejala),
    penyebab_berantai(Akar, Gejala),
    akar_masalah(Akar).

% Batas 30 hari disamakan dengan WarrantyEligible.BATAS_GARANSI_HARI di Java.
layak_garansi(T) :-
    klaim_garansi(T, Akar, Hari, Segel),
    Hari >= 0,
    Hari =< 30,
    Segel == utuh,
    \+ kelalaian_pengguna(Akar).
