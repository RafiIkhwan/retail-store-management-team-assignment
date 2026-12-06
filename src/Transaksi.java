import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class Transaksi {
    private String idTransaksi;
    private String tanggalTransaksi;
    private ArrayList<DetailTransaksi> daftarItem;
    private double subtotalTransaksi;
    private double diskon;
    private double totalHarga;
    private boolean statusBerhasil;

    public Transaksi(String idTransaksi) {
        this.idTransaksi = idTransaksi;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        this.tanggalTransaksi = LocalDateTime.now().format(formatter);
        this.daftarItem = new ArrayList<>();
        this.subtotalTransaksi = 0;
        this.diskon = 0;
        this.totalHarga = 0;
        this.statusBerhasil = false;
    }

    // Konstruktor internal untuk merekonstruksi riwayat transaksi dari file transaksi.csv
    private Transaksi(String idTransaksi, String tanggalTransaksi) {
        this.idTransaksi = idTransaksi;
        this.tanggalTransaksi = tanggalTransaksi;
        this.daftarItem = new ArrayList<>();
        this.subtotalTransaksi = 0;
        this.diskon = 0;
        this.totalHarga = 0;
        this.statusBerhasil = true;
    }

    // Menambahkan item ke keranjang sekaligus menghitung ulang total
    public void tambahItem(Produk produk, int jumlah) {
        // Cek jika produk sudah ada di keranjang, gabungkan jumlahnya
        for (DetailTransaksi item : daftarItem) {
            if (item.getProduk().id.equalsIgnoreCase(produk.id)) {
                int jumlahBaru = item.getJumlah() + jumlah;
                daftarItem.remove(item);
                daftarItem.add(new DetailTransaksi(produk, jumlahBaru));
                hitungTotal();
                return;
            }
        }
        daftarItem.add(new DetailTransaksi(produk, jumlah));
        hitungTotal();
    }

    // Menghitung subtotal, diskon, dan total akhir
    public void hitungTotal() {
        subtotalTransaksi = 0;
        for (DetailTransaksi item : daftarItem) {
            subtotalTransaksi += item.getSubtotal();
        }

        // Aturan diskon: Diskon 10% jika subtotal >= Rp 100.000
        if (subtotalTransaksi >= 100000) {
            diskon = subtotalTransaksi * 0.10;
        } else {
            diskon = 0;
        }

        totalHarga = subtotalTransaksi - diskon;
    }

    // Method helper untuk menghitung total produk tertentu yang sudah masuk keranjang
    private int getJumlahDiKeranjang(String idProduk) {
        int total = 0;
        for (DetailTransaksi item : daftarItem) {
            if (item.getProduk().id.equalsIgnoreCase(idProduk)) {
                total += item.getJumlah();
            }
        }
        return total;
    }

    // Mencari produk berdasarkan ID; melempar custom exception jika tidak ditemukan
    public static Produk cariProdukById(ArrayList<Produk> daftarProduk, String idProduk)
            throws ProdukTidakDitemukanException {
        for (Produk p : daftarProduk) {
            if (p.id.equalsIgnoreCase(idProduk)) {
                return p;
            }
        }
        throw new ProdukTidakDitemukanException("Produk dengan ID '" + idProduk + "' tidak ditemukan!");
    }

    // Memvalidasi kecukupan stok; melempar custom exception jika stok tidak mencukupi
    public static void validasiStok(Produk produk, int jumlahBeli, int sudahDiKeranjang)
            throws StokTidakCukupException {
        int sisaStokTersedia = produk.stokProduk - sudahDiKeranjang;
        if (jumlahBeli > sisaStokTersedia) {
            throw new StokTidakCukupException(
                    "Stok tidak mencukupi untuk " + produk.namaProduk
                            + "! Sisa stok tersedia: " + sisaStokTersedia);
        }
    }

    // Menghasilkan ID transaksi baru secara unik berdasarkan nomor ID terbesar yang ada
    private static String generateIdTransaksi(ArrayList<Transaksi> riwayatTransaksi) {
        int nomorTerbesar = 0;
        for (Transaksi trx : riwayatTransaksi) {
            String id = trx.getIdTransaksi();
            if (id != null && id.length() > 3 && id.toUpperCase().startsWith("TRX")) {
                try {
                    int angka = Integer.parseInt(id.substring(3));
                    if (angka > nomorTerbesar) {
                        nomorTerbesar = angka;
                    }
                } catch (NumberFormatException ignored) {
                    // Abaikan format ID yang tidak standar
                }
            }
        }
        return String.format("TRX%03d", nomorTerbesar + 1);
    }

    public static Transaksi buatTransaksiBaru(Scanner input, ArrayList<Produk> daftarProduk, ArrayList<Transaksi> riwayatTransaksi) {
        if (daftarProduk.isEmpty()) {
            System.out.println("Belum ada produk tersedia untuk ditransaksikan!");
            return null;
        }

        String idBaru = generateIdTransaksi(riwayatTransaksi);
        Transaksi transaksi = new Transaksi(idBaru);

        System.out.println("\n================================");
        System.out.println("     TRANSAKSI PENJUALAN");
        System.out.println("================================");
        System.out.println("ID Transaksi: " + idBaru);

        boolean tambahLagi = true;
        while (tambahLagi) {
            System.out.println("\n--- Daftar Produk Tersedia ---");
            for (Produk p : daftarProduk) {
                System.out.printf("[%s] %s (%s) - Rp %.0f | Stok: %d\n",
                        p.id, p.namaProduk, p.kategoriProduk, p.hargaProduk, p.stokProduk);
            }

            String idInput = Main.bacaTeks(input, "\nMasukkan ID Produk yang dibeli (atau ketik 0 untuk selesai): ");

            if (idInput.equals("0")) {
                break;
            }

            // Cari produk berdasarkan ID dengan penanganan custom exception
            Produk produkDipilih;
            try {
                produkDipilih = cariProdukById(daftarProduk, idInput);
            } catch (ProdukTidakDitemukanException e) {
                System.out.println(e.getMessage());
                continue;
            }

            int jumlahBeli = Main.bacaInt(input, "Masukkan jumlah beli untuk " + produkDipilih.namaProduk + ": ");

            if (jumlahBeli <= 0) {
                System.out.println("Jumlah beli harus lebih dari 0!");
                continue;
            }

            // Pemeriksaan ketersediaan stok dengan penanganan custom exception
            try {
                int sudahDiKeranjang = transaksi.getJumlahDiKeranjang(produkDipilih.id);
                validasiStok(produkDipilih, jumlahBeli, sudahDiKeranjang);
            } catch (StokTidakCukupException e) {
                System.out.println(e.getMessage());
                continue;
            }

            transaksi.tambahItem(produkDipilih, jumlahBeli);
            System.out.printf("Berhasil menambahkan %d x %s ke keranjang.\n", jumlahBeli, produkDipilih.namaProduk);

            int lanjut = Main.bacaInt(input, "Tambah produk lain ke transaksi ini? (1: Ya, 0: Lanjut ke Pembayaran): ");
            if (lanjut != 1) {
                tambahLagi = false;
            }
        }

        if (transaksi.getDaftarItem().isEmpty()) {
            System.out.println("Transaksi dibatalkan karena tidak ada item yang dipilih.");
            return null;
        }

        System.out.println("\n--- Ringkasan Belanja (" + transaksi.getIdTransaksi() + ") ---");
        for (DetailTransaksi item : transaksi.getDaftarItem()) {
            System.out.printf("- %s (%d x Rp %.0f) = Rp %.0f\n",
                    item.getProduk().namaProduk, item.getJumlah(),
                    item.getProduk().hargaProduk, item.getSubtotal());
        }
        System.out.printf("Subtotal : Rp %.0f\n", transaksi.getSubtotalTransaksi());
        System.out.printf("Diskon   : Rp %.0f\n", transaksi.getDiskon());
        System.out.printf("Total    : Rp %.0f\n", transaksi.getTotalHarga());

        return transaksi;
    }

    // Menyimpan transaksi yang sudah berhasil dibayar ke riwayat & file CSV
    public static void simpanTransaksiBerhasil(Transaksi transaksi, ArrayList<Transaksi> riwayatTransaksi) {
        transaksi.setStatusBerhasil(true);
        riwayatTransaksi.add(transaksi);

        try (FileWriter writer = new FileWriter("transaksi.csv", true)) {
            for (DetailTransaksi item : transaksi.getDaftarItem()) {
                writer.write(transaksi.getIdTransaksi() + "," +
                        transaksi.getTanggalTransaksi() + "," +
                        item.getProduk().id + "," +
                        item.getProduk().namaProduk + "," +
                        item.getJumlah() + "," +
                        item.getSubtotal() + "," +
                        transaksi.getDiskon() + "," +
                        transaksi.getTotalHarga() + "\n");
            }
            System.out.println("Transaksi " + transaksi.getIdTransaksi() + " berhasil disimpan!");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan riwayat transaksi ke file CSV!");
        }
    }

    // Memuat riwayat transaksi tersimpan dari file transaksi.csv ke ArrayList
    public static void muatTransaksi(ArrayList<Transaksi> riwayatTransaksi, ArrayList<Produk> daftarProduk) {
        File file = new File("transaksi.csv");

        if (!file.exists()) {
            return;
        }

        Map<String, Transaksi> petaTransaksi = new LinkedHashMap<>();

        try (Scanner pembaca = new Scanner(file)) {
            while (pembaca.hasNextLine()) {
                String baris = pembaca.nextLine().trim();
                if (baris.isEmpty()) {
                    continue;
                }

                String[] data = baris.split(",");
                if (data.length < 8) {
                    continue;
                }

                String idTrx = data[0].trim();
                String tanggalTrx = data[1].trim();
                String idProduk = data[2].trim();
                String namaProduk = data[3].trim();
                int jumlah = Integer.parseInt(data[4].trim());
                double subtotalItem = Double.parseDouble(data[5].trim());
                double diskonTrx = Double.parseDouble(data[6].trim());
                double totalTrx = Double.parseDouble(data[7].trim());

                Transaksi trx = petaTransaksi.get(idTrx);
                if (trx == null) {
                    trx = new Transaksi(idTrx, tanggalTrx);
                    petaTransaksi.put(idTrx, trx);
                }

                String kategori = "-";
                for (Produk p : daftarProduk) {
                    if (p.id.equalsIgnoreCase(idProduk)) {
                        kategori = p.kategoriProduk;
                        break;
                    }
                }

                double hargaSatuan = jumlah > 0 ? subtotalItem / jumlah : 0;
                Produk produkHistori = new Produk(idProduk, namaProduk, kategori, hargaSatuan, 0);

                trx.daftarItem.add(new DetailTransaksi(produkHistori, jumlah));
                trx.subtotalTransaksi += subtotalItem;
                trx.diskon = diskonTrx;
                trx.totalHarga = totalTrx;
            }

            riwayatTransaksi.addAll(petaTransaksi.values());
        } catch (IOException | NumberFormatException e) {
            System.out.println("Gagal memuat riwayat transaksi dari file CSV: " + e.getMessage());
        }
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public String getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public ArrayList<DetailTransaksi> getDaftarItem() {
        return daftarItem;
    }

    public double getSubtotalTransaksi() {
        return subtotalTransaksi;
    }

    public double getDiskon() {
        return diskon;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public boolean isStatusBerhasil() {
        return statusBerhasil;
    }

    public void setStatusBerhasil(boolean statusBerhasil) {
        this.statusBerhasil = statusBerhasil;
    }
}