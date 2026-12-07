# Sistem Manajemen Antrean Servis Laptop dan Penelusuran Akar Kerusakan

Tugas Besar Pemrograman Lanjut · Kelompok 1 · TI A · S1 Teknik Informatika

Aplikasi ini membantu bengkel servis laptop mengelola antrean tiket dan menelusuri akar kerusakan. Ada dua modul untuk satu masalah yang sama:

- **Java (CLI)** mengelola tiket servis, alur status, stok sparepart, dan laporan pemantauan.
- **SWI-Prolog** menelusuri sebab-akibat kerusakan (rekursi + backtracking) dan menilai kelayakan klaim garansi.

Kedua modul memakai konvensi ID yang sama, jadi bisa dijalankan terpisah. Selain itu, menu 7–8 di Java dapat memanggil Prolog langsung lewat `PrologBridge`. Menu ini opsional: menu 1–6 tetap berjalan walaupun SWI-Prolog belum terpasang.

---

## Anggota dan peran

| No | Nama | NIM | Peran |
|----|------|-----|-------|
| 1 | Devanda Afrylio Verryzaniodes Nofasmara | 250535624752 | Desain Sistem & Model OOP Java |
| 2 | Angga Maulana Wiranto | 250535620796 | Logika Layanan, Stream API & CLI Java |
| 3 | Fadly Muhammad Zakariya | 250535617974 | Knowledge Base & Penalaran Prolog |
| 4 | Fariz Julian Nugraha | 250535623884 | Pengujian, Integrasi & Dokumentasi |

---

## Struktur folder

```
Project-PemrogramanLanjut/
├── README.md
├── java/
│   ├── src/
│   │   ├── Main.java                     # entry point + menu CLI
│   │   ├── model/
│   │   │   ├── KomponenHardware.java     # abstract class sparepart
│   │   │   ├── KomponenKelistrikan.java  # IC Power, adaptor (jasa Rp75.000)
│   │   │   ├── KomponenPendingin.java    # kipas, heatsink (jasa Rp40.000)
│   │   │   ├── KomponenPenyimpanan.java  # SSD, RAM (jasa Rp50.000)
│   │   │   ├── TiketServis.java          # tiket + siklus status
│   │   │   ├── WarrantyEligible.java     # interface garansi (30 hari)
│   │   │   └── StatusTiket.java          # enum alur status
│   │   ├── service/
│   │   │   ├── BengkelService.java       # logika J1–J4 + Stream API
│   │   │   └── PrologBridge.java         # pemanggil SWI-Prolog (menu 7–8)
│   │   └── exception/
│   │       ├── SparepartOutOfStockException.java
│   │       └── InvalidTicketFlowException.java
│   └── test/
│       └── UjiBengkelService.java        # uji otomatis JU-01 s.d. JU-14
├── prolog/
│   ├── servis_laptop.pl                  # knowledge base: 22 fakta + rule R1–R4
│   └── uji_servis_laptop.pl              # uji plunit PU-01 s.d. PU-09 + Stage 5 + regresi M15
└── docs/
    ├── diagrams/                         # UML, peta penalaran, graf rantai kerusakan
    ├── screenshots/                      # bukti uji Java dan Prolog
    ├── CATATAN_REVISI_M15.md             # evaluasi & tindak lanjut review Kelompok 7 (M14->M15)
    ├── LAPORAN_HASIL_UJI.md
    ├── LOG_AIAS.md
    └── REVIEW_SILANG_PERAN1.md
```

---

## Kebutuhan perangkat

- **JDK 17 atau lebih baru** (diuji dengan OpenJDK 21.0.13 Temurin di Windows)
- **SWI-Prolog** (diuji dengan versi 10.0.2 dan 9.0.4). Hanya wajib untuk modul Prolog dan menu 7–8.
  - Windows: instal di lokasi default `C:\Program Files\swipl`. Program akan menemukannya otomatis.
  - Lokasi lain: pastikan perintah `swipl` ada di PATH.

---

## Cara menjalankan modul Java

Semua perintah dijalankan dari **folder root repo**, supaya `PrologBridge` bisa menemukan `prolog/servis_laptop.pl`.

```bash
# 1. Compile (javac mencari sendiri class di model/, service/, exception/)
javac -d out -sourcepath java/src java/src/Main.java

# 2. Jalankan
java -cp out Main
```

Saat program dimulai, seed data dimuat otomatis: tiket **T001–T005** dan sparepart **SP01–SP04**. Tanggal pada seed dihitung relatif terhadap hari ini, jadi skenario overdue dan garansi tetap sama kapan pun program dijalankan.

