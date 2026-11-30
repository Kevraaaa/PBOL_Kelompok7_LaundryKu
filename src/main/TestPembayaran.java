package main;

import service.PembayaranService;
import model.Pembayaran;
import java.math.BigDecimal;

public class TestPembayaran {

    public static void main(String[] args) {

        PembayaranService service = new PembayaranService();

        try {
            int idTransaksi = 1;

            System.out.println("=== TEST PEMBAYARAN LAUNDRY ===");

            System.out.println("ID Transaksi: " + idTransaksi);

            System.out.println("Sisa tagihan awal: Rp" +
                    service.getSisaTagihan(idTransaksi));

            System.out.println("Status awal: " +
                    service.getStatusPelunasan(idTransaksi));

            if (service.getSisaTagihan(idTransaksi)
                    .compareTo(new BigDecimal("21000")) != 0) {

                System.out.println("Tagihan tidak sesuai data testing.");
                return;
            }

            int idPembayaran = service.bayar(
                    idTransaksi,
                    new BigDecimal("10000"),
                    "tunai"
            );

            System.out.println("\nPembayaran pertama berhasil.");
            System.out.println("ID Pembayaran: " + idPembayaran);

            System.out.println("Sisa tagihan: Rp" +
                    service.getSisaTagihan(idTransaksi));

            System.out.println("Status: " +
                    service.getStatusPelunasan(idTransaksi));

            service.bayar(
                    idTransaksi,
                    new BigDecimal("11000"),
                    "tunai"
            );

            System.out.println("\nPembayaran kedua berhasil.");

            System.out.println("Sisa tagihan: Rp" +
                    service.getSisaTagihan(idTransaksi));

            System.out.println("Status akhir: " +
                    service.getStatusPelunasan(idTransaksi));

            System.out.println("\n=== RIWAYAT PEMBAYARAN ===");

            for (Pembayaran p :
                    service.getRiwayatPembayaran(idTransaksi)) {

                System.out.println(
                        p.getIdPembayaran() + " | Rp" +
                        p.getJumlahBayar() + " | " +
                        p.getMetodePembayaran() + " | " +
                        p.getStatusPembayaran()
                );
            }

        } catch (Exception e) {
            System.out.println("Testing gagal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}