package exception;

import model.StatusTiket;

/**
 * Checked exception yang dilempar ketika perpindahan status tiket servis
 * melanggar alur ketat satu langkah atau mencoba mengubah tiket yang sudah SELESAI.
 */
public class InvalidTicketFlowException extends Exception {
    private static final long serialVersionUID = 1L;

    private final StatusTiket statusAsal;
    private final StatusTiket statusTujuan;

    public InvalidTicketFlowException(StatusTiket statusAsal, StatusTiket statusTujuan) {
        super(buatPesanDefault(statusAsal, statusTujuan));
        this.statusAsal = statusAsal;
        this.statusTujuan = statusTujuan;
    }

    public InvalidTicketFlowException(StatusTiket statusAsal, StatusTiket statusTujuan, String pesan) {
        super(pesan);
        this.statusAsal = statusAsal;
        this.statusTujuan = statusTujuan;
    }

    private static String buatPesanDefault(StatusTiket asal, StatusTiket tujuan) {
        if (asal == null) {
            return "Transisi status tiket tidak sah.";
        }
        StatusTiket berikutnya = asal.berikutnya();
        if (berikutnya == null) {
            return String.format(
                    "Transisi %s -> %s tidak sah; tiket sudah SELESAI dan tidak dapat diubah lagi.",
                    asal, tujuan);
        }
        return String.format(
                "Transisi %s -> %s tidak sah; status berikutnya yang sah: %s.",
                asal, tujuan, berikutnya);
    }

    public StatusTiket getStatusAsal() {
        return statusAsal;
    }

    public StatusTiket getStatusTujuan() {
        return statusTujuan;
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
