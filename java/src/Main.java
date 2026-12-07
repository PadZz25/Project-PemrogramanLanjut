import exception.InvalidTicketFlowException;
import exception.SparepartOutOfStockException;
import model.KomponenHardware;
import model.StatusTiket;
import model.TiketServis;
import model.WarrantyEligible;
import service.BengkelService;
import service.PrologBridge;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Entry point dan antarmuka Console/CLI Sistem Manajemen Antrean Servis Laptop.
 * Menu 1-6 menjalankan fitur inti Java (J1-J4 sesuai LKM M12), sedangkan
 * Menu 7-8 mengintegrasikan penalaran SWI-Prolog secara langsung via PrologBridge.
 */
public class Main {
    private static final int MENU_MIN = 0;
    private static final int MENU_MAX = 10;

    private final Scanner scanner;
    private final BengkelService service;
    private final PrologBridge prologBridge;

    public Main(Scanner scanner, BengkelService service, PrologBridge prologBridge) {
        this.scanner = scanner;
        this.service = service;
        this.prologBridge = prologBridge;
    }

    public static void main(String[] args) {
        PrologBridge prologBridge = new PrologBridge();
        BengkelService service = new BengkelService(prologBridge);
        service.muatDataAwal();

        try (Scanner scanner = new Scanner(System.in)) {
            Main app = new Main(scanner, service, prologBridge);
            app.jalankan();
        }
    }

