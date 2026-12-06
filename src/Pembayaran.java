
import java.util.ArrayList;
import java.util.Scanner;

public class Pembayaran {

    public static boolean prosesPembayaran(
            Scanner input,
            Transaksi transaksi,
            ArrayList<Produk> daftarProduk,
            ArrayList<Transaksi> riwayatTransaksi)
            throws PembayaranGagalException, StokTidakCukupException {

        if (transaksi == null || transaksi.getDaftarItem().isEmpty()) {
            throw new PembayaranGagalException("Tidak ada transaksi yang akan dibayar!");
        }

        if (transaksi.isStatusBerhasil()) {
            throw new PembayaranGagalException("Transaksi ini sudah berhasil dibayar!");
        }

        double totalBayar = transaksi.getTotalHarga();
        double jumlahBayar = 0;
        double kembalian = 0;
        String metodePembayaran = "";

        System.out.println("\n================================");
        System.out.println("       MENU PEMBAYARAN");
        System.out.println("================================");
        System.out.printf("Total yang harus dibayar: Rp %.0f\n", totalBayar);
        System.out.println("1. Tunai");
        System.out.println("2. Transfer");

        int pilihan = Main.bacaInt(input, "Pilih metode pembayaran: ");

        if (pilihan == 1) {
            metodePembayaran = "Tunai";

            jumlahBayar = Main.bacaDouble(input, "Masukkan jumlah uang: Rp ");

            if (jumlahBayar < totalBayar) {
                throw new PembayaranGagalException("Uang yang diberikan kurang dari total belanja.");
            }

            kembalian = jumlahBayar - totalBayar;

        } else if (pilihan == 2) {
            metodePembayaran = "Transfer";

            System.out.println("\nSilakan lakukan transfer sebesar:");
            System.out.printf("Rp %.0f\n", totalBayar);

            int konfirmasi = Main.bacaInt(input, "Apakah transfer sudah berhasil? (1: Ya, 0: Tidak): ");

            if (konfirmasi != 1) {
                throw new PembayaranGagalException("Pembayaran transfer belum dikonfirmasi.");
            }

            jumlahBayar = totalBayar;
            kembalian = 0;

        } else {
            throw new PembayaranGagalException("Metode pembayaran tidak valid!");
        }

        // Memastikan stok masih mencukupi sebelum pembayaran diselesaikan
        for (DetailTransaksi item : transaksi.getDaftarItem()) {
            if (item.getProduk().stokProduk < item.getJumlah()) {
                throw new StokTidakCukupException(
                        "Stok produk " + item.getProduk().namaProduk + " tidak mencukupi.");
            }
        }

        // Mengurangi stok setelah pembayaran berhasil
        for (DetailTransaksi item : transaksi.getDaftarItem()) {
            item.getProduk().stokProduk -= item.getJumlah();
        }

        // Menyimpan perubahan stok melalui modul ManajemenProduk
        ManajemenProduk.simpanProduk(daftarProduk);

        // Menyimpan transaksi ke riwayat transaksi
        Transaksi.simpanTransaksiBerhasil(transaksi, riwayatTransaksi);

        System.out.println("\nPembayaran berhasil!");

        // Mencetak struk transaksi
        Struk.cetakStruk(
                transaksi,
                metodePembayaran,
                jumlahBayar,
                kembalian
        );

        return true;
    }
}
