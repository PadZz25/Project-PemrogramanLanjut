package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Kontrak data kelayakan garansi bagi entitas yang dapat diklaim garansinya.
 * Batas masa garansi disinkronkan dengan rule R4 Prolog (30 hari).
 */
public interface WarrantyEligible {
    int BATAS_GARANSI_HARI = 30;

    /**
     * Tanggal mulai berlakunya masa garansi (tanggal selesai servis).
     * Mengembalikan {@code null} jika servis belum selesai.
     */
    LocalDate getTanggalMulaiGaransi();

    /**
     * Menunjukkan apakah segel servis masih utuh.
     */
    boolean isSegelUtuh();

    /**
     * Memeriksa apakah tanggal klaim masih berada dalam batas masa garansi (<= 30 hari).
     */
    default boolean isDalamMasaGaransi(LocalDate tglKlaim) {
        LocalDate tanggalMulai = getTanggalMulaiGaransi();
        if (tglKlaim == null || tanggalMulai == null) {
            return false;
        }
        long selisihHari = ChronoUnit.DAYS.between(tanggalMulai, tglKlaim);
        return selisihHari >= 0 && selisihHari <= BATAS_GARANSI_HARI;
    }

    /**
     * Menghitung selisih hari antara tanggal mulai garansi dan tanggal klaim
     * untuk kebutuhan sinkronisasi fakta klaim_garansi/4 di Prolog.
     */
    default long hitungHariSejakMulaiGaransi(LocalDate tglKlaim) {
        LocalDate tanggalMulai = getTanggalMulaiGaransi();
        if (tglKlaim == null) {
            throw new IllegalArgumentException("Tanggal klaim tidak boleh null.");
        }
        if (tanggalMulai == null) {
            throw new IllegalStateException("Tanggal mulai garansi belum tersedia karena servis belum selesai.");
        }
        return ChronoUnit.DAYS.between(tanggalMulai, tglKlaim);
    }
}