    private void jalankan() {
        System.out.println("Data awal berhasil dimuat (T001-T005, SP01-SP04).");

        boolean berjalan = true;
        while (berjalan) {
            tampilkanMenu();
            if (!scanner.hasNextLine()) {
                break;
            }
            int pilihan = bacaPilihanAngka();
            if (pilihan == -1) {
                continue;
            }

            try {
                switch (pilihan) {
                    case 1 -> handleBuatTiket();
                    case 2 -> handleLihatDaftarTiket();
                    case 3 -> handleUbahStatus();
                    case 4 -> handlePakaiSparepart();
                    case 5 -> handleLihatStok();
                    case 6 -> handleLaporanOperasional();
                    case 7 -> handleDiagnosisProlog();
                    case 8 -> handleCekGaransiProlog();
                    case 9 -> handleRestockSparepart();
                    case 10 -> handleTandaiSegelRusak();
                    case 0 -> {
                        System.out.println("Terima kasih. Program selesai.");
                        berjalan = false;
                    }
                    default -> System.out.printf("Input harus berupa angka %d-%d.%n", MENU_MIN, MENU_MAX);
                }
            } catch (InvalidTicketFlowException | SparepartOutOfStockException e) {
                System.out.println("GAGAL: " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("PERINGATAN: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("TERJADI KESALAHAN: " + e.getMessage());
            }
        }
    }

    private void tampilkanMenu() {
        System.out.println();
        System.out.println("=========================================================");
        System.out.println("  SISTEM MANAJEMEN ANTREAN SERVIS LAPTOP (JAVA + PROLOG)");
        System.out.println("=========================================================");
        System.out.println("1. Buat tiket servis baru");
        System.out.println("2. Lihat daftar tiket");
        System.out.println("3. Perbarui status tiket");
        System.out.println("4. Pakai sparepart pada tiket");
        System.out.println("5. Lihat stok sparepart");
        System.out.println("6. Laporan overdue & stok kritis");
        System.out.println("7. Diagnosis akar kerusakan via Prolog");
        System.out.println("8. Cek kelayakan klaim garansi via Prolog");
        System.out.println("9. Restock stok sparepart");
        System.out.println("10. Tandai segel garansi tiket rusak");
        System.out.println("0. Keluar");
        System.out.printf("Pilih menu (%d-%d): ", MENU_MIN, MENU_MAX);
    }

    /**
     * Membaca pilihan menu berupa angka dan menangkap NumberFormatException
     * agar aplikasi tidak berhenti paksa ketika pengguna memasukkan teks.
     */
    private int bacaPilihanAngka() {
        String input = scanner.nextLine().trim();
        try {
            int angka = Integer.parseInt(input);
            if (angka < MENU_MIN || angka > MENU_MAX) {
                System.out.printf("Input harus berupa angka %d-%d.%n", MENU_MIN, MENU_MAX);
                return -1;
            }
            return angka;
        } catch (NumberFormatException e) {
            System.out.printf("Input harus berupa angka %d-%d.%n", MENU_MIN, MENU_MAX);
            return -1;
        }
    }

    private int bacaBilanganBulat(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Input harus berupa angka bulat yang valid.");
        }
    }

    private void handleBuatTiket() {
        System.out.println("\n--- Buat Tiket Servis Baru ---");
        System.out.print("Nama pelanggan: ");
        String nama = scanner.nextLine();

        System.out.print("Kode gejala (mati_total / overheat): ");
        String gejala = scanner.nextLine();

        int estimasi = bacaBilanganBulat("Estimasi hari pengerjaan (>= 1): ");

        TiketServis tiket = service.buatTiket(nama, gejala, estimasi);
        System.out.printf(
                "BERHASIL: Tiket %s dibuat untuk %s (gejala: %s, status: %s, batas: %s).%n",
                tiket.getIdTiket(),
                tiket.getNamaPelanggan(),
                tiket.getGejala(),
                tiket.getStatus(),
                tiket.getBatasWaktu());
    }

    private void handleLihatDaftarTiket() {
        System.out.println("\n--- Daftar Tiket Servis ---");
        List<TiketServis> daftar = service.getSemuaTiket();
        if (daftar.isEmpty()) {
            System.out.println("(Belum ada tiket servis.)");
            return;
        }
        LocalDate hariIni = LocalDate.now();
        for (TiketServis t : daftar) {
            String infoTambahan = "";
            if (t.isOverdue(hariIni)) {
                infoTambahan = " [OVERDUE " + t.hitungHariTerlambat(hariIni) + " hari]";
            } else if (t.getStatus() == StatusTiket.SELESAI) {
                String statusGaransi;
                if (!t.isDalamMasaGaransi(hariIni)) {
                    statusGaransi = "Masa Garansi Habis";
                } else if (!t.isSegelUtuh()) {
                    statusGaransi = "Garansi Gugur (segel rusak)";
                } else {
                    statusGaransi = "Masa Garansi Aktif";
                }
                infoTambahan = " [" + statusGaransi + ", Segel: " + (t.isSegelUtuh() ? "utuh" : "rusak") + "]";
            }
            System.out.println("- " + t + infoTambahan);
        }
    }

    private void handleUbahStatus() throws InvalidTicketFlowException {
        System.out.println("\n--- Perbarui Status Tiket ---");
        System.out.print("ID tiket (mis. T001): ");
        String idTiket = scanner.nextLine();

        TiketServis tiket = service.cariTiket(idTiket);
        StatusTiket statusLama = tiket.getStatus();
        StatusTiket rekomendasi = statusLama.berikutnya();
        System.out.printf(
                "Tiket %s saat ini: %s (status berikutnya yang sah: %s).%n",
                tiket.getIdTiket(),
                statusLama,
                rekomendasi == null ? "TIDAK ADA - sudah SELESAI" : rekomendasi);

        System.out.print("Status tujuan (ANTRE/DIAGNOSIS/PERBAIKAN/TESTING/SELESAI): ");
        String inputStatus = scanner.nextLine().trim().toUpperCase();
        StatusTiket tujuan;
        try {
            tujuan = StatusTiket.valueOf(inputStatus);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Status '" + inputStatus + "' tidak dikenal. Pilihan: ANTRE, DIAGNOSIS, PERBAIKAN, TESTING, SELESAI.");
        }

        String akarKerusakan = null;
        if (tujuan == StatusTiket.PERBAIKAN && statusLama.bolehMenujuKe(tujuan)) {
            tampilkanChecklistPrologOpsional(tiket.getGejala());
            System.out.print("Kode akar kerusakan hasil diagnosis Prolog: ");
            akarKerusakan = scanner.nextLine();
        }

        service.ubahStatus(tiket.getIdTiket(), tujuan, akarKerusakan);
        System.out.printf("BERHASIL: Status %s: %s -> %s.%n", tiket.getIdTiket(), statusLama, tujuan);
        if (tujuan == StatusTiket.PERBAIKAN) {
            System.out.println("Akar kerusakan tercatat: " + tiket.getAkarKerusakan());
        } else if (tujuan == StatusTiket.SELESAI) {
            System.out.println("Tanggal selesai tercatat: " + tiket.getTanggalSelesai());
        }
    }

    private void tampilkanChecklistPrologOpsional(String gejala) {
        List<String> akarList = service.daftarAkarSahUntukGejala(gejala);
        if (!akarList.isEmpty()) {
            System.out.println("Pilihan akar kerusakan yang sah untuk '" + gejala + "': "
                    + String.join(", ", akarList));
        }
    }

    private void handlePakaiSparepart() throws SparepartOutOfStockException {
        System.out.println("\n--- Pakai Sparepart pada Tiket ---");
        System.out.print("ID tiket (harus berstatus PERBAIKAN): ");
        String idTiket = scanner.nextLine();

        System.out.print("Kode sparepart (mis. SP01): ");
        String kode = scanner.nextLine();

        int jumlah = bacaBilanganBulat("Jumlah dipakai (>= 1): ");

        service.pakaiSparepart(idTiket, kode, jumlah);

        TiketServis tiket = service.cariTiket(idTiket);
        KomponenHardware komponen = service.cariSparepart(kode);
        String labelKritis = komponen.isStokKritis() ? " [KRITIS]" : "";
        double biayaTransaksi = komponen.hitungBiayaPasang() * jumlah;

        System.out.printf(
                "BERHASIL: %s (%s) x%d dipasang pada %s. Sisa stok: %d%s. Biaya pasang: Rp%,.0f.%n",
                komponen.getKode(),
                komponen.getNama(),
                jumlah,
                tiket.getIdTiket(),
                komponen.getStok(),
                labelKritis,
                biayaTransaksi);
    }

    private void handleLihatStok() {
        System.out.println("\n--- Daftar Stok Sparepart ---");
        List<KomponenHardware> inventori = service.getSemuaInventori();
        if (inventori.isEmpty()) {
            System.out.println("(Inventori kosong.)");
            return;
        }
        for (KomponenHardware k : inventori) {
            System.out.println("- " + k);
        }
    }

    private void handleLaporanOperasional() {
        LocalDate hariIni = LocalDate.now();
        System.out.println("\n--- Laporan Pemantauan Operasional | Tanggal: " + hariIni + " ---");

        // 1. Tiket overdue
        List<TiketServis> overdue = service.cariTiketOverdue(hariIni);
        System.out.println("1) Tiket Overdue (aktif melewati batas waktu):");
        if (overdue.isEmpty()) {
            System.out.println("   (Tidak ada tiket overdue.)");
        } else {
            for (TiketServis t : overdue) {
                System.out.printf(
                        "   - %s (%s | %s) -> terlambat %d hari (batas: %s)%n",
                        t.getIdTiket(),
                        t.getNamaPelanggan(),
                        t.getStatus(),
                        t.hitungHariTerlambat(hariIni),
                        t.getBatasWaktu());
            }
        }

        // 2. Sparepart stok kritis (<= 2)
        List<KomponenHardware> kritis = service.cariStokKritis();
        System.out.println("2) Sparepart Stok Kritis (stok <= " + KomponenHardware.BATAS_STOK_KRITIS + "):");
        if (kritis.isEmpty()) {
            System.out.println("   (Semua stok aman.)");
        } else {
            for (KomponenHardware k : kritis) {
                System.out.printf(
                        "   - %s (%s) -> sisa stok: %d | %s%n",
                        k.getKode(), k.getNama(), k.getStok(), k.getRingkasanSpesifikasi());
            }
        }

        // 3. Rekap jumlah tiket per status
        Map<StatusTiket, Long> rekap = service.hitungTiketPerStatus();
        System.out.println("3) Jumlah Tiket per Status:");
        for (StatusTiket st : StatusTiket.values()) {
            long jumlah = rekap.getOrDefault(st, 0L);
            System.out.printf("   - %-10s: %d tiket%n", st, jumlah);
        }
    }

    private void handleDiagnosisProlog() {
        System.out.println("\n--- Diagnosis Akar Kerusakan via SWI-Prolog ---");
        System.out.print("Masukkan ID tiket (mis. T001) atau langsung kode gejala (mati_total/overheat): ");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            throw new IllegalArgumentException("Input ID tiket atau gejala tidak boleh kosong.");
        }

        String gejala;
        if (input.toUpperCase().matches("^T\\d+$")) {
            TiketServis tiket = service.cariTiket(input);
            gejala = tiket.getGejala();
            System.out.printf("Tiket %s (%s) memiliki gejala: %s%n",
                    tiket.getIdTiket(), tiket.getNamaPelanggan(), gejala);
        } else {
            gejala = input.toLowerCase();
        }

        List<String> daftarAkar = prologBridge.diagnosisAkar(gejala);
        if (daftarAkar.isEmpty()) {
            System.out.println("Tidak ditemukan akar kerusakan pada knowledge base untuk gejala '" + gejala + "'.");
            return;
        }

        System.out.println("Checklist kemungkinan akar kerusakan (rekursi + backtracking Prolog):");
        for (int i = 0; i < daftarAkar.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, daftarAkar.get(i));
        }

