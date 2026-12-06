/**
 * Custom exception yang dilempar ketika proses pembayaran gagal
 * (misalnya uang kurang, metode tidak valid, atau transfer batal).
 */
public class PembayaranGagalException extends Exception {

    public PembayaranGagalException(String pesan) {
        super(pesan);
    }
}
