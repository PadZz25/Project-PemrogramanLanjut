package model;

/**
 * Enum status siklus hidup tiket servis laptop.
 * Alur perpindahan ketat satu langkah:
 * ANTRE -> DIAGNOSIS -> PERBAIKAN -> TESTING -> SELESAI.
 */
public enum StatusTiket {
    ANTRE,
    DIAGNOSIS,
    PERBAIKAN,
    TESTING,
    SELESAI;

    /**
     * Mengembalikan status berikutnya yang sah dalam alur servis,
     * atau {@code null} apabila tiket sudah berada pada status akhir SELESAI.
     */
    public StatusTiket berikutnya() {
        return switch (this) {
            case ANTRE -> DIAGNOSIS;
            case DIAGNOSIS -> PERBAIKAN;
            case PERBAIKAN -> TESTING;
            case TESTING -> SELESAI;
            case SELESAI -> null;
        };
    }

    /**
     * Memeriksa apakah perpindahan dari status saat ini ke {@code tujuan} sah
     * sesuai aturan ketat satu langkah.
     */
    public boolean bolehMenujuKe(StatusTiket tujuan) {
        if (tujuan == null) {
            return false;
        }
        StatusTiket next = berikutnya();
        return next != null && next == tujuan;
    }
}
