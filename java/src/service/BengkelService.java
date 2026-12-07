package service;

import exception.InvalidTicketFlowException;
import exception.SparepartOutOfStockException;
import model.KomponenHardware;
import model.KomponenKelistrikan;
import model.KomponenPendingin;
import model.KomponenPenyimpanan;
import model.StatusTiket;
import model.TiketServis;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Pusat logika bisnis aplikasi Manajemen Antrean Servis Laptop.
 * Mengelola tiket servis, inventori sparepart, validasi aturan bisnis (J1-J3),
 * serta analitik operasional berbasis Stream API & Lambda (J4).
 */
public class BengkelService {
    public static final Set<String> GEJALA_VALID = Set.of("mati_total", "overheat");
    public static final Pattern FORMAT_ATOM_PROLOG = Pattern.compile("^[a-z][a-z0-9_]*$");
    public static final Map<String, List<String>> AKAR_FALLBACK_PER_GEJALA = Map.of(
            "mati_total", List.of("adaptor_putus", "lonjakan_listrik", "debu_menumpuk", "tumpahan_cairan"),
            "overheat", List.of("debu_menumpuk"));

    private final Map<String, TiketServis> daftarTiket = new LinkedHashMap<>();
    private final Map<String, KomponenHardware> inventori = new LinkedHashMap<>();
    private final PrologBridge prologBridge;
    private int penghitungTiket = 0;

    public BengkelService() {
        this(new PrologBridge());
    }

    public BengkelService(PrologBridge prologBridge) {
        this.prologBridge = prologBridge;
    }

    /**
     * Memuat data awal (seed) sparepart SP01-SP04 dan tiket T001-T005
     * dengan tanggal relatif terhadap hari ini agar skenario overdue dan garansi
     * selalu konsisten kapan pun program dijalankan.
     */
    public void muatDataAwal() {
        daftarTiket.clear();
        inventori.clear();
        penghitungTiket = 0;

        LocalDate hariIni = LocalDate.now();

        // Seed inventori SP01-SP04 (SP01: Rp150.000 + jasa Rp75.000 = Rp225.000)
        simpanSparepart(new KomponenKelistrikan("SP01", "IC Power", 3, 150_000, 19.0));
        simpanSparepart(new KomponenPendingin("SP02", "Kipas", 1, 85_000, 3500));
        simpanSparepart(new KomponenKelistrikan("SP03", "Adaptor 65W", 0, 200_000, 19.5));
        simpanSparepart(new KomponenPenyimpanan("SP04", "SSD 512GB", 5, 450_000, 512));

        // Seed tiket T001-T005 (selaras dengan fakta Prolog t001, t003, t004, t005)
        simpanTiketSeed(TiketServis.buatDataSeed(
                "T001", "Andi", "mati_total", null,
                StatusTiket.DIAGNOSIS,
                hariIni.minusDays(1), hariIni.plusDays(2), null, true));

        simpanTiketSeed(TiketServis.buatDataSeed(
                "T002", "Rina", "overheat", "debu_menumpuk",
                StatusTiket.PERBAIKAN,
                hariIni.minusDays(5), hariIni.minusDays(2), null, true));

        simpanTiketSeed(TiketServis.buatDataSeed(
                "T003", "Dedi", "mati_total", "debu_menumpuk",
                StatusTiket.SELESAI,
                hariIni.minusDays(15), hariIni.minusDays(11), hariIni.minusDays(12), true));

        simpanTiketSeed(TiketServis.buatDataSeed(
                "T004", "Siti", "mati_total", "tumpahan_cairan",
                StatusTiket.SELESAI,
                hariIni.minusDays(23), hariIni.minusDays(19), hariIni.minusDays(20), true));

        simpanTiketSeed(TiketServis.buatDataSeed(
                "T005", "Hendra", "mati_total", "lonjakan_listrik",
                StatusTiket.SELESAI,
                hariIni.minusDays(48), hariIni.minusDays(44), hariIni.minusDays(45), true));

        penghitungTiket = 5;
    }

    private void simpanSparepart(KomponenHardware komponen) {
        inventori.put(komponen.getKode(), komponen);
    }

    private void simpanTiketSeed(TiketServis tiket) {
        daftarTiket.put(tiket.getIdTiket(), tiket);
    }

    /**
     * Fitur J1: Membuat tiket servis baru dengan ID berurutan (T006 dst.),
     * status awal ANTRE, dan batas waktu = hari ini + estimasiHari.
     * Penghitung tiket hanya bertambah apabila seluruh validasi lolos.
     */
    public TiketServis buatTiket(String namaPelanggan, String gejala, int estimasiHari) {
        if (namaPelanggan == null || namaPelanggan.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong.");
        }
        if (gejala == null || gejala.isBlank()) {
            throw new IllegalArgumentException("Kode gejala tidak boleh kosong.");
        }
        String gejalaNormal = gejala.trim().toLowerCase();
        if (!GEJALA_VALID.contains(gejalaNormal)) {
            throw new IllegalArgumentException(
                    "Kode gejala tidak terdaftar: '" + gejalaNormal
                            + "'. Gejala yang diterima: mati_total, overheat.");
        }
        if (estimasiHari <= 0) {
            throw new IllegalArgumentException("Estimasi hari minimal 1.");
        }

        int nomorBerikutnya = penghitungTiket + 1;
        String idBaru = String.format("T%03d", nomorBerikutnya);
        LocalDate hariIni = LocalDate.now();
        TiketServis tiketBaru = new TiketServis(
                idBaru,
                namaPelanggan.trim(),
                gejalaNormal,
                hariIni,
                hariIni.plusDays(estimasiHari));

        penghitungTiket = nomorBerikutnya;
        daftarTiket.put(idBaru, tiketBaru);
        return tiketBaru;
    }