        System.out.printf(
                "Pilih nomor (1-%d) atau ketik nama akar untuk cek rekomendasi sparepart (kosongkan jika batal): ",
                daftarAkar.size());
        String inputAkar = scanner.nextLine().trim();
        if (inputAkar.isEmpty()) {
            return;
        }

        String akarDipilih;
        if (inputAkar.matches("^\\d+$")) {
            int pilihanAkar;
            try {
                pilihanAkar = Integer.parseInt(inputAkar);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Nomor pilihan akar harus antara 1 sampai " + daftarAkar.size() + ".");
            }
            if (pilihanAkar < 1 || pilihanAkar > daftarAkar.size()) {
                throw new IllegalArgumentException(
                        "Nomor pilihan akar harus antara 1 sampai " + daftarAkar.size() + ".");
            }
            akarDipilih = daftarAkar.get(pilihanAkar - 1);
        } else {
            akarDipilih = inputAkar.toLowerCase();
        }

        Map<String, String> rekomendasi = prologBridge.rekomendasiSparepart(akarDipilih);
        if (rekomendasi.isEmpty()) {
            System.out.println("Tidak ada sparepart pengganti standar untuk akar '" + akarDipilih + "' (perlu pemeriksaan/perbaikan fisik langsung oleh teknisi).");
            return;
        }

