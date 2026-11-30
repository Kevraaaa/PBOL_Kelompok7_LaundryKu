package main;

import dao.LayananDAO;
import model.Layanan;
import model.Transaksi;
import service.TransaksiService;

import java.math.BigDecimal;
import java.util.List;

public class TestTransaksi {

    public static void main(String[] args) {

        TransaksiService service = new TransaksiService();
        LayananDAO layananDAO = new LayananDAO();

        try {
            List<Layanan> daftarLayanan =
                    layananDAO.getAllLayanan();

            if (daftarLayanan.isEmpty()) {
                System.out.println("Data layanan tidak tersedia.");
                return;
            }

            Layanan layanan = daftarLayanan.get(0);

            BigDecimal berat = new BigDecimal("3.00");

            BigDecimal harga = BigDecimal.valueOf(
                    layanan.getHargaPerKg());

            BigDecimal total = service.hitungSubtotal(
                    berat, harga);

            System.out.println("=== TEST TRANSAKSI LAUNDRY ===");
            System.out.println("Layanan: " + layanan.getNamaLayanan());
            System.out.println("Berat: " + berat + " kg");
            System.out.println("Harga per kg: Rp" + harga);
            System.out.println("Total harga: Rp" + total);

            int idTransaksi = service.buatTransaksi(
                    1,
                    1,
                    layanan,
                    berat,
                    "Testing transaksi laundry");

            System.out.println("\nTransaksi berhasil disimpan.");
            System.out.println("ID Transaksi: " + idTransaksi);

            System.out.println("\n=== DAFTAR TRANSAKSI ===");

            for (Transaksi transaksi : service.getAllTransaksi()) {
                System.out.println(
                        transaksi.getKodeTransaksi() + " | " +
                        transaksi.getTotalHarga() + " | " +
                        transaksi.getStatusLaundry());
            }

        } catch (Exception e) {
            System.out.println("Testing gagal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}