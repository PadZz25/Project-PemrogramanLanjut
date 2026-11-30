package model;

/**
 * Sparepart kategori penyimpanan (contoh: SSD, RAM).
 * Biaya jasa pasang: Rp50.000.
 */
public class KomponenPenyimpanan extends KomponenHardware {
    public static final double BIAYA_JASA_PASANG = 50_000.0;

    private final int kapasitasGb;

    public KomponenPenyimpanan(String kode, String nama, int stok, double harga, int kapasitasGb) {
        super(kode, nama, stok, harga);
        if (kapasitasGb <= 0) {
            throw new IllegalArgumentException("Kapasitas penyimpanan (GB) harus lebih dari 0.");
        }
        this.kapasitasGb = kapasitasGb;
    }

    public int getKapasitasGb() {
        return kapasitasGb;
    }

    @Override
    public double hitungBiayaPasang() {
        return getHarga() + BIAYA_JASA_PASANG;
    }

    @Override
    public String getRingkasanSpesifikasi() {
        return String.format("Penyimpanan (%d GB)", kapasitasGb);
    }
}
