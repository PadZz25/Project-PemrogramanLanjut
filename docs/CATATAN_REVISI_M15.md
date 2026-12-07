# Catatan Evaluasi, Refactoring & Penyempurnaan Pertemuan 15

| Keterangan | Isian |
|---|---|
| Proyek | Sistem Manajemen Antrean Servis Laptop dan Penelusuran Akar Kerusakan |
| Kelompok Pemilik | Kelompok 1 / TI A |
| Kelompok Reviewer (M14) | Kelompok 7 / TI A |
| Tanggal Finalisasi | 7 Desember 2026 |

Dokumen ini merangkum evaluasi teknis Kelompok 1 terhadap hasil *cross-team code review* dari Kelompok 7 pada Pertemuan 14, daftar perubahan yang diterapkan pada versi final (v2.0 / M15), serta hasil *regression testing*.

---

## 1. Evaluasi Masukan Kelompok 7 & Keputusan Teknis

Seluruh 4 temuan dan rekomendasi Kelompok 7 (**F01 s.d. F04**) dievaluasi dan **diterima sepenuhnya** karena relevan langsung dengan kebenaran logika domain, pencegahan duplikasi kode (*DRY / Single Source of Truth*), serta kelengkapan skenario uji CLI:

| ID | Kategori | Ringkasan Temuan Kelompok 7 | Keputusan | Perubahan & Alasan Teknis |
|---|---|---|---|---|
| **F01** | Bug Fix (Java & Prolog) | Menu 3 hanya memeriksa pola regex `snake_case`, sedangkan `layak_garansi/1` hanya mengecek `\+ kelalaian_pengguna(Akar)`. Akibatnya, salah ketik seperti `tumpahan_cairann` diterima Menu 3 dan lolos sebagai `LAYAK GARANSI (true)` di Menu 8. | **Diterapkan** | 1. `BengkelService.ubahStatus()` memvalidasi `akarKerusakan` terhadap daftar akar sah dari `PrologBridge.diagnosisAkar()` untuk gejala tiket terkait (dengan fallback `AKAR_FALLBACK_PER_GEJALA` bila SWI-Prolog tidak terpasang).<br>2. Di Prolog, `cek_layak_garansi/3` memverifikasi `once(akar_masalah(Akar))` sebelum mengevaluasi `\+ kelalaian_pengguna(Akar)` agar *Negation as Failure* tidak meloloskan atom yang tidak terdaftar. |
| **F02** | Bug Fix (Prolog) | Klausa dasar `telusur(X, Y, _) :- menyebabkan(X, Y).` mengabaikan list `Visited`, sehingga pada siklus `overheat` query `penyebab_berantai(overheat, overheat)` bernilai `true` dan `penyebab_berantai(overheat, mati_total)` menghasilkan solusi ganda. | **Diterapkan** | Mengubah klausa dasar menjadi `telusur(X, Y, Visited) :- menyebabkan(X, Y), \+ member(X, Visited).` Pemanggilan `menyebabkan(X, Y)` di awal memastikan `X` dan `Y` sudah *ground* sebelum negasi `\+ member/2` dievaluasi. |
| **F03** | Fitur Baru (Model, Service, CLI) | `KomponenHardware.tambahStok()` belum memiliki menu restock di CLI, dan `TiketServis.segelUtuh` selalu `true` tanpa opsi perubahan sehingga cabang segel rusak pada R4 belum bisa diperagakan dari CLI Java. | **Diterapkan** | 1. Menambahkan `BengkelService.restockSparepart()` dan **Menu 9 (Restock stok sparepart)**.<br>2. Menambahkan method terenkapsulasi satu arah `TiketServis.rusakkanSegel()` (hanya untuk tiket `SELESAI`, tanpa membuka setter bebas `setSegelUtuh`), `BengkelService.tandaiSegelRusak()`, dan **Menu 10 (Tandai segel garansi tiket rusak)**.<br>3. Memperbarui `MENU_MAX` menjadi `10`. |
| **F04** | Refactoring (Prolog & `PrologBridge`) | `PrologBridge.cekKelayakanGaransi()` menyusun string query 12 baris dengan `retractall`/`assertz` serta blok `catch` yang menulis ulang rumus R4 di Java (duplikasi aturan di dua bahasa). | **Diterapkan** | Mengekstrak predikat `cek_layak_garansi(Akar, Hari, Segel)` di `prolog/servis_laptop.pl` yang dipakai bersama oleh `layak_garansi/1` dan `PrologBridge`. Query di Java disederhanakan menjadi 1 baris tanpa `retractall`/`assertz` dan tanpa duplikasi aturan garansi. |

---

## 2. Ringkasan File yang Dimodifikasi pada M15

- `prolog/servis_laptop.pl` — perbaikan klausa dasar `telusur/3` (`\+ member(X, Visited)`) dan ekstraksi predikat `cek_layak_garansi/3`.
- `prolog/uji_servis_laptop.pl` — penambahan 4 unit test regresi (`f02_anti_refleksif_siklus_overheat`, `f02_tanpa_duplikat_siklus_overheat`, `f01_f04_tolak_akar_salah_ketik`, `f03_f04_tolak_segel_rusak`).
- `java/src/model/TiketServis.java` — penambahan method domain `rusakkanSegel()` dengan penjagaan status `SELESAI` dan transisi satu arah.
- `java/src/service/PrologBridge.java` — penyederhanaan `cekKelayakanGaransi()` memanggil `cek_layak_garansi/3` secara langsung.
- `java/src/service/BengkelService.java` — penambahan `daftarAkarSahUntukGejala()` (Prolog + fallback offline), validasi keabsahan akar pada `ubahStatus()`, `restockSparepart()`, dan `tandaiSegelRusak()`.
- `java/src/Main.java` — penambahan Menu 9 (Restock) dan Menu 10 (Tandai Segel Rusak), serta penampilan daftar akar sah pada Menu 3.
- `java/test/UjiBengkelService.java` — penambahan uji regresi otomatis `JU-11` s.d. `JU-14`.
- `docs/diagrams/UML_Class_Diagram_Servis_Laptop.drawio`, `README.md`, dan `docs/LAPORAN_HASIL_UJI.md` — sinkronisasi dokumentasi versi final.

---

## 3. Hasil Final Regression Testing

- **Kompilasi Java (`javac -encoding UTF-8 -Xlint:all`):** 0 error, 0 warning.
- **Uji Otomatis Java (`UjiBengkelService`):** **14/14 LULUS** (`JU-01` s.d. `JU-14`).
- **Uji Otomatis Prolog (`plunit` `uji_servis_laptop.pl`):** **14/14 LULUS** (`PU-01` s.d. `PU-09`, `Stage 5`, dan 4 uji regresi `F01–F04`).
