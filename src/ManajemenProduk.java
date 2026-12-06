import java.util.ArrayList;
import java.util.Scanner;
import java.io.*;

public class ManajemenProduk {

    // Menyimpan seluruh data produk ke file produk.csv
    public static void simpanProduk(ArrayList<Produk> daftarProduk) {
        try (FileWriter writer = new FileWriter("produk.csv")) {
            for (Produk p : daftarProduk) {
                writer.write(p.id + "," + p.namaProduk + "," +
                        p.kategoriProduk + "," + p.hargaProduk + "," +
                        p.stokProduk + "\n");
            }
            System.out.println("Data produk berhasil disimpan!");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data produk: " + e.getMessage());
        }
    }

    // Memuat data produk dari file produk.csv ke ArrayList
    public static void muatProduk(ArrayList<Produk> daftarProduk) {
        File file = new File("produk.csv");

        if (!file.exists()) {
            return;
        }

        try (Scanner pembaca = new Scanner(file)) {
            while (pembaca.hasNextLine()) {
                String baris = pembaca.nextLine().trim();
                if (baris.isEmpty()) {
                    continue;
                }

                String[] data = baris.split(",");
                if (data.length < 5) {
                    continue;
                }

                Produk produk = new Produk(
                        data[0].trim(),
                        data[1].trim(),
                        data[2].trim(),
                        Double.parseDouble(data[3].trim()),
                        Integer.parseInt(data[4].trim()));

                daftarProduk.add(produk);
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Gagal memuat data produk: " + e.getMessage());
        }
    }

    // Menghasilkan ID produk baru secara unik berdasarkan nomor ID terbesar yang ada
    private static String generateIdProduk(ArrayList<Produk> daftarProduk) {
        int nomorTerbesar = 0;
        for (Produk p : daftarProduk) {
            if (p.id != null && p.id.length() > 1 && p.id.toUpperCase().startsWith("P")) {
                try {
                    int angka = Integer.parseInt(p.id.substring(1));
                    if (angka > nomorTerbesar) {
                        nomorTerbesar = angka;
                    }
                } catch (NumberFormatException ignored) {
                    // Abaikan format ID yang tidak standar
                }
            }
        }
        return String.format("P%02d", nomorTerbesar + 1);
    }

    // Mencari produk berdasarkan nama atau kategori; melempar custom exception jika tidak ditemukan
    public static ArrayList<Produk> cariProduk(ArrayList<Produk> daftarProduk, String kataKunci)
            throws ProdukTidakDitemukanException {
        ArrayList<Produk> hasil = new ArrayList<>();
        String kunci = kataKunci.toLowerCase();

        for (Produk p : daftarProduk) {
            if (p.namaProduk.toLowerCase().contains(kunci)
                    || p.kategoriProduk.toLowerCase().contains(kunci)) {
                hasil.add(p);
            }
        }

        if (hasil.isEmpty()) {
            throw new ProdukTidakDitemukanException(
                    "Produk dengan kata kunci '" + kataKunci + "' tidak ditemukan!");
        }

        return hasil;
    }

    // Menu utama Manajemen Produk yang dipanggil dari class Main
    public static void menuManajemenProduk(Scanner input, ArrayList<Produk> daftarProduk) {
        int menu = -1;

        while (menu != 0) {
            System.out.println("\n================================");
            System.out.println("       MANAJEMEN PRODUK");
            System.out.println("================================");
            System.out.println("1. Tambah Produk");
            System.out.println("2. Tampilkan Semua Produk");
            System.out.println("3. Cari Produk (Nama/Kategori), Edit Stok & Hapus");
            System.out.println("0. Kembali");

            menu = Main.bacaInt(input, "Pilih menu: ");

            switch (menu) {
                case 1:
                    System.out.println("\n--- Menu Tambah Produk ---");
                    System.out.println("1. Makanan");
                    System.out.println("2. Minuman");
                    System.out.println("3. Alat Kebersihan");
                    System.out.println("4. Barang Elektronik");

                    int pilihan = Main.bacaInt(input, "Masukkan angka kategori yang diinginkan (1-4): ");

                    while (pilihan < 1 || pilihan > 4) {
                        System.out.println("Pilihan tidak valid!");
                        pilihan = Main.bacaInt(input, "Masukkan pilihan 1-4: ");
                    }

                    String kategori;
                    switch (pilihan) {
                        case 1:
                            kategori = "Makanan";
                            break;
                        case 2:
                            kategori = "Minuman";
                            break;
                        case 3:
                            kategori = "Alat Kebersihan";
                            break;
                        case 4:
                            kategori = "Barang Elektronik";
                            break;
                        default:
                            kategori = "Tidak valid";
                            break;
                    }
                    System.out.println("Kategori dipilih: " + kategori);

                    String namaProduk = Main.bacaTeks(input, "Masukkan nama produk: ");

                    double hargaProduk = Main.bacaDouble(input, "Masukkan harga: ");
                    while (hargaProduk <= 0) {
                        System.out.println("Harga tidak valid, silakan input angka di atas 0.");
                        hargaProduk = Main.bacaDouble(input, "Masukkan harga: ");
                    }

                    int stokProduk = Main.bacaInt(input, "Masukkan stok produk: ");
                    while (stokProduk < 0) {
                        System.out.println("Stok tidak valid! Stok minimal 0.");
                        stokProduk = Main.bacaInt(input, "Masukkan stok produk: ");
                    }

                    String idProduk = generateIdProduk(daftarProduk);

                    Produk produkBaru = new Produk(idProduk, namaProduk, kategori, hargaProduk, stokProduk);
                    daftarProduk.add(produkBaru);
                    simpanProduk(daftarProduk);
                    System.out.println("Produk baru berhasil ditambahkan dengan ID: " + idProduk);
                    break;
                case 2:
                    if (daftarProduk.isEmpty()) {
                        System.out.println("Belum ada data produk!");
                    } else {
                        System.out.println("\nData Produk Tersedia");
                        System.out.println("=========================");
                        for (Produk p : daftarProduk) {
                            System.out.println("ID Produk    : " + p.id);
                            System.out.println("Nama Produk  : " + p.namaProduk);
                            System.out.println("Kategori     : " + p.kategoriProduk);
                            System.out.printf("Harga Produk : Rp %.0f\n", p.hargaProduk);
                            System.out.println("Stok Produk  : " + p.stokProduk);
                            System.out.println("-------------------------");
                        }
                    }
                    break;
                case 3:
                    System.out.println("\nMenu Cari, Edit, dan Hapus Produk");
                    System.out.println("=========================");

                    if (daftarProduk.isEmpty()) {
                        System.out.println("Belum ada data produk!");
                        break;
                    }

                    String kataKunci = Main.bacaTeks(input, "Masukkan nama atau kategori produk yang dicari: ");

                    try {
                        ArrayList<Produk> hasilCari = cariProduk(daftarProduk, kataKunci);

                        for (Produk k : hasilCari) {
                            System.out.println("\nID Produk    : " + k.id);
                            System.out.println("Nama Produk  : " + k.namaProduk);
                            System.out.println("Kategori     : " + k.kategoriProduk);
                            System.out.printf("Harga Produk : Rp %.0f\n", k.hargaProduk);
                            System.out.println("Stok Produk  : " + k.stokProduk);

                            System.out.println("\nPilih tindakan:");
                            System.out.println("1. Edit Stok");
                            System.out.println("2. Hapus Produk");
                            System.out.println("0. Lewati");

                            int tindakan = Main.bacaInt(input, "Pilih tindakan: ");

                            if (tindakan == 1) {
                                int stokBaru = Main.bacaInt(input, "Masukkan stok baru: ");

                                while (stokBaru < 0) {
                                    System.out.println("Stok tidak valid!");
                                    stokBaru = Main.bacaInt(input, "Masukkan stok baru: ");
                                }

                                k.stokProduk = stokBaru;
                                simpanProduk(daftarProduk);
                                System.out.println("Stok berhasil diperbarui!");

                            } else if (tindakan == 2) {
                                int konfirmasi = Main.bacaInt(input, "Yakin ingin menghapus? (1: Ya, 0: Tidak): ");

                                if (konfirmasi == 1) {
                                    daftarProduk.remove(k);
                                    simpanProduk(daftarProduk);
                                    System.out.println("Produk berhasil dihapus!");
                                }

                            } else if (tindakan == 0) {
                                System.out.println("Produk dilewati.");
                            } else {
                                System.out.println("Tindakan tidak valid, produk dilewati.");
                            }
                        }
                    } catch (ProdukTidakDitemukanException e) {
                        System.out.println(e.getMessage());
                    }

                    break;
                case 0:
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
        }
    }
}
