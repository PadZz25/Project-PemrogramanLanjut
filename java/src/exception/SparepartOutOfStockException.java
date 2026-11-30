package exception;

/**
 * Checked exception yang dilempar ketika stok sparepart tidak mencukupi
 * untuk memenuhi jumlah pemakaian pada tiket servis.
 */
public class SparepartOutOfStockException extends Exception {
    private static final long serialVersionUID = 1L;

    private final String kodeSparepart;
    private final int stokTersedia;
    private final int jumlahDiminta;

    public SparepartOutOfStockException(
            String kodeSparepart,
            String namaSparepart,
            int stokTersedia,
            int jumlahDiminta) {
        super(String.format(
                "Stok %s (%s) tidak cukup: tersedia %d, diminta %d.",
                kodeSparepart, namaSparepart, stokTersedia, jumlahDiminta));
        this.kodeSparepart = kodeSparepart;
        this.stokTersedia = stokTersedia;
        this.jumlahDiminta = jumlahDiminta;
    }

    public SparepartOutOfStockException(
            String kodeSparepart,
            int stokTersedia,
            int jumlahDiminta) {
        super(String.format(
                "Stok %s tidak cukup: tersedia %d, diminta %d.",
                kodeSparepart, stokTersedia, jumlahDiminta));
        this.kodeSparepart = kodeSparepart;
        this.stokTersedia = stokTersedia;
        this.jumlahDiminta = jumlahDiminta;
    }

    public String getKodeSparepart() {
        return kodeSparepart;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public int getJumlahDiminta() {
        return jumlahDiminta;
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
