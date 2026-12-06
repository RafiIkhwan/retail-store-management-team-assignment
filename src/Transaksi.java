import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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

    public static Transaksi buatTransaksiBaru(Scanner input, ArrayList<Produk> daftarProduk, ArrayList<Transaksi> riwayatTransaksi) {
        if (daftarProduk.isEmpty()) {
            System.out.println("Belum ada produk tersedia untuk ditransaksikan!");
            return null;
        }

        String idBaru = String.format("TRX%03d", riwayatTransaksi.size() + 1);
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