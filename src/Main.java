import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Titik masuk utama (entry point) aplikasi Sistem Manajemen Toko Retail (TR).
 * Bertanggung jawab menampilkan menu utama, mengelola Scanner, validasi input
 * berbasis try-catch, dan menghubungkan seluruh modul fitur.
 */
public class Main {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        ArrayList<Produk> daftarProduk = new ArrayList<>();
        ArrayList<Transaksi> riwayatTransaksi = new ArrayList<>();

        // Memuat data produk dan riwayat transaksi tersimpan dari file CSV saat aplikasi dimulai
        ManajemenProduk.muatProduk(daftarProduk);
        Transaksi.muatTransaksi(riwayatTransaksi, daftarProduk);

        boolean berjalan = true;

        try {
            while (berjalan) {
                tampilkanMenuUtama();
                int pilihan = bacaInt(input, "Pilih menu (0-3): ");

                switch (pilihan) {
                    case 1:
                        ManajemenProduk.menuManajemenProduk(input, daftarProduk);
                        break;
                    case 2:
                        prosesTransaksiDanPembayaran(input, daftarProduk, riwayatTransaksi);
                        break;
                    case 3:
                        Laporan.menuLaporan(input, daftarProduk, riwayatTransaksi);
                        break;
                    case 0:
                        System.out.println("\nTerima kasih telah menggunakan Sistem Manajemen Toko Retail (TR)!");
                        berjalan = false;
                        break;
                    default:
                        System.out.println("Pilihan tidak valid! Silakan masukkan angka 0-3.");
                }
            }
        } finally {
            // Memastikan sumber daya Scanner selalu ditutup saat aplikasi selesai
            input.close();
        }
    }

    // Menampilkan tampilan menu utama aplikasi
    private static void tampilkanMenuUtama() {
        System.out.println("\n========================================");
        System.out.println("   SISTEM MANAJEMEN TOKO RETAIL (TR)");
        System.out.println("========================================");
        System.out.println("1. Manajemen Produk");
        System.out.println("2. Transaksi Penjualan & Pembayaran");
        System.out.println("3. Laporan & Analitik");
        System.out.println("0. Keluar");
        System.out.println("========================================");
    }

    // Menghubungkan alur pembuatan transaksi, pembayaran, update stok, dan cetak struk
    private static void prosesTransaksiDanPembayaran(
            Scanner input,
            ArrayList<Produk> daftarProduk,
            ArrayList<Transaksi> riwayatTransaksi) {

        Transaksi transaksiBaru = Transaksi.buatTransaksiBaru(input, daftarProduk, riwayatTransaksi);
        if (transaksiBaru == null) {
            return;
        }

        boolean pembayaranSelesai = false;
        while (!pembayaranSelesai) {
            try {
                pembayaranSelesai = Pembayaran.prosesPembayaran(
                        input, transaksiBaru, daftarProduk, riwayatTransaksi);
            } catch (PembayaranGagalException e) {
                System.out.println("Pembayaran gagal: " + e.getMessage());
                int ulang = bacaInt(input, "Ingin mengulang pembayaran? (1: Ya, 0: Batalkan transaksi): ");
                if (ulang != 1) {
                    System.out.println("Transaksi " + transaksiBaru.getIdTransaksi() + " dibatalkan.");
                    break;
                }
            } catch (StokTidakCukupException e) {
                System.out.println("Pembayaran dibatalkan: " + e.getMessage());
                break;
            }
        }
    }

    // Membaca input bilangan bulat dengan validasi try-catch (InputMismatchException)
    public static int bacaInt(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int nilai = input.nextInt();
                input.nextLine(); // Membersihkan sisa karakter newline di buffer
                return nilai;
            } catch (InputMismatchException e) {
                System.out.println("Input tidak valid! Harap masukkan angka bulat.");
                input.nextLine(); // Membuang input yang salah dari buffer
            }
        }
    }

    // Membaca input bilangan desimal dengan validasi try-catch (InputMismatchException)
    public static double bacaDouble(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double nilai = input.nextDouble();
                input.nextLine(); // Membersihkan sisa karakter newline di buffer
                return nilai;
            } catch (InputMismatchException e) {
                System.out.println("Input tidak valid! Harap masukkan angka.");
                input.nextLine(); // Membuang input yang salah dari buffer
            }
        }
    }

    // Membaca input teks non-kosong dari pengguna
    public static String bacaTeks(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String teks = input.nextLine().trim();
            if (!teks.isEmpty()) {
                return teks;
            }
            System.out.println("Input tidak boleh kosong! Silakan coba lagi.");
        }
    }
}
