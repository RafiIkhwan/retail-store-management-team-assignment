/**
 * Custom exception yang dilempar ketika jumlah pembelian melebihi
 * stok produk yang tersedia.
 */
public class StokTidakCukupException extends Exception {

    public StokTidakCukupException(String pesan) {
        super(pesan);
    }
}
