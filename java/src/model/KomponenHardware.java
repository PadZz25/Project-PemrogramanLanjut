package model;

import exception.SparepartOutOfStockException;

/**
 * Abstract class induk seluruh sparepart laptop di inventori bengkel.
 * Mengenkapsulasi stok sehingga perubahan hanya dapat dilakukan lewat
 * method tervalidasi {@link #kurangiStok(int)} dan {@link #tambahStok(int)}.
 */
public abstract class KomponenHardware {
    public static final int BATAS_STOK_KRITIS = 2;

    private final String kode;
    private final String nama;
    private int stok;
    private final double harga;

    protected KomponenHardware(String kode, String nama, int stok, double harga) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode sparepart tidak boleh kosong.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama sparepart tidak boleh kosong.");
        }
        if (stok < 0) {
            throw new IllegalArgumentException("Stok awal tidak boleh negatif.");
        }
        if (harga < 0) {
            throw new IllegalArgumentException("Harga sparepart tidak boleh negatif.");
        }
        this.kode = kode.trim().toUpperCase();
        this.nama = nama.trim();
        this.stok = stok;
        this.harga = harga;
    }

    /**
     * Mengurangi stok sesuai jumlah pemakaian.
     * Menjamin stok tidak pernah bernilai negatif dan tidak berubah bila gagal.
     */
    public void kurangiStok(int jumlah) throws SparepartOutOfStockException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah sparepart minimal 1.");
        }
        if (jumlah > stok) {
            throw new SparepartOutOfStockException(kode, nama, stok, jumlah);
        }
        stok -= jumlah;
    }

    /**
     * Menambah stok sparepart saat restock.
     */
    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok minimal 1.");
        }
        stok += jumlah;
    }

    /**
     * Mengembalikan {@code true} apabila stok berada pada batas kritis (<= 2).
     */
    public boolean isStokKritis() {
        return stok <= BATAS_STOK_KRITIS;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public int getStok() {
        return stok;
    }

    public double getHarga() {
        return harga;
    }

    /**
     * Menghitung total biaya pasang (harga komponen + biaya jasa pasang per kategori).
     */
    public abstract double hitungBiayaPasang();

    /**
     * Menampilkan ringkasan spesifikasi teknis khusus sesuai jenis komponen.
     */
    public abstract String getRingkasanSpesifikasi();

    @Override
    public String toString() {
        String penanda = isStokKritis() ? " [KRITIS]" : "";
        return String.format(
                "%s | %-15s | Stok: %d%s | Harga: Rp%,.0f | Biaya Pasang: Rp%,.0f | %s",
                kode, nama, stok, penanda, harga, hitungBiayaPasang(), getRingkasanSpesifikasi());
    }
}