    /**
     * Fitur J2 (overload sesuai UML): Memperbarui status tiket tanpa akar kerusakan.
     * Akan ditolak apabila status tujuan adalah PERBAIKAN karena akar kerusakan wajib diisi.
     */
    public void ubahStatus(String idTiket, StatusTiket tujuan) throws InvalidTicketFlowException {
        ubahStatus(idTiket, tujuan, null);
    }

    /**
     * Fitur J2: Memperbarui status tiket secara atomik (validasi seluruh syarat dahulu
     * sebelum melakukan mutasi state agar tidak terjadi partial update).
     */
    public void ubahStatus(String idTiket, StatusTiket tujuan, String akarKerusakan)
            throws InvalidTicketFlowException {
        if (tujuan == null) {
            throw new IllegalArgumentException("Status tujuan tidak boleh kosong.");
        }

        TiketServis tiket = cariAtauGagal(daftarTiket, idTiket, "Tiket");

        // 1. Validasi transisi alur terlebih dahulu sebelum mutasi apa pun
        if (!tiket.getStatus().bolehMenujuKe(tujuan)) {
            throw new InvalidTicketFlowException(tiket.getStatus(), tujuan);
        }

        // 2. Wajib isi akar kerusakan yang terdaftar untuk gejala tiket saat berpindah ke PERBAIKAN
        String akarNormal = null;
        if (tujuan == StatusTiket.PERBAIKAN) {
            if (akarKerusakan == null || akarKerusakan.isBlank()) {
                throw new IllegalArgumentException(
                        "Kode akar kerusakan hasil diagnosis wajib diisi saat menuju status PERBAIKAN.");
            }
            akarNormal = akarKerusakan.trim().toLowerCase();
            if (!FORMAT_ATOM_PROLOG.matcher(akarNormal).matches()) {
                throw new IllegalArgumentException(
                        "Format kode akar kerusakan tidak valid: '" + akarKerusakan.trim()
                                + "'. Gunakan format snake_case huruf kecil tanpa spasi.");
            }
            List<String> akarSah = daftarAkarSahUntukGejala(tiket.getGejala());
            if (!akarSah.isEmpty() && !akarSah.contains(akarNormal)) {
                throw new IllegalArgumentException(
                        "Kode akar kerusakan '" + akarNormal + "' tidak terdaftar untuk gejala '"
                                + tiket.getGejala() + "'. Pilihan yang sah: " + String.join(", ", akarSah) + ".");
            }
        }

        // 3. Semua validasi lolos -> baru lakukan mutasi state
        if (tujuan == StatusTiket.PERBAIKAN) {
            tiket.catatAkarKerusakan(akarNormal);
        }
        tiket.majukanStatus(tujuan);
    }

    /**
     * Mengambil daftar akar kerusakan yang sah untuk suatu gejala dari knowledge base Prolog
     * melalui {@code diagnosis_akar/2}, atau memakai daftar fallback yang sinkron bila
     * SWI-Prolog sedang tidak tersedia di lingkungan eksekusi.
     */
    public List<String> daftarAkarSahUntukGejala(String gejala) {
        if (gejala == null || gejala.isBlank()) {
            return List.of();
        }
        String gejalaNormal = gejala.trim().toLowerCase();
        if (prologBridge != null) {
            try {
                List<String> dariProlog = prologBridge.diagnosisAkar(gejalaNormal);
                if (!dariProlog.isEmpty()) {
                    return dariProlog;
                }
            } catch (IllegalStateException ignored) {
                // Fallback ke daftar akar sinkron di Java saat SWI-Prolog tidak tersedia
            }
        }
        return AKAR_FALLBACK_PER_GEJALA.getOrDefault(gejalaNormal, List.of());
    }

