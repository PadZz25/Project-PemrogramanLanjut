import exception.InvalidTicketFlowException;
import exception.SparepartOutOfStockException;
import model.KomponenHardware;
import model.StatusTiket;
import model.TiketServis;
import service.BengkelService;
import service.PrologBridge;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * Uji otomatis modul Java sesuai Lampiran 1 LKM M12 (JU-01 s.d. JU-10)
 * beserta uji regresi penyempurnaan Pertemuan 15 (JU-11 s.d. JU-14).
 * Tidak memakai library tambahan (JUnit) agar bisa dijalankan cukup dengan JDK.
 *
 * Uji dijalankan berurutan pada satu objek BengkelService yang sama,
 * karena JU-04 s.d. JU-08 memakai tiket T001 yang statusnya terus berubah.
 *
 * Cara menjalankan (dari folder root repo):
 *   javac -d out -sourcepath java/src java/test/UjiBengkelService.java
 *   java -cp out UjiBengkelService
 */
public class UjiBengkelService {
    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) {
        BengkelService service = new BengkelService();
        service.muatDataAwal();
        LocalDate hariIni = LocalDate.now();

        System.out.println("=== Uji Otomatis Java (JU-01 s.d. JU-14) | Tanggal: " + hariIni + " ===");

        // JU-01 (Positif): buat tiket Budi, mati_total, estimasi 3 hari
        jalankan("JU-01", "Buat tiket baru: Budi, mati_total, 3 hari", () -> {
            int sebelum = service.getPenghitungTiket();
            TiketServis t = service.buatTiket("Budi", "mati_total", 3);
            pastikan(t.getIdTiket().equals("T006"), "ID tiket seharusnya T006, didapat " + t.getIdTiket());
            pastikan(t.getStatus() == StatusTiket.ANTRE, "Status seharusnya ANTRE");
            pastikan(t.getBatasWaktu().equals(hariIni.plusDays(3)), "batasWaktu seharusnya hari ini + 3");
            pastikan(service.getPenghitungTiket() == sebelum + 1, "penghitungTiket seharusnya bertambah 1");
            return "T006 dibuat, status ANTRE, batas " + t.getBatasWaktu() + ", penghitung " + service.getPenghitungTiket();
        });

        // JU-02 (Batas): estimasi 1 hari (minimum sah)
        jalankan("JU-02", "Estimasi = 1 hari diterima", () -> {
            TiketServis t = service.buatTiket("Citra", "overheat", 1);
            pastikan(t.getStatus() == StatusTiket.ANTRE, "Status seharusnya ANTRE");
            pastikan(t.getBatasWaktu().equals(hariIni.plusDays(1)), "batasWaktu seharusnya hari ini + 1");
            return t.getIdTiket() + " dibuat, batas " + t.getBatasWaktu();
        });

        // JU-03 (Batas): estimasi 0 hari ditolak
        jalankan("JU-03", "Estimasi = 0 hari ditolak", () -> {
            int sebelum = service.getPenghitungTiket();
            int jumlahTiketSebelum = service.getSemuaTiket().size();
            String pesan = harusGagal(IllegalArgumentException.class,
                    () -> service.buatTiket("Doni", "mati_total", 0));
            pastikan(pesan.equals("Estimasi hari minimal 1."), "Pesan tidak sesuai: " + pesan);
            pastikan(service.getPenghitungTiket() == sebelum, "penghitungTiket seharusnya tetap");
            pastikan(service.getSemuaTiket().size() == jumlahTiketSebelum, "Tidak boleh ada tiket baru");
            return "Ditolak: \"" + pesan + "\"; penghitung tetap " + sebelum;
        });

        // JU-04 (Positif): T001 DIAGNOSIS -> PERBAIKAN dengan akar debu_menumpuk
        jalankan("JU-04", "T001 DIAGNOSIS -> PERBAIKAN, akar debu_menumpuk", () -> {
            service.ubahStatus("T001", StatusTiket.PERBAIKAN, "debu_menumpuk");
            TiketServis t = service.cariTiket("T001");
            pastikan(t.getStatus() == StatusTiket.PERBAIKAN, "Status seharusnya PERBAIKAN");
            pastikan("debu_menumpuk".equals(t.getAkarKerusakan()), "Akar seharusnya debu_menumpuk");
            return "Status T001 = PERBAIKAN, akar = " + t.getAkarKerusakan();
        });

        // JU-05 (Negatif): T001 PERBAIKAN -> SELESAI ditolak
        jalankan("JU-05", "T001 PERBAIKAN -> SELESAI ditolak", () -> {
            String pesan = harusGagal(InvalidTicketFlowException.class,
                    () -> service.ubahStatus("T001", StatusTiket.SELESAI, null));
            pastikan(pesan.contains("PERBAIKAN") && pesan.contains("SELESAI") && pesan.contains("TESTING"),
                    "Pesan tidak menyebut transisi dan status sah: " + pesan);
            pastikan(service.cariTiket("T001").getStatus() == StatusTiket.PERBAIKAN, "Status harus tetap PERBAIKAN");
            return "InvalidTicketFlowException: \"" + pesan + "\"; status tetap PERBAIKAN";
        });

        // JU-06 (Negatif): pakai SP03 (stok 0) ditolak, data tidak berubah
        jalankan("JU-06", "Pakai SP03 (stok 0) pada T001 ditolak", () -> {
            int riwayatSebelum = service.cariTiket("T001").getKomponenTerpakai().size();
            String pesan = harusGagal(SparepartOutOfStockException.class,
                    () -> service.pakaiSparepart("T001", "SP03", 1));
            pastikan(service.cariSparepart("SP03").getStok() == 0, "Stok SP03 harus tetap 0");
            pastikan(service.cariTiket("T001").getKomponenTerpakai().size() == riwayatSebelum,
                    "Riwayat komponen T001 tidak boleh berubah");
            return "SparepartOutOfStockException: \"" + pesan + "\"; stok SP03 tetap 0, riwayat T001 tetap";
        });

        // JU-07 (Batas): pakai SP02 (stok 1) sebanyak 1 -> stok 0, kritis
        jalankan("JU-07", "Pakai SP02 (stok 1) jumlah 1", () -> {
            service.pakaiSparepart("T001", "SP02", 1);
            KomponenHardware sp02 = service.cariSparepart("SP02");
            pastikan(sp02.getStok() == 0, "Stok SP02 seharusnya 0");
            pastikan(service.cariStokKritis().contains(sp02), "SP02 seharusnya masuk daftar stok kritis");
            return "Stok SP02 = 0 (tidak negatif), tercantum di stok kritis";
        });

        // JU-08 (Batas): SP01 stok 3 (aman) -> 2 (kritis)
        jalankan("JU-08", "SP01 stok 3 tidak kritis, stok 2 kritis", () -> {
            KomponenHardware sp01 = service.cariSparepart("SP01");
            pastikan(sp01.getStok() == 3, "Stok awal SP01 seharusnya 3");
            pastikan(!service.cariStokKritis().contains(sp01), "Saat stok 3, SP01 tidak boleh kritis");
            service.pakaiSparepart("T001", "SP01", 1);
            pastikan(sp01.getStok() == 2, "Stok SP01 seharusnya 2");
            pastikan(service.cariStokKritis().contains(sp01), "Saat stok 2, SP01 harus kritis");
            return "Stok 3: tidak kritis; stok 2: muncul di daftar stok kritis";
        });

        // JU-09 (Batas): masa garansi 30 hari vs 31 hari
        jalankan("JU-09", "isDalamMasaGaransi(): 30 hari vs 31 hari", () -> {
            TiketServis t30 = tiketSelesai("T090", hariIni.minusDays(30));
            TiketServis t31 = tiketSelesai("T091", hariIni.minusDays(31));
            pastikan(t30.isDalamMasaGaransi(hariIni), "30 hari seharusnya true");
            pastikan(!t31.isDalamMasaGaransi(hariIni), "31 hari seharusnya false");
            return "30 hari -> true; 31 hari -> false";
        });

        // JU-10 (Negatif): input menu "abc" dan ID T999
        jalankan("JU-10", "Input menu \"abc\" dan ID T999", () -> {
            String pesan = harusGagal(IllegalArgumentException.class, () -> service.cariTiket("T999"));
            pastikan(pesan.equals("Tiket T999 tidak ditemukan."), "Pesan tidak sesuai: " + pesan);

            String keluaranCli = jalankanCli("abc\n0\n");
            pastikan(keluaranCli.contains("Input harus berupa angka"), "CLI tidak menampilkan peringatan input");
            pastikan(keluaranCli.contains("Program selesai"), "CLI seharusnya kembali ke menu lalu bisa keluar normal");
            String baris = keluaranCli.lines()
                    .filter(l -> l.contains("Input harus berupa angka"))
                    .findFirst().orElse("").replaceAll("Pilih menu \\(\\d+-\\d+\\): ", "").trim();
            return "\"" + baris + "\" dan \"" + pesan + "\"; aplikasi kembali ke menu";
        });

        // JU-11 (Regresi F01 - Negatif): akar salah ketik ditolak saat menuju PERBAIKAN
        jalankan("JU-11", "Menolak akar salah ketik (tumpahan_cairann / asal_ketik)", () -> {
            service.ubahStatus("T006", StatusTiket.DIAGNOSIS);
            String pesan = harusGagal(IllegalArgumentException.class,
                    () -> service.ubahStatus("T006", StatusTiket.PERBAIKAN, "tumpahan_cairann"));
            pastikan(pesan.contains("tidak terdaftar"), "Pesan seharusnya menolak akar tidak terdaftar: " + pesan);
            pastikan(service.cariTiket("T006").getStatus() == StatusTiket.DIAGNOSIS,
                    "Status T006 harus tetap DIAGNOSIS");
            pastikan(service.cariTiket("T006").getAkarKerusakan() == null,
                    "Akar kerusakan T006 harus tetap null");
            return "Salah ketik ditolak: \"" + pesan + "\"; status tetap DIAGNOSIS";
        });

        // JU-12 (Regresi F01 - Fallback Offline): validasi akar tetap berjalan tanpa PrologBridge
        jalankan("JU-12", "Validasi akar fallback saat SWI-Prolog tidak tersedia", () -> {
            BengkelService offline = new BengkelService(null);
            offline.muatDataAwal();
            String pesan = harusGagal(IllegalArgumentException.class,
                    () -> offline.ubahStatus("T001", StatusTiket.PERBAIKAN, "asal_ketik"));
            pastikan(pesan.contains("tidak terdaftar"), "Fallback harus menolak asal_ketik");
            offline.ubahStatus("T001", StatusTiket.PERBAIKAN, "debu_menumpuk");
            pastikan(offline.cariTiket("T001").getStatus() == StatusTiket.PERBAIKAN,
                    "Akar sah debu_menumpuk harus tetap diterima");
            return "Fallback offline menolak asal_ketik dan menerima debu_menumpuk";
        });

        // JU-13 (Fitur Baru F03): restock sparepart dan penjagaan integritas stok
        jalankan("JU-13", "Restock sparepart SP03 (stok 0 -> 3) & tolak jumlah <= 0", () -> {
            KomponenHardware sp03 = service.restockSparepart("SP03", 3);
            pastikan(sp03.getStok() == 3, "Stok SP03 seharusnya menjadi 3");
            pastikan(!service.cariStokKritis().contains(sp03), "SP03 seharusnya keluar dari daftar stok kritis");
            harusGagal(IllegalArgumentException.class, () -> service.restockSparepart("SP03", 0));
            pastikan(sp03.getStok() == 3, "Stok SP03 harus tetap 3 setelah gagal restock 0");
            return "Stok SP03 0 -> 3 (keluar dari stok kritis); restock 0 ditolak";
        });

        // JU-14 (Fitur Baru F03 & Refactoring F04): tandai segel rusak mengubah hasil garansi Prolog
        jalankan("JU-14", "Tandai segel T003 rusak & verifikasi cek_layak_garansi/3", () -> {
            PrologBridge bridge = new PrologBridge();
            TiketServis t003 = service.cariTiket("T003");
            pastikan(t003.isSegelUtuh(), "Segel awal T003 seharusnya utuh");

            // Menolak tiket yang belum SELESAI
            harusGagal(IllegalStateException.class, () -> service.tandaiSegelRusak("T001"));

            boolean hasilPrologSebelum = true;
            boolean prologAktif = true;
            try {
                hasilPrologSebelum = bridge.cekKelayakanGaransi(t003, hariIni);
            } catch (IllegalStateException e) {
                prologAktif = false;
            }
            if (prologAktif) {
                pastikan(hasilPrologSebelum, "Sebelum segel rusak, T003 harus layak garansi");
            }

            service.tandaiSegelRusak("T003");
            pastikan(!t003.isSegelUtuh(), "Segel T003 seharusnya berubah menjadi rusak");
            harusGagal(IllegalStateException.class, () -> service.tandaiSegelRusak("T003"));

            if (prologAktif) {
                boolean hasilPrologSesudah = bridge.cekKelayakanGaransi(t003, hariIni);
                pastikan(!hasilPrologSesudah, "Sesudah segel rusak, T003 harus ditolak garansi oleh Prolog");
                return "T003 layak (true) -> segel ditandai rusak -> ditolak Prolog (false)";
            }
            return "Segel T003 berhasil ditandai rusak (SWI-Prolog tidak aktif di mesin ini)";
        });

        System.out.println();
        System.out.printf("Hasil: %d lulus, %d gagal dari %d uji.%n", lulus, gagal, lulus + gagal);
        if (gagal > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------- helper

    @FunctionalInterface
    private interface Uji {
        String jalankan() throws Exception;
    }

    @FunctionalInterface
    private interface Aksi {
        void jalankan() throws Exception;
    }

    private static void jalankan(String id, String nama, Uji uji) {
        try {
            String hasil = uji.jalankan();
            lulus++;
            System.out.printf("[LULUS] %s - %s%n        -> %s%n", id, nama, hasil);
        } catch (Throwable e) {
            gagal++;
            System.out.printf("[GAGAL] %s - %s%n        -> %s%n", id, nama, e.getMessage());
        }
    }

    private static void pastikan(boolean kondisi, String pesanGagal) {
        if (!kondisi) {
            throw new AssertionError(pesanGagal);
        }
    }

    private static String harusGagal(Class<? extends Exception> jenis, Aksi aksi) {
        try {
            aksi.jalankan();
        } catch (Exception e) {
            if (jenis.isInstance(e)) {
                return e.getMessage();
            }
            throw new AssertionError("Exception yang muncul " + e.getClass().getSimpleName()
                    + ", seharusnya " + jenis.getSimpleName());
        }
        throw new AssertionError("Seharusnya melempar " + jenis.getSimpleName() + ", tetapi berhasil.");
    }

    private static TiketServis tiketSelesai(String id, LocalDate tanggalSelesai) {
        return TiketServis.buatDataSeed(
                id, "Uji Garansi", "mati_total", "debu_menumpuk",
                StatusTiket.SELESAI,
                tanggalSelesai.minusDays(3), tanggalSelesai, tanggalSelesai, true);
    }

    /** Menjalankan Main dengan input tiruan, lalu mengembalikan seluruh keluaran konsol. */
    private static String jalankanCli(String input) {
        InputStream inAsli = System.in;
        PrintStream outAsli = System.out;
        ByteArrayOutputStream tampungan = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(tampungan, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(inAsli);
            System.setOut(outAsli);
        }
        return tampungan.toString(StandardCharsets.UTF_8);
    }
}
