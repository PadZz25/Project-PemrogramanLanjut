package model;

/**
 * Sparepart kategori kelistrikan (contoh: IC Power, Adaptor 65W).
 * Biaya jasa pasang: Rp75.000.
 */
public class KomponenKelistrikan extends KomponenHardware {
    public static final double BIAYA_JASA_PASANG = 75_000.0;

    private final double teganganVolt;

    public KomponenKelistrikan(String kode, String nama, int stok, double harga, double teganganVolt) {
        super(kode, nama, stok, harga);
        if (teganganVolt <= 0) {
            throw new IllegalArgumentException("Tegangan (Volt) harus lebih dari 0.");
        }
        this.teganganVolt = teganganVolt;
    }

    public double getTeganganVolt() {
        return teganganVolt;
    }

    @Override
    public double hitungBiayaPasang() {
        return getHarga() + BIAYA_JASA_PASANG;
    }

    @Override
    public String getRingkasanSpesifikasi() {
        return String.format("Kelistrikan (%.1fV)", teganganVolt);
    }
}
