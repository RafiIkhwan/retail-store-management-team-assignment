/**
 * Custom exception yang dilempar ketika produk yang dicari
 * (berdasarkan ID atau kata kunci) tidak ditemukan di daftar produk.
 */
public class ProdukTidakDitemukanException extends Exception {

    public ProdukTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
