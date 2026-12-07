# Laporan Hasil Uji & Checklist Konsistensi – Kelompok 1

**Semua 19 uji lulus** (Java 10/10, Prolog 9/9), melebihi minimum LKM (5 uji Java dan 5 query Prolog). Ada dua catatan kecil yang tidak membuat uji gagal; keduanya dilaporkan untuk diputuskan tim sebelum serah terima Minggu 14.

| Keterangan | Isian |
|---|---|
| Proyek | Sistem Manajemen Antrean Servis Laptop dan Penelusuran Akar Kerusakan |
| Kelompok / Kelas | Kelompok 1 / TI A |
| Penguji | Fariz Julian Nugraha (250535623884) – Peran 4: Pengujian, Integrasi & Dokumentasi |
| Tanggal uji | 1 Desember 2026 |
| Versi kode | Repo PadZz25/Project-PemrogramanLanjut, commit `e0048f7` (merge PR #7) |
| Perangkat uji | Laptop Windows (Lenovo) milik penguji |
| Versi JDK | OpenJDK 21.0.13 Temurin (syarat minimal JDK 17) |
| Versi SWI-Prolog | 10.0.2 for x64-win64 |
| File uji | `java/test/UjiBengkelService.java`, `prolog/uji_servis_laptop.pl` |

---

## 1. Hasil uji Java (JU-01 s.d. JU-10)

**10 dari 10 lulus.** Uji dijalankan dengan dua cara dan hasilnya sama:

- manual lewat menu CLI, berurutan dari seed data;
- otomatis lewat `java -cp out UjiBengkelService`.

| ID | Jenis | Skenario / Input | Hasil yang diharapkan | Hasil sebenarnya | Status |
|---|---|---|---|---|---|
| JU-01 | Positif | Menu 1: nama "Budi", gejala mati_total, estimasi 3 hari | Tiket T006 dibuat, status ANTRE, batasWaktu = hari ini + 3; penghitungTiket bertambah 1 | "BERHASIL: Tiket T006 dibuat untuk Budi (gejala: mati_total, status: ANTRE, batas: 2026-12-04)"; penghitung 5 → 6 | Lulus |
| JU-02 | Batas | Menu 1: estimasi = 1 hari | Diterima; tiket baru ANTRE, batasWaktu = hari ini + 1 | T007 dibuat, status ANTRE, batas 2026-12-02 | Lulus |
| JU-03 | Batas | Menu 1: estimasi = 0 hari | Ditolak: "Estimasi hari minimal 1."; tidak ada tiket baru | "PERINGATAN: Estimasi hari minimal 1."; tidak ada T008, penghitung tetap 7 | Lulus |
| JU-04 | Positif | Menu 3: T001, tujuan PERBAIKAN, akar debu_menumpuk | Status T001 DIAGNOSIS → PERBAIKAN; akar tercatat | Checklist Prolog tampil (4 akar), lalu "BERHASIL: Status T001: DIAGNOSIS -> PERBAIKAN."; akar = debu_menumpuk | Lulus |
| JU-05 | Negatif | Menu 3: T001 (PERBAIKAN), tujuan SELESAI | InvalidTicketFlowException; status tetap PERBAIKAN | "GAGAL: Transisi PERBAIKAN -> SELESAI tidak sah; status berikutnya yang sah: TESTING."; status tetap PERBAIKAN | Lulus |
| JU-06 | Negatif | Menu 4: T001, SP03 (stok 0), jumlah 1 | SparepartOutOfStockException; stok SP03 tetap 0, riwayat T001 tetap | "GAGAL: Stok SP03 (Adaptor 65W) tidak cukup: tersedia 0, diminta 1."; stok tetap 0, biaya T001 tetap Rp0 | Lulus |
| JU-07 | Batas | Menu 4: T001, SP02 (stok 1), jumlah 1 | Berhasil; stok SP02 = 0 dan tercantum sebagai stok kritis | "BERHASIL: SP02 (Kipas) x1 dipasang pada T001. Sisa stok: 0 [KRITIS]. Biaya pasang: Rp125,000." | Lulus |
| JU-08 | Batas | Menu 6 sebelum dan sesudah memakai SP01 1 unit (stok 3 → 2) | Stok 3: SP01 tidak kritis; stok 2: SP01 kritis | Sebelum: stok kritis hanya SP02 (0) dan SP03 (0). Sesudah: SP01 (2) ikut muncul | Lulus |
| JU-09 | Batas | `isDalamMasaGaransi()`: selesai hari ini − 30 vs − 31 | 30 hari → true; 31 hari → false | 30 hari → true; 31 hari → false (diuji lewat UjiBengkelService karena tidak ada di menu) | Lulus |
| JU-10 | Negatif | Menu utama "abc"; menu 3 dengan ID "T999" | "Input harus berupa angka 0–6." dan "Tiket T999 tidak ditemukan."; kembali ke menu | "Input harus berupa angka 0-8." dan "PERINGATAN: Tiket T999 tidak ditemukan."; kembali ke menu (rentang 0–8 karena ada menu 7–8) | Lulus |

Bukti: [`screenshots/uji_java.png`](screenshots/uji_java.png)

![Hasil uji Java](screenshots/uji_java.png)

Tanggal pada hasil mengikuti hari uji (1 Desember 2026). Seed data memakai tanggal relatif terhadap hari ini, jadi tanggalnya berubah bila diuji di hari lain.

**Cek tambahan (di luar Lampiran 1):**

- Tanpa SWI-Prolog, menu 1–6 tetap jalan, dan menu 7 hanya menampilkan peringatan "SWI-Prolog ('swipl') tidak ditemukan".
- Kesalahan input lain juga ditolak dengan pesan yang jelas:
  - jumlah sparepart 0 → "Jumlah sparepart minimal 1."
  - kode sparepart SP09 → "Sparepart SP09 tidak ditemukan."
  - memakai sparepart saat tiket belum berstatus PERBAIKAN → ditolak
- Uji mutasi: batas garansi sengaja diubah ke 31, dan JU-09 langsung gagal. Ini membuktikan ujinya benar-benar memeriksa batas tersebut.

---

## 2. Hasil uji Prolog (PU-01 s.d. PU-09)

**9 dari 9 lulus.** Query dicek lewat `swipl -s prolog/uji_servis_laptop.pl -g run_tests -t halt`. Hasil plunit: 10 tes lulus, termasuk tes Stage 5.

| ID | Jenis | Query | Hasil yang diharapkan | Hasil sebenarnya | Status |
|---|---|---|---|---|---|
| PU-01 | Positif | `?- layak_garansi(t003).` | true | true | Lulus |
| PU-02 | Negatif | `?- layak_garansi(t004).` | false (tumpahan_cairan = kelalaian) | false | Lulus |
| PU-03 | Negatif | `?- layak_garansi(t005).` | false (45 > 30 hari) | false | Lulus |
| PU-04 | Positif (multi-solusi) | `?- diagnosis_akar(mati_total, Akar).` | 4 solusi: adaptor_putus ; lonjakan_listrik ; debu_menumpuk ; tumpahan_cairan | 4 solusi, urutan sama | Lulus |
| PU-05 | Positif (rekursif) | `?- penyebab_berantai(debu_menumpuk, mati_total).` | true (4 langkah) | true (debu_menumpuk → kipas_macet → overheat → ic_power_rusak → mati_total) | Lulus |
| PU-06 | Batas (siklus) | `?- diagnosis_akar(overheat, Akar).` | Akar = debu_menumpuk ; false, berhenti | Hanya debu_menumpuk, query berhenti | Lulus |
| PU-07 | Batas | `?- assertz(klaim_garansi(t090, debu_menumpuk, 30, utuh)), layak_garansi(t090).` | true | true | Lulus |
| PU-08 | Batas | `?- assertz(klaim_garansi(t091, debu_menumpuk, 31, utuh)), layak_garansi(t091).` | false | false | Lulus |
| PU-09 | Negatif | `?- diagnosis_akar(layar_blank, Akar).` | false | false | Lulus |

Bukti: [`screenshots/uji_prolog.png`](screenshots/uji_prolog.png)

![Hasil uji Prolog](screenshots/uji_prolog.png)

Knowledge base berisi tepat 22 fakta sesuai rancangan:

| Predikat | Jumlah fakta |
|---|---|
| `gejala` | 2 |
| `kelalaian_pengguna` | 2 |
| `menyebabkan` | 11 |
| `perlu_komponen` | 3 |
| `keluhan` | 1 |
| `klaim_garansi` | 3 |

---

## 3. Ringkasan

| Modul | Jumlah uji | Lulus | Gagal | Catatan |
|---|---|---|---|---|
| Java | 10 | 10 | 0 | Pesan JU-10 menyesuaikan menu 0–8 |
| Prolog | 9 | 9 | 0 | Ditambah 1 tes Stage 5 di plunit, juga lulus |
| **Total** | **19** | **19** | **0** | |

---

## 4. Checklist konsistensi Java–Prolog (Stage 5)

13 dari 14 butir konsisten. Satu butir belum konsisten (akar kerusakan bebas di menu 3) dan dicatat untuk Angga.

**Tiket servis**
- [x] ID Prolog = ID Java huruf kecil (T001 ↔ t001); `PrologBridge` mengubah ke huruf kecil otomatis
- [x] Tiket di Prolog cocok dengan seed Java:
  - t001: mati_total
  - t003: debu_menumpuk, 12 hari
  - t004: tumpahan_cairan, 20 hari
  - t005: lonjakan_listrik, 45 hari
  - semua dengan segel utuh
- [x] Tiket baru (mis. T006) tidak perlu ditulis manual, karena menu 8 menambahkan fakta klaim sementara lewat `PrologBridge`

**Sparepart**
- [x] Kode sparepart cocok di kedua modul:
  - sp01 = IC Power (ic_power_rusak)
  - sp02 = Kipas (kipas_macet)
  - sp03 = Adaptor 65W (adaptor_putus)
  - SP04 (SSD) memang tidak dipakai di Prolog
- [x] Hasil `perlu_komponen/2` tampil huruf besar di menu 7 (SP02, SP01), lengkap dengan stok dari inventori Java

**Gejala dan akar kerusakan**
- [x] Java hanya menerima gejala `mati_total` dan `overheat` (`GEJALA_VALID` = isi `gejala/1`)
- [x] Akar kerusakan: namanya sudah identik di kedua modul, dan sejak penyempurnaan M15 (F01) Menu 3 menolak akar yang tidak termasuk hasil `diagnosis_akar/2` untuk gejala tiket tersebut (dengan daftar fallback sinkron bila SWI-Prolog sedang tidak aktif).

**Data garansi**
- [x] Batas 30 hari sama: `WarrantyEligible.BATAS_GARANSI_HARI = 30` dan `Hari =< 30` pada R4
- [x] Hari dihitung di Java dengan `ChronoUnit.DAYS` (`hitungHariSejakMulaiGaransi`)
- [x] `segelUtuh` true → `utuh`, false → `rusak` (`PrologBridge.cekKelayakanGaransi`)

**Simulasi alur T001**
- [x] Menu 2 menampilkan T001: gejala mati_total, status DIAGNOSIS, batas hari ini + 2
- [x] `diagnosis_akar` untuk t001 memberi 4 solusi akar kerusakan
- [x] `penyebab_berantai(debu_menumpuk, G)` + `perlu_komponen` memberi kipas_macet–sp02 dan ic_power_rusak–sp01
- [x] Di Java: T001 → PERBAIKAN, lalu pakai SP02 dan SP01. Stok SP02 1 → 0 dan SP01 3 → 2, keduanya muncul di stok kritis

**Catatan arsitektur:** LKM M12 menyebut Java dan Prolog berjalan terpisah tanpa bridge, tetapi kode sekarang punya `PrologBridge` (menu 7–8). Konvensi ID tetap terjaga, dan menu 1–6 tetap jalan walau SWI-Prolog tidak terpasang.

---

## 5. Catatan bug & perbaikan

Tidak ada uji yang gagal. Dua temuan berikut dilaporkan agar tim memutuskan sebelum serah terima Minggu 14.

| No | Temuan | Dampak | Dilaporkan ke | Usulan | Status |
|---|---|---|---|---|---|
| 1 | Pesan JU-10 menyesuaikan rentang menu aktif (`0-10` pada versi final M15), bukan `0–6` seperti rancangan awal M12 | Tidak ada; rentang menyesuaikan penambahan menu integrasi Prolog (7–8) serta menu restock & segel rusak (9–10) | Angga | Didokumentasikan pada README, laporan uji, dan catatan revisi M15 | Selesai (M15) |
| 2 | Menu 3 pada baseline M13 menerima akar kerusakan bebas berformat snake_case (contoh: `asal_ketik` atau `tumpahan_cairann`) | Salah ketik dapat tersimpan dan dianggap bukan kelalaian pada cek garansi | Angga & Fadly | Validasi akar terhadap `diagnosis_akar/2` (dengan fallback Java) serta cek `once(akar_masalah(Akar))` pada `cek_layak_garansi/3` | Selesai (M15 - F01) |

---

## 6. Uji Regresi Finalisasi Pertemuan 15 (Tindak Lanjut Review Kelompok 7)

Setelah menerapkan masukan F01–F04 dari Kelompok 7 pada 7 Desember 2026, seluruh uji lama maupun uji regresi baru dijalankan ulang (**Java 14/14 lulus, Prolog plunit 14/14 lulus**):

| ID Uji | Fokus Temuan | Skenario Uji | Hasil Aktual | Status |
|---|---|---|---|---|
| JU-11 | F01 (Java) | `ubahStatus("T006", PERBAIKAN, "tumpahan_cairann")` pada tiket `DIAGNOSIS` | Ditolak dengan `IllegalArgumentException` karena akar tidak terdaftar; status tetap `DIAGNOSIS` dan akar tetap `null` | Lulus |
| JU-12 | F01 (Fallback) | `BengkelService(null)` tanpa `PrologBridge`: input `asal_ketik` vs `debu_menumpuk` | `asal_ketik` ditolak dan `debu_menumpuk` diterima menggunakan daftar fallback sinkron | Lulus |
| JU-13 | F03 (Restock) | `restockSparepart("SP03", 3)` lalu uji nilai batas `restockSparepart("SP03", 0)` | Stok `SP03` naik `0 -> 3` (keluar dari stok kritis); input `0` ditolak dan stok tetap `3` | Lulus |
| JU-14 | F03 & F04 | `T003` dicek garansi Prolog (`true`), lalu `tandaiSegelRusak("T003")`, lalu dicek ulang | Segel berubah menjadi `rusak` (menolak penandaan ulang & tiket belum `SELESAI`); keputusan `cek_layak_garansi/3` berubah `true -> false` | Lulus |
| plunit #11 | F02 (Prolog) | `?- penyebab_berantai(overheat, overheat).` | `false` (tidak refleksif pada siklus `overheat`) | Lulus |
| plunit #12 | F02 (Prolog) | `findall(true, penyebab_berantai(overheat, mati_total), H)` | `H == [true]` (tepat 1 solusi, bebas duplikat siklus) | Lulus |
| plunit #13 | F01 & F04 | `?- cek_layak_garansi(tumpahan_cairann, 12, utuh).` | `false` (salah ketik ditolak karena bukan `akar_masalah`) | Lulus |
| plunit #14 | F03 & F04 | `?- cek_layak_garansi(debu_menumpuk, 12, rusak).` | `false` (segel rusak ditolak rule R4) | Lulus |