```
1. Buat tiket servis baru
2. Lihat daftar tiket
3. Perbarui status tiket
4. Pakai sparepart pada tiket
5. Lihat stok sparepart
6. Laporan overdue & stok kritis
7. Diagnosis akar kerusakan via Prolog
8. Cek kelayakan klaim garansi via Prolog
9. Restock stok sparepart
10. Tandai segel garansi tiket rusak
0. Keluar
```

Data hanya disimpan di memori (in-memory), jadi semua perubahan hilang saat program ditutup.

### Data awal (seed)

| Tiket | Pelanggan | Gejala | Status | Keterangan |
|-------|-----------|--------|--------|------------|
| T001 | Andi | mati_total | DIAGNOSIS | Tiket contoh untuk alur Stage 5 |
| T002 | Rina | overheat | PERBAIKAN | Overdue 2 hari |
| T003 | Dedi | mati_total | SELESAI | Selesai 12 hari lalu, akar debu_menumpuk → layak garansi |
| T004 | Siti | mati_total | SELESAI | Akar tumpahan_cairan (kelalaian) → tidak layak |
| T005 | Hendra | mati_total | SELESAI | Selesai 45 hari lalu → tidak layak |

| Kode | Nama | Stok awal | Jenis |
|------|------|-----------|-------|
| SP01 | IC Power | 3 | Kelistrikan |
| SP02 | Kipas | 1 | Pendingin |
| SP03 | Adaptor 65W | 0 | Kelistrikan |
| SP04 | SSD 512GB | 5 | Penyimpanan |

---

## Cara menjalankan modul Prolog

```bash
swipl prolog/servis_laptop.pl
```

Contoh query (tekan `;` untuk melihat solusi berikutnya):

```prolog
?- diagnosis_akar(mati_total, Akar).              % 4 kemungkinan akar kerusakan
?- penyebab_berantai(debu_menumpuk, mati_total).  % rantai sebab-akibat (rekursif)
?- layak_garansi(t003).                           % true
?- layak_garansi(t004).                           % false (kelalaian pengguna)
?- akar_masalah(X).                               % daftar akar masalah sejati
```

---

## Cara menjalankan pengujian

```bash
# Uji Java JU-01 s.d. JU-14 (tanpa library tambahan)
javac -encoding UTF-8 -d out -sourcepath java/src java/test/UjiBengkelService.java
java -cp out UjiBengkelService

# Uji Prolog PU-01 s.d. PU-09 + Stage 5 + regresi M15 (plunit)
swipl -s prolog/uji_servis_laptop.pl -g run_tests -t halt
```

Hasil pengujian final Pertemuan 15 (7 Desember 2026): **Java 14/14 lulus, Prolog plunit 14/14 lulus**. Rinciannya ada di [`docs/LAPORAN_HASIL_UJI.md`](docs/LAPORAN_HASIL_UJI.md), catatan perubahan pasca code review Kelompok 7 ada di [`docs/CATATAN_REVISI_M15.md`](docs/CATATAN_REVISI_M15.md), dan bukti tangkapan layar ada di [`docs/screenshots/`](docs/screenshots/).

> Jika perintah di-paste ke CMD, pastikan tetap satu baris. Perintah yang terpotong ke baris baru akan membuat javac hanya meng-compile sebagian file.

---

## Fitur utama

**Java**

| ID | Fitur | Aturan |
|----|-------|--------|
| J1 | Membuat tiket servis | Gejala harus `mati_total` atau `overheat`, estimasi minimal 1 hari. ID berurutan (T006, T007, …), status awal ANTRE. |
| J2 | Memperbarui status | Hanya boleh maju satu langkah: ANTRE → DIAGNOSIS → PERBAIKAN → TESTING → SELESAI. Akar kerusakan wajib terdaftar untuk gejala tiket saat menuju PERBAIKAN. |
| J3 | Memakai sparepart | Hanya pada tiket berstatus PERBAIKAN dan bila stok cukup. Jika gagal, stok dan riwayat tidak berubah. |
| J4 | Laporan pemantauan | Tiket overdue, sparepart stok kritis (≤ 2), dan jumlah tiket per status (Stream API). |
| J5 | Restock & audit segel *(M15)* | Menu 9 menambah kembali stok sparepart (`tambahStok`); Menu 10 menandai segel tiket SELESAI sebagai rusak (`rusakkanSegel`) untuk pengujian penuh syarat garansi R4. |

**Prolog**

| Rule | Fungsi |
|------|--------|
| R1 `akar_masalah/1` | Mengenali akar masalah sejati (tidak dipicu gangguan lain). |
| R2 `penyebab_berantai/2` | Menelusuri sebab-akibat secara rekursif; list `Visited` pada base case maupun recursive case mencegah infinite loop, refleksivitas siklus, dan solusi duplikat. |
| R3 `diagnosis_akar/2` | Checklist semua kemungkinan akar kerusakan dari satu gejala (backtracking). |
| R4 `layak_garansi/1` & `cek_layak_garansi/3` | Klaim layak bila akar terdaftar sebagai `akar_masalah`, 0 ≤ hari ≤ 30, segel utuh, dan akar bukan kelalaian pengguna. |

