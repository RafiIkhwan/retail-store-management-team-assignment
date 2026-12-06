import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class Laporan {

    private static final int BATAS_STOK_MINIM = 10;

    private static String formatRupiah(double nilai) {
        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        rupiah.setMaximumFractionDigits(0);
        return rupiah.format(nilai);
    }

    // Tanggal transaksi disimpan sebagai "yyyy-MM-dd HH:mm:ss",
    // sehingga 10 karakter pertama adalah tanggalnya.
    private static boolean transaksiPadaTanggal(Transaksi trx, LocalDate tanggal) {
        return trx.isStatusBerhasil()
                && trx.getTanggalTransaksi().startsWith(tanggal.toString());
    }

    // Menghitung pendapatan pada tanggal tertentu (total setelah diskon)
    public static double hitungPendapatanHarian(ArrayList<Transaksi> riwayatTransaksi, LocalDate tanggal) {
        double total = 0;
        for (Transaksi trx : riwayatTransaksi) {
            if (transaksiPadaTanggal(trx, tanggal)) {
                total += trx.getTotalHarga();
            }
        }
        return total;
    }

    // Menghitung jumlah transaksi berhasil pada tanggal tertentu
    public static int hitungJumlahTransaksiHarian(ArrayList<Transaksi> riwayatTransaksi, LocalDate tanggal) {
        int jumlah = 0;
        for (Transaksi trx : riwayatTransaksi) {
            if (transaksiPadaTanggal(trx, tanggal)) {
                jumlah++;
            }
        }
        return jumlah;
    }

    // Menampilkan laporan harian (pendapatan + jumlah transaksi)
    public static void tampilkanLaporanHarian(ArrayList<Transaksi> riwayatTransaksi, LocalDate tanggal) {
        System.out.println("\n================================");
        System.out.println("        LAPORAN HARIAN");
        System.out.println("================================");
        System.out.println("Tanggal          : " + tanggal);
        System.out.println("Jumlah Transaksi : "
                + hitungJumlahTransaksiHarian(riwayatTransaksi, tanggal));
        System.out.println("Pendapatan       : "
                + formatRupiah(hitungPendapatanHarian(riwayatTransaksi, tanggal)));
    }

    // Menampilkan produk dengan stok kurang dari 10
    public static void tampilkanStokMenipis(ArrayList<Produk> daftarProduk) {
        System.out.println("\n================================");
        System.out.println("   PRODUK STOK < " + BATAS_STOK_MINIM);
        System.out.println("================================");

        boolean adaStokMenipis = false;
        for (Produk p : daftarProduk) {
            if (p.stokProduk < BATAS_STOK_MINIM) {
                adaStokMenipis = true;
                System.out.printf("[%s] %s (%s) - Stok: %d\n",
                        p.id, p.namaProduk, p.kategoriProduk, p.stokProduk);
            }
        }

        if (!adaStokMenipis) {
            System.out.println("Semua produk memiliki stok mencukupi.");
        }
    }

    // Meminta tanggal dari pengguna; mengembalikan null jika format salah
    private static LocalDate pilihTanggal(Scanner input) {
        System.out.println("1. Hari ini");
        System.out.println("2. Tanggal tertentu");
        int pilihan = Main.bacaInt(input, "Pilih: ");

        if (pilihan == 1) {
            return LocalDate.now();
        } else if (pilihan == 2) {
            String teks = Main.bacaTeks(input, "Masukkan tanggal (yyyy-MM-dd): ");
            try {
                return LocalDate.parse(teks);
            } catch (DateTimeParseException e) {
                System.out.println("Format tanggal tidak valid!");
                return null;
            }
        }

        System.out.println("Pilihan tidak valid!");
        return null;
    }

    // Menu utama laporan & analitik
    public static void menuLaporan(
            Scanner input,
            ArrayList<Produk> daftarProduk,
            ArrayList<Transaksi> riwayatTransaksi) {

        int menu = -1;

        while (menu != 0) {
            System.out.println("\n================================");
            System.out.println("     LAPORAN & ANALITIK");
            System.out.println("================================");
            System.out.println("1. Laporan Harian (Pendapatan & Jumlah Transaksi)");
            System.out.println("2. Produk dengan Stok < " + BATAS_STOK_MINIM);
            System.out.println("3. Jumlah Unit Produk Terjual");
            System.out.println("4. Urutan Produk Terlaris");
            System.out.println("5. 3 Produk Terlaris");
            System.out.println("0. Kembali");

            menu = Main.bacaInt(input, "Pilih menu: ");

            switch (menu) {
                case 1:
                    LocalDate tanggal = pilihTanggal(input);
                    if (tanggal != null) {
                        tampilkanLaporanHarian(riwayatTransaksi, tanggal);
                    }
                    break;
                case 2:
                    tampilkanStokMenipis(daftarProduk);
                    break;
                case 3:
                    tampilkanUnitTerjual(riwayatTransaksi);
                    break;
                case 4:
                    Analitik.tampilkanUrutanTerlaris(riwayatTransaksi);
                    break;
                case 5:
                    Analitik.tampilkanTop3(riwayatTransaksi);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
        }
    }

    // Menampilkan jumlah unit terjual per produk
    private static void tampilkanUnitTerjual(ArrayList<Transaksi> riwayatTransaksi) {
        ArrayList<Analitik.ProdukTerjual> daftar = Analitik.hitungUnitTerjual(riwayatTransaksi);

        System.out.println("\n================================");
        System.out.println("   UNIT PRODUK TERJUAL");
        System.out.println("================================");

        if (daftar.isEmpty()) {
            System.out.println("Belum ada produk yang terjual.");
            return;
        }

        for (Analitik.ProdukTerjual pt : daftar) {
            System.out.printf("[%s] %s - %d unit\n", pt.getId(), pt.getNama(), pt.getUnitTerjual());
        }
        System.out.println("--------------------------------");
        System.out.println("Total unit terjual: " + Analitik.hitungTotalUnitTerjual(riwayatTransaksi));
    }
}