        System.out.println("Rekomendasi sparepart terkait '" + akarDipilih + "' (sinkron dengan inventori Java):");
        for (Map.Entry<String, String> entry : rekomendasi.entrySet()) {
            String gangguan = entry.getKey();
            String kodeSp = entry.getValue();
            try {
                KomponenHardware k = service.cariSparepart(kodeSp);
                System.out.printf("  - Gangguan %-18s -> %s (%s) | Stok: %d%s%n",
                        gangguan, k.getKode(), k.getNama(), k.getStok(),
                        k.isStokKritis() ? " [KRITIS]" : "");
            } catch (IllegalArgumentException e) {
                System.out.printf("  - Gangguan %-18s -> %s (belum ada di inventori Java)%n", gangguan, kodeSp);
            }
        }
    }

    private void handleCekGaransiProlog() {
        System.out.println("\n--- Cek Kelayakan Klaim Garansi via SWI-Prolog ---");
        System.out.print("ID tiket yang sudah SELESAI (mis. T003, T004, T005): ");
        String idTiket = scanner.nextLine();

        TiketServis tiket = service.cariTiket(idTiket);
        LocalDate hariIni = LocalDate.now();
        boolean layakProlog = prologBridge.cekKelayakanGaransi(tiket, hariIni);
        long selisihHari = tiket.hitungHariSejakMulaiGaransi(hariIni);

        System.out.println("Ringkasan Audit Garansi " + tiket.getIdTiket() + ":");
        System.out.println("  - Akar kerusakan     : " + tiket.getAkarKerusakan());
        System.out.println("  - Tanggal selesai    : " + tiket.getTanggalSelesai() + " (" + selisihHari + " hari lalu)");
        System.out.println("  - Masa garansi Java  : " + (tiket.isDalamMasaGaransi(hariIni)
                ? "MASIH BERLAKU (<= " + WarrantyEligible.BATAS_GARANSI_HARI + " hari)"
                : "HABIS (> " + WarrantyEligible.BATAS_GARANSI_HARI + " hari)"));
        System.out.println("  - Kondisi segel      : " + (tiket.isSegelUtuh() ? "utuh" : "rusak"));
        System.out.println("  - Keputusan Prolog   : " + (layakProlog ? "LAYAK GARANSI (true)" : "TIDAK LAYAK GARANSI (false)"));
    }

    private void handleRestockSparepart() {
        System.out.println("\n--- Restock Stok Sparepart ---");
        System.out.print("Kode sparepart (mis. SP03): ");
        String kode = scanner.nextLine();

        int jumlahTambah = bacaBilanganBulat("Jumlah penambahan stok (>= 1): ");

        KomponenHardware komponen = service.restockSparepart(kode, jumlahTambah);
        String labelKritis = komponen.isStokKritis() ? " [KRITIS]" : "";
        System.out.printf(
                "BERHASIL: Stok %s (%s) ditambah %d unit. Stok sekarang: %d%s.%n",
                komponen.getKode(),
                komponen.getNama(),
                jumlahTambah,
                komponen.getStok(),
                labelKritis);
    }

    private void handleTandaiSegelRusak() {
        System.out.println("\n--- Tandai Segel Garansi Tiket Rusak ---");
        System.out.print("ID tiket yang sudah SELESAI (mis. T003): ");
        String idTiket = scanner.nextLine();

        TiketServis tiket = service.tandaiSegelRusak(idTiket);
        System.out.printf(
                "BERHASIL: Segel garansi pada tiket %s (%s) ditandai RUSAK.%n",
                tiket.getIdTiket(),
                tiket.getNamaPelanggan());
    }
}
