package model;

/**
 * Sparepart kategori sistem pendingin (contoh: Kipas, Heatsink).
 * Biaya jasa pasang: Rp40.000.
 */
public class KomponenPendingin extends KomponenHardware {
    public static final double BIAYA_JASA_PASANG = 40_000.0;

    private final int kecepatanRpm;

    public KomponenPendingin(String kode, String nama, int stok, double harga, int kecepatanRpm) {
        super(kode, nama, stok, harga);
        if (kecepatanRpm <= 0) {
            throw new IllegalArgumentException("Kecepatan kipas (RPM) harus lebih dari 0.");
        }
        this.kecepatanRpm = kecepatanRpm;
    }

    public int getKecepatanRpm() {
        return kecepatanRpm;
    }

    @Override
    public double hitungBiayaPasang() {
        return getHarga() + BIAYA_JASA_PASANG;
    }

    @Override
    public String getRingkasanSpesifikasi() {
        return String.format("Pendingin (%d RPM)", kecepatanRpm);
    }
}