    /**
     * Fitur J3: Memakai sparepart pada tiket berstatus PERBAIKAN.
     * Menjamin integritas data: bila validasi gagal atau stok tidak cukup,
     * stok sparepart maupun riwayat komponen tiket tidak berubah sama sekali.
     */
    public void pakaiSparepart(String idTiket, String kodeSparepart, int jumlah)
            throws SparepartOutOfStockException {
        TiketServis tiket = cariAtauGagal(daftarTiket, idTiket, "Tiket");

        if (tiket.getStatus() != StatusTiket.PERBAIKAN) {
            throw new IllegalStateException(String.format(
                    "Sparepart hanya dapat dipakai pada tiket berstatus PERBAIKAN (status %s saat ini: %s).",
                    tiket.getIdTiket(), tiket.getStatus()));
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah sparepart minimal 1.");
        }

        KomponenHardware komponen = cariAtauGagal(inventori, kodeSparepart, "Sparepart");

        // Kurangi stok lebih dulu; bila melempar SparepartOutOfStockException,
        // stok tetap utuh dan riwayat komponen tiket tidak disentuh.
        komponen.kurangiStok(jumlah);
        tiket.tambahKomponen(komponen, jumlah);
    }

    /**
     * Fitur tambahan M15 (F03): Menambah kembali stok sparepart (restock).
     */
    public KomponenHardware restockSparepart(String kodeSparepart, int jumlahTambah) {
        KomponenHardware komponen = cariAtauGagal(inventori, kodeSparepart, "Sparepart");
        komponen.tambahStok(jumlahTambah);
        return komponen;
    }

    /**
     * Fitur tambahan M15 (F03): Menandai segel garansi pada tiket yang sudah SELESAI sebagai rusak.
     */
    public TiketServis tandaiSegelRusak(String idTiket) {
        TiketServis tiket = cariAtauGagal(daftarTiket, idTiket, "Tiket");
        tiket.rusakkanSegel();
        return tiket;
    }

    /**
     * Fitur J4 (Stream API 1): Mencari seluruh tiket aktif (belum SELESAI)
     * yang melewati batas waktu, diurutkan dari yang paling lama terlambat.
     */
    public List<TiketServis> cariTiketOverdue(LocalDate hariIni) {
        Objects.requireNonNull(hariIni, "Tanggal acuan tidak boleh null.");
        return daftarTiket.values().stream()
                .filter(TiketServis::isAktif)
                .filter(t -> t.getBatasWaktu().isBefore(hariIni))
                .sorted(Comparator.comparing(TiketServis::getBatasWaktu))
                .toList();
    }

    /**
     * Fitur J4 (Stream API 2): Mencari sparepart dengan stok kritis (<= 2),
     * diurutkan dari stok paling sedikit lalu kode sparepart.
     */
    public List<KomponenHardware> cariStokKritis() {
        return inventori.values().stream()
                .filter(k -> k.getStok() <= KomponenHardware.BATAS_STOK_KRITIS)
                .sorted(Comparator.comparingInt(KomponenHardware::getStok)
                        .thenComparing(KomponenHardware::getKode))
                .toList();
    }

    /**
     * Fitur J4 (Stream API pelengkap): Menghitung jumlah tiket per status
     * menggunakan Collectors.groupingBy dan Collectors.counting.
     */
    public Map<StatusTiket, Long> hitungTiketPerStatus() {
        Map<StatusTiket, Long> rekap = daftarTiket.values().stream()
                .collect(Collectors.groupingBy(
                        TiketServis::getStatus,
                        () -> new EnumMap<>(StatusTiket.class),
                        Collectors.counting()));
        return Collections.unmodifiableMap(rekap);
    }

    /**
     * Method generik pencarian data sesuai kontrak UML.
     */
    private <T> T cariAtauGagal(Map<String, T> data, String id) {
        return cariAtauGagal(data, id, "Data");
    }

    /**
     * Helper generik dengan label entitas agar pesan error spesifik
     * (mis. "Tiket T999 tidak ditemukan." sesuai JU-10).
     */
    private <T> T cariAtauGagal(Map<String, T> data, String id, String labelEntitas) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(labelEntitas + " ID tidak boleh kosong.");
        }
        String key = id.trim().toUpperCase();
        T hasil = data.get(key);
        if (hasil == null) {
            throw new IllegalArgumentException(labelEntitas + " " + key + " tidak ditemukan.");
        }
        return hasil;
    }

    /**
     * Mencari satu tiket berdasarkan ID (aman terhadap spasi & huruf kecil).
     */
    public TiketServis cariTiket(String idTiket) {
        return cariAtauGagal(daftarTiket, idTiket, "Tiket");
    }

    /**
     * Mencari satu sparepart berdasarkan kode (aman terhadap spasi & huruf kecil).
     */
    public KomponenHardware cariSparepart(String kodeSparepart) {
        return cariAtauGagal(inventori, kodeSparepart, "Sparepart");
    }

    /**
     * Mengembalikan daftar seluruh tiket dalam salinan read-only agar enkapsulasi Map terjaga.
     */
    public List<TiketServis> getSemuaTiket() {
        return List.copyOf(daftarTiket.values());
    }

    /**
     * Mengembalikan daftar seluruh inventori dalam salinan read-only agar enkapsulasi Map terjaga.
     */
    public List<KomponenHardware> getSemuaInventori() {
        return List.copyOf(inventori.values());
    }

    /**
     * Mengembalikan nilai penghitung tiket saat ini (berguna untuk pelacakan dan pengujian).
     */
    public int getPenghitungTiket() {
        return penghitungTiket;
    }
}
