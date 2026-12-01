# Log Penggunaan Generative AI (AIAS) – Kelompok 1

Log ini mencatat penggunaan Generative AI selama Tugas Besar, sebagai kelanjutan Lampiran 3 LKM M12. Alat yang dipakai tim adalah **Gemini** dan **Claude**. Semua keluaran AI diperiksa dan diuji tim sebelum dipakai.

> **Status draf.** Baris 7–9 (Minggu 13) disusun berdasarkan pembagian tugas dan riwayat commit, belum dari keterangan langsung anggota. Sebelum dikumpulkan, setiap anggota perlu:
> - memastikan kolom **Alat AI** sesuai (Gemini, Claude, atau keduanya);
> - memastikan kolom **Topik** sesuai dengan yang benar-benar ditanyakan;
> - menghapus tanda ⚠ setelah baris itu dikonfirmasi.

---

## Minggu 12 – Analisis & Rancangan (dari Lampiran 3 LKM M12)

| No | Tahap / Bagian | Alat AI | Pertanyaan / Topik | Verifikasi & Keputusan Tim |
|---|---|---|---|---|
| 1 | Pra-Stage 1 (Ruang lingkup & kelayakan) | Gemini | Batasan fitur yang realistis untuk proyek Java + Prolog dalam 2 minggu, dan cara memenuhi syarat minimum tanpa membuat sistem terlalu rumit | Dicocokkan dengan ketentuan LKM. Tim menyepakati CLI, penyimpanan in-memory, dan dua modul terpisah |
| 2 | Stage 1 (Brainstorming tema) | Gemini | Kategori masalah yang cocok untuk Java + Prolog, dan evaluasi beberapa ide tema | Tim membandingkan kelebihan dan risiko tiap opsi, lalu memilih tema servis laptop |
| 3 | Stage 2 (Aturan bisnis) | Gemini | Risiko bila status tiket bisa dilompati atau sparepart dipakai sebelum PERBAIKAN, serta syarat garansi yang objektif | Tim merumuskan 4 fitur Java, 4 kebutuhan Prolog, 3 aturan bisnis, dan 2 kriteria kualitas |
| 4 | Stage 3 (Desain OOP) | Gemini | Alasan abstract class vs interface, pemilihan LinkedHashMap dan method generik, serta kapan memakai checked exception | Justifikasi tiap konsep ditelaah, lalu diterapkan pada rancangan class |
| 5 | Stage 4 (Logika Prolog) | Gemini | Manfaat Prolog dibanding filter di Java, penelusuran mundur, dan cara list Visited mencegah infinite loop | Tim menelusuri 22 fakta dan 4 rule secara manual, termasuk kasus false |
| 6 | Stage 5 (Sinkronisasi & edge case) | Gemini | Cara menjaga konsistensi data Java–Prolog dan nilai batas yang rawan terlewat | Tim menetapkan konvensi ID (T001 ↔ t001, SP01 ↔ sp01) dan menambah uji nilai batas |

---

## Minggu 13 – Implementasi, Pengujian & Dokumentasi

| No | Anggota / Bagian | Alat AI | Pertanyaan / Topik | Verifikasi & Keputusan Tim |
|---|---|---|---|---|
| 7 ⚠ | Devanda – Model OOP Java (`model/`, `exception/`) | Gemini / Claude | Membantu menulis `KomponenHardware` beserta 3 subclass, `TiketServis`, `WarrantyEligible`, `StatusTiket`, dan dua checked exception. Termasuk enkapsulasi stok/status, factory `buatDataSeed`, dan pesan error yang sesuai LKM | Kode dicocokkan dengan UML Class Diagram dan tabel Stage 3. Pesan exception disamakan dengan JU-05 dan JU-06. Diuji lewat JU-04 s.d. JU-09 (lulus) |
| 8 ⚠ | Angga – Layanan, Stream API & CLI (`BengkelService`, `Main`, `PrologBridge`) | Gemini / Claude | Membantu menulis fitur J1–J4, dua pipeline Stream (overdue, stok kritis) dan `groupingBy`, loop menu dengan penanganan input, serta `PrologBridge` (ProcessBuilder, timeout, validasi atom Prolog) | Fitur dijalankan dengan seed data T001–T005 dan SP01–SP04. Perbaikan validasi atom dan input menu 7 di-commit terpisah. Diuji lewat JU-01 s.d. JU-10 (lulus) |
| 9 ⚠ | Fadly – Knowledge base & penalaran Prolog (`prolog/`, `docs/diagrams/`) | Gemini / Claude | Membantu menyusun 22 fakta dan rule R1–R4 (rekursi dengan Visited, backtracking, multi-kondisi), tes plunit PU-01 s.d. PU-09, serta menyinkronkan diagram UML dan peta penalaran dengan implementasi | Query dijalankan di SWI-Prolog dan dicocokkan dengan Lampiran 1. plunit 10/10 lulus. Diagram diperbarui agar sesuai kode |
| 10 | Fariz – Pengujian, integrasi & dokumentasi | Claude | Menjalankan rencana uji JU-01 s.d. JU-10 dan PU-01 s.d. PU-09, membuat uji otomatis `UjiBengkelService.java`, memeriksa konsistensi ID Java–Prolog, menyusun README, laporan hasil uji, log AIAS ini, dan review silang bagian Devanda | Fariz menjalankan ulang uji di laptop sendiri (Windows, JDK 21.0.13, SWI-Prolog 10.0.2) pada 1 Desember 2026: Java 10/10 dan Prolog 10/10 lulus, sama dengan laporan. Screenshot disimpan di docs/screenshots. Dua temuan (pesan JU-10 dan validasi akar kerusakan) dilaporkan ke Angga, bukan diubah langsung |

---

## Pernyataan

Tim menggunakan AI sebagai alat bantu untuk berdiskusi, menulis draf kode, dan menyusun dokumentasi. Keputusan desain, pengujian, dan isi akhir tetap menjadi tanggung jawab anggota sesuai pembagian peran di Lampiran 2 LKM M12.
