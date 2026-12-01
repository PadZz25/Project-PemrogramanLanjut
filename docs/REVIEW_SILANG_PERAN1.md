# Review Silang – Peran 1 (Desain Sistem & Model OOP Java)

| | |
|---|---|
| Bagian yang direview | Devanda Afrylio Verryzaniodes Nofasmara (250535624752) |
| Reviewer | Fariz Julian Nugraha (250535623884) – Peran 4 |
| Tanggal | 1 Desember 2026 |
| Lingkup | `java/src/model/`, `java/src/exception/`, `docs/diagrams/UML_Class_Diagram_Servis_Laptop` |
| Acuan | Stage 3 dan Lampiran 2 LKM M12 |

**Kesimpulan: sesuai rancangan dan siap diserahkan.** Semua konsep OOP yang dijanjikan di Stage 3 sudah ada di kode, dan UML cocok dengan implementasi. Uji yang menyentuh bagian ini (JU-04 s.d. JU-09) semuanya lulus. Catatan di bawah hanya saran, tidak ada yang wajib diperbaiki sebelum Minggu 14.

---

## Yang sudah sesuai

| Konsep (Stage 3) | Bukti di kode | Hasil |
|---|---|---|
| Encapsulation | `stok` dan `status` private, hanya berubah lewat `kurangiStok`/`tambahStok` dan `majukanStatus`. `getKomponenTerpakai()` mengembalikan salinan read-only | Sesuai |
| Abstract class | `KomponenHardware` abstract, dengan `hitungBiayaPasang()` dan `getRingkasanSpesifikasi()` abstract | Sesuai |
| Inheritance + overriding | `KomponenKelistrikan`, `KomponenPendingin`, `KomponenPenyimpanan` meng-override kedua method. Biaya jasa Rp75.000 / Rp40.000 / Rp50.000 sesuai rancangan | Sesuai |
| Polymorphism | `TiketServis.hitungTotalBiaya()` menjumlahkan `hitungBiayaPasang()` dari `List<KomponenHardware>` | Sesuai |
| Interface | `WarrantyEligible` dengan konstanta 30 hari dan method default `isDalamMasaGaransi`, diimplementasikan `TiketServis` | Sesuai |
| Enum alur status | `StatusTiket.berikutnya()` dan `bolehMenujuKe()` hanya mengizinkan maju satu langkah | Sesuai |
| Checked exception | `SparepartOutOfStockException` dan `InvalidTicketFlowException` extends `Exception`. Atribut dan pesan sesuai rancangan | Sesuai |
| Validasi data | Constructor menolak kode/nama kosong, stok/harga negatif, tegangan/RPM/kapasitas ≤ 0, dan tanggal yang tidak masuk akal | Sesuai |
| UML Class Diagram | Semua class, atribut, method, dan relasi (extends, implements, komposisi, agregasi, throws) cocok dengan kode, termasuk `PrologBridge` | Sesuai |

---

## Saran (opsional)

1. **Override `getMessage()` di kedua exception hanya memanggil `super`.** Hasilnya sama dengan tanpa override. Boleh dihapus, atau dibiarkan agar tetap sama dengan UML.
2. **`segelUtuh` selalu `true` untuk tiket baru, dan tidak ada menu untuk mengubahnya.** Akibatnya, cabang "segel rusak" pada R4 tidak bisa diperagakan dari Java, hanya dari Prolog. Ini bisa jadi ide fitur untuk kelompok penerima di Minggu 14.
3. **`tambahStok()` belum dipakai di menu mana pun.** Belum ada fitur restock. Ini juga kandidat fitur baru di Minggu 14.
4. **`majukanStatus()` mencatat `tanggalSelesai = LocalDate.now()` secara langsung.** Tidak salah, tetapi menyulitkan pengujian tanggal. Pilihan lain: menerima tanggal sebagai parameter.
5. **Biaya jasa dihitung per unit.** Memakai 2 unit SP01 berarti jasa pasang Rp75.000 terhitung dua kali. Pastikan ini memang aturan yang diinginkan tim.
