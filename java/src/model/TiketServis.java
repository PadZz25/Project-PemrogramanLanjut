package model;

import exception.InvalidTicketFlowException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Merepresentasikan satu tiket servis laptop beserta siklus hidup status,
 * riwayat sparepart terpakai, dan informasi kelayakan garansinya.
 */
public class TiketServis implements WarrantyEligible {
    private final String idTiket;
    private final String namaPelanggan;
    private final String gejala;
    private String akarKerusakan;
    private StatusTiket status;
    private final LocalDate tanggalMasuk;
    private final LocalDate batasWaktu;
    private LocalDate tanggalSelesai;
    private boolean segelUtuh;
    private final List<KomponenHardware> komponenTerpakai;

    /**
     * Constructor utama untuk tiket servis baru (status otomatis ANTRE, segel utuh).
     */
    public TiketServis(
            String idTiket,
            String namaPelanggan,
            String gejala,
            LocalDate tanggalMasuk,
            LocalDate batasWaktu) {
        this(idTiket, namaPelanggan, gejala, null, StatusTiket.ANTRE, tanggalMasuk, batasWaktu, null, true);
    }

    private TiketServis(
            String idTiket,
            String namaPelanggan,
            String gejala,
            String akarKerusakan,
            StatusTiket status,
            LocalDate tanggalMasuk,
            LocalDate batasWaktu,
            LocalDate tanggalSelesai,
            boolean segelUtuh) {
        if (idTiket == null || idTiket.isBlank()) {
            throw new IllegalArgumentException("ID tiket tidak boleh kosong.");
        }
        if (namaPelanggan == null || namaPelanggan.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong.");
        }
        if (gejala == null || gejala.isBlank()) {
            throw new IllegalArgumentException("Kode gejala tidak boleh kosong.");
        }
        Objects.requireNonNull(status, "Status tiket tidak boleh null.");
        Objects.requireNonNull(tanggalMasuk, "Tanggal masuk tidak boleh null.");
        Objects.requireNonNull(batasWaktu, "Batas waktu tidak boleh null.");
        if (batasWaktu.isBefore(tanggalMasuk)) {
            throw new IllegalArgumentException("Batas waktu tidak boleh sebelum tanggal masuk.");
        }
        if (status == StatusTiket.SELESAI && tanggalSelesai == null) {
            throw new IllegalArgumentException("Tiket berstatus SELESAI wajib memiliki tanggal selesai.");
        }
        if (status != StatusTiket.SELESAI && tanggalSelesai != null) {
            throw new IllegalArgumentException("Tiket yang belum SELESAI tidak boleh memiliki tanggal selesai.");
        }

        this.idTiket = idTiket.trim().toUpperCase();
        this.namaPelanggan = namaPelanggan.trim();
        this.gejala = gejala.trim().toLowerCase();
        this.akarKerusakan = (akarKerusakan == null || akarKerusakan.isBlank())
                ? null
                : akarKerusakan.trim().toLowerCase();
        this.status = status;
        this.tanggalMasuk = tanggalMasuk;
        this.batasWaktu = batasWaktu;
        this.tanggalSelesai = tanggalSelesai;
        this.segelUtuh = segelUtuh;
        this.komponenTerpakai = new ArrayList<>();
    }

    /**
     * Factory method khusus untuk inisialisasi data seed dengan status dan tanggal spesifik
     * tanpa membuka setter publik yang merusak enkapsulasi alur status.
     */
    public static TiketServis buatDataSeed(
            String idTiket,
            String namaPelanggan,
            String gejala,
            String akarKerusakan,
            StatusTiket status,
            LocalDate tanggalMasuk,
            LocalDate batasWaktu,
            LocalDate tanggalSelesai,
            boolean segelUtuh) {
        return new TiketServis(
                idTiket,
                namaPelanggan,
                gejala,
                akarKerusakan,
                status,
                tanggalMasuk,
                batasWaktu,
                tanggalSelesai,
                segelUtuh);
    }

    /**
     * Memajukan status tiket tepat satu langkah sesuai urutan StatusTiket.
     * Mencatat {@code tanggalSelesai} secara otomatis ketika mencapai status SELESAI.
     */
    public void majukanStatus(StatusTiket tujuan) throws InvalidTicketFlowException {
        if (!status.bolehMenujuKe(tujuan)) {
            throw new InvalidTicketFlowException(status, tujuan);
        }
        this.status = tujuan;
        if (tujuan == StatusTiket.SELESAI) {
            this.tanggalSelesai = LocalDate.now();
        }
    }

