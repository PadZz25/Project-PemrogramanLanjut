# Project-PemrogramanLanjut
# Sistem Manajemen Antrean Servis Laptop dan Penelusuran Akar Kerusakan

Proyek Tugas Besar Pemrograman Lanjut, Kelompok 1, kelas TI A (S1 Teknik Informatika).

Aplikasi ini terdiri dari dua modul yang membahas satu masalah yang sama, yaitu bengkel servis laptop:

- **Java (CLI)** mengelola tiket servis, alur status, stok sparepart, dan laporan pemantauan.
- **Prolog (SWI-Prolog)** menelusuri akar kerusakan dari gejala dan menentukan kelayakan klaim garansi.

Kedua modul dijalankan **terpisah** (tanpa JPL/API). Keterkaitannya dijaga lewat konvensi ID yang sama (lihat bagian *Konvensi ID Java–Prolog*).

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

> TODO: sesuaikan dengan struktur folder yang sebenarnya.

```
proyek/
├── README.md
├── java/
│   └── src/
│       ├── Main.java
│       ├── BengkelService.java
│       ├── KomponenHardware.java
│       ├── KomponenKelistrikan.java
│       ├── KomponenPendingin.java
│       ├── KomponenPenyimpanan.java
│       ├── TiketServis.java
│       ├── WarrantyEligible.java
│       ├── StatusTiket.java
│       ├── SparepartOutOfStockException.java
│       └── InvalidTicketFlowException.java
├── prolog/
│   └── TODO_nama_file.pl
└── docs/
    ├── UML_Class_Diagram.png
    ├── Laporan_Hasil_Uji.pdf
    └── Log_AIAS.pdf
```

---

## Kebutuhan perangkat

- JDK 17 atau lebih baru
- SWI-Prolog (versi: TODO)
- Terminal / Command Prompt, atau VS Code

---

## Cara menjalankan modul Java

> TODO: cocokkan perintah dengan struktur folder dan package yang dipakai.

```bash
cd java
javac -d out src/*.java
java -cp out Main
```

Saat program berjalan, seed data otomatis dimuat (tiket T001–T005, sparepart SP01–SP04), lalu muncul menu:

```
1. Buat tiket            (J1)
2. Lihat daftar tiket
3. Perbarui status tiket (J2)
4. Pakai sparepart       (J3)
5. Lihat stok
6. Laporan overdue & stok kritis (J4)
0. Keluar
```

Data hanya disimpan di memori, jadi semua perubahan hilang saat program ditutup.

---

## Cara menjalankan modul Prolog

```bash
cd prolog
swipl TODO_nama_file.pl
```

Atau dari dalam SWI-Prolog:

```prolog
?- consult('TODO_nama_file.pl').
```

Contoh query (tekan `;` untuk melihat solusi berikutnya):

```prolog
?- diagnosis_akar(mati_total, Akar).            % semua kemungkinan akar kerusakan
?- penyebab_berantai(debu_menumpuk, mati_total). % rantai sebab-akibat (rekursif)
?- layak_garansi(t003).                         % cek kelayakan garansi
?- akar_masalah(X).                             % daftar akar masalah sejati
```

---

## Fitur utama

**Java**

| ID | Fitur | Ringkasan |
|----|-------|-----------|
| J1 | Membuat tiket servis | Gejala harus `mati_total` atau `overheat`, estimasi minimal 1 hari. Tiket baru berstatus ANTRE. |
| J2 | Memperbarui status | Hanya boleh maju satu langkah: ANTRE → DIAGNOSIS → PERBAIKAN → TESTING → SELESAI. |
| J3 | Memakai sparepart | Hanya pada tiket berstatus PERBAIKAN dan bila stok cukup. Stok tidak pernah negatif. |
| J4 | Laporan pemantauan | Tiket overdue, sparepart stok kritis (≤ 2), dan jumlah tiket per status. |

**Prolog**

| Rule | Fungsi |
|------|--------|
| R1 `akar_masalah/1` | Mengenali akar masalah sejati (tidak dipicu gangguan lain). |
| R2 `penyebab_berantai/2` | Menelusuri sebab-akibat secara rekursif, aman dari siklus (Visited). |
| R3 `diagnosis_akar/2` | Checklist semua kemungkinan akar kerusakan dari satu gejala (backtracking). |
| R4 `layak_garansi/1` | Garansi layak bila ≤ 30 hari, segel utuh, dan bukan kelalaian pengguna. |

---

## Konvensi ID Java–Prolog

| Data | Java | Prolog | Aturan |
|------|------|--------|--------|
| Tiket | `"T001"` | `t001` | ID Prolog = ID Java dalam huruf kecil |
| Sparepart | `"SP01"` | `sp01` | Sama, huruf kecil di Prolog |
| Gejala / akar kerusakan | `"mati_total"`, `"debu_menumpuk"` | `mati_total`, `debu_menumpuk` | Nama identik, huruf kecil dengan garis bawah |
| Batas garansi | `BATAS_GARANSI_HARI = 30` | `Hari =< 30` | Batas sama di kedua modul |

---

## Contoh alur pemakaian (Java + Prolog)

1. **Java:** menu 2, cek tiket T001 (gejala `mati_total`, status DIAGNOSIS).
2. **Prolog:** `?- keluhan(t001, G), diagnosis_akar(G, Akar).` menghasilkan 4 kemungkinan akar kerusakan.
3. Setelah pemeriksaan fisik mengonfirmasi `debu_menumpuk`:
   `?- penyebab_berantai(debu_menumpuk, G), perlu_komponen(G, SP).` menghasilkan `sp02` dan `sp01`.
4. **Java:** menu 3 (T001 → PERBAIKAN, akar `debu_menumpuk`), lalu menu 4 memakai SP02 dan SP01.

---

## Hasil pengujian

Rincian lengkap ada di `docs/Laporan_Hasil_Uji`.

| Modul | Jumlah uji | Lulus | Gagal |
|-------|-----------|-------|-------|
| Java (JU-01 s.d. JU-10) | 10 | TODO | TODO |
| Prolog (PU-01 s.d. PU-09) | 9 | TODO | TODO |

---

## Batasan sistem

- Hanya antarmuka console (CLI), tanpa GUI, web, atau mobile.
- Data hanya in-memory, tanpa database atau file.
- Knowledge base Prolog dibatasi pada dua gejala: `mati_total` dan `overheat`.
- Tidak ada fitur pembayaran, login multi-user, atau cetak struk.

---

## Penggunaan AI

Log penggunaan Generative AI (AIAS) ada di `docs/Log_AIAS`.