---

## Diagram rancangan

File sumber `.drawio` dan gambar `.png` ada di [`docs/diagrams/`](docs/diagrams/).

### UML Class Diagram (Java)

Struktur class modul Java dan relasinya:
- class `KomponenHardware` (abstract) beserta 3 subclass-nya;
- class `TiketServis`, yang mengimplementasikan interface `WarrantyEligible`;
- komposisi di `BengkelService`;
- dependensi exception (*throws*);
- `PrologBridge`.

![UML Class Diagram – Sistem Manajemen Antrean Servis Laptop](docs/diagrams/UML_Class_Diagram_Servis_Laptop.png)

### Graf Rantai Kerusakan (Prolog R1–R3)

Graf fakta `menyebabkan/2` dari akar masalah ke gejala, yaitu jalur yang ditelusuri mundur oleh rekursi R2 dan backtracking R3. Garis biru menandai siklus `overheat` yang diputus oleh list `Visited`.

![Graf Rantai Kerusakan – menyebabkan/2, rekursi R2, backtracking R3](docs/diagrams/Graf_Rantai_Kerusakan_Prolog.png)

### Peta Penalaran Garansi (Prolog R4)

Alur pembuktian `?- layak_garansi(t003).` diperiksa melalui 4 syarat secara berurutan:
1. fakta klaim;
2. batas 30 hari;
3. segel utuh;
4. bukan kelalaian pengguna.

Diagram ini juga menunjukkan pembanding untuk t004 dan t005, yang hasilnya false.

![Peta Penalaran Rule R4 layak_garansi](docs/diagrams/Peta_Penalaran_Rule_Garansi_Prolog.png)

---

## Konvensi ID Java–Prolog

| Data | Java | Prolog | Aturan |
|------|------|--------|--------|
| Tiket | `"T001"` | `t001` | ID Prolog = ID Java dalam huruf kecil |
| Sparepart | `"SP01"` | `sp01` | Sama, huruf kecil di Prolog |
| Gejala / akar kerusakan | `"mati_total"`, `"debu_menumpuk"` | `mati_total`, `debu_menumpuk` | Nama identik, huruf kecil dengan garis bawah |
| Batas garansi | `WarrantyEligible.BATAS_GARANSI_HARI = 30` | `Hari =< 30` (R4) | Batas sama di kedua modul |
| Segel | `segelUtuh = true / false` | `utuh / rusak` | Dikonversi oleh `PrologBridge` |

---

## Contoh alur pemakaian (Java + Prolog)

1. **Java, menu 2:** T001 masuk dengan gejala `mati_total`, status DIAGNOSIS.
2. **Prolog (atau menu 7):** `?- keluhan(t001, G), diagnosis_akar(G, Akar).` → 4 kemungkinan akar: adaptor_putus, lonjakan_listrik, debu_menumpuk, tumpahan_cairan.
3. Pemeriksaan fisik mengonfirmasi `debu_menumpuk`:
   `?- penyebab_berantai(debu_menumpuk, G), perlu_komponen(G, SP).` → `kipas_macet`–`sp02` dan `ic_power_rusak`–`sp01`.
4. **Java, menu 3:** T001 → PERBAIKAN dengan akar `debu_menumpuk`.
5. **Java, menu 4:** pakai SP02 dan SP01 masing-masing 1 unit. Stok SP02 1 → 0 dan SP01 3 → 2, keduanya muncul di laporan stok kritis (menu 6).

---

## Batasan sistem

- Antarmuka hanya console (CLI), tanpa GUI, web, atau mobile.
- Data hanya in-memory, tanpa database atau file.
- Knowledge base Prolog dibatasi pada dua gejala: `mati_total` dan `overheat`.
- Tidak ada fitur pembayaran, login multi-user, atau cetak struk.

---

## Catatan untuk kelompok penerima (Minggu 14)

- Menambah jenis sparepart baru (mis. `KomponenLayar`) cukup dengan membuat subclass `KomponenHardware`. Kode perhitungan biaya tidak perlu diubah.
- Menambah gejala baru: tambahkan fakta `gejala/1` dan `menyebabkan/2` di Prolog, lalu daftarkan gejalanya di `BengkelService.GEJALA_VALID`.
- Temuan terbuka dari pengujian ada di bagian *Catatan bug & perbaikan* pada [`docs/LAPORAN_HASIL_UJI.md`](docs/LAPORAN_HASIL_UJI.md).

---

## Penggunaan AI

Penggunaan Generative AI selama pengerjaan dicatat di [`docs/LOG_AIAS.md`](docs/LOG_AIAS.md).