    /**
     * Mencatat kode akar kerusakan hasil diagnosis Prolog dalam format huruf kecil.
     */
    public void catatAkarKerusakan(String akar) {
        if (akar == null || akar.isBlank()) {
            throw new IllegalArgumentException("Kode akar kerusakan tidak boleh kosong.");
        }
        this.akarKerusakan = akar.trim().toLowerCase();
    }

    /**
     * Menandai segel garansi servis telah rusak (satu arah, hanya untuk tiket SELESAI).
     */
    public void rusakkanSegel() {
        if (status != StatusTiket.SELESAI) {
            throw new IllegalStateException(String.format(
                    "Segel garansi hanya berlaku pada tiket yang sudah SELESAI (status %s saat ini: %s).",
                    idTiket, status));
        }
        if (!segelUtuh) {
            throw new IllegalStateException("Segel garansi pada tiket " + idTiket + " sudah berstatus rusak.");
        }
        this.segelUtuh = false;
    }

    /**
     * Mencatat pemakaian sparepart ke riwayat tiket.
     * Hanya diizinkan ketika tiket berstatus PERBAIKAN.
     */
    public void tambahKomponen(KomponenHardware komponen, int jumlah) {
        Objects.requireNonNull(komponen, "Komponen hardware tidak boleh null.");
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah sparepart minimal 1.");
        }
        if (status != StatusTiket.PERBAIKAN) {
            throw new IllegalStateException(String.format(
                    "Sparepart hanya dapat dipasang saat tiket berstatus PERBAIKAN (status %s saat ini: %s).",
                    idTiket, status));
        }
        for (int i = 0; i < jumlah; i++) {
            komponenTerpakai.add(komponen);
        }
    }

    /**
     * Mengembalikan {@code true} jika tiket masih aktif dan batas waktu sudah lewat.
     */
    public boolean isOverdue(LocalDate hariIni) {
        Objects.requireNonNull(hariIni, "Tanggal acuan tidak boleh null.");
        return isAktif() && batasWaktu.isBefore(hariIni);
    }

    /**
     * Menghitung jumlah hari keterlambatan tiket aktif terhadap {@code hariIni}.
     */
    public long hitungHariTerlambat(LocalDate hariIni) {
        if (!isOverdue(hariIni)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(batasWaktu, hariIni);
    }

    /**
     * Tiket dianggap aktif selama belum berstatus SELESAI.
     */
    public boolean isAktif() {
        return status != StatusTiket.SELESAI;
    }

    /**
     * Menghitung total biaya pasang seluruh komponen yang terpasang secara polimorfik.
     */
    public double hitungTotalBiaya() {
        return komponenTerpakai.stream()
                .mapToDouble(KomponenHardware::hitungBiayaPasang)
                .sum();
    }

    @Override
    public LocalDate getTanggalMulaiGaransi() {
        return tanggalSelesai;
    }

    @Override
    public boolean isSegelUtuh() {
        return segelUtuh;
    }

    public String getIdTiket() {
        return idTiket;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getGejala() {
        return gejala;
    }

    public String getAkarKerusakan() {
        return akarKerusakan;
    }

    public StatusTiket getStatus() {
        return status;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public LocalDate getBatasWaktu() {
        return batasWaktu;
    }

    public LocalDate getTanggalSelesai() {
        return tanggalSelesai;
    }

    /**
     * Mengembalikan salinan read-only riwayat komponen terpakai agar enkapsulasi terjaga.
     */
    public List<KomponenHardware> getKomponenTerpakai() {
        return List.copyOf(komponenTerpakai);
    }

    @Override
    public String toString() {
        String infoAkar = (akarKerusakan == null) ? "-" : akarKerusakan;
        String infoSelesai = (tanggalSelesai == null) ? "-" : tanggalSelesai.toString();
        return String.format(
                "%s | %-10s | Gejala: %-10s | Status: %-9s | Batas: %s | Selesai: %s | Akar: %s | Biaya: Rp%,.0f",
                idTiket, namaPelanggan, gejala, status, batasWaktu, infoSelesai, infoAkar, hitungTotalBiaya());
    }
}
