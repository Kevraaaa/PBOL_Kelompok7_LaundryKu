package main;

import dao.LayananDAO;
import dao.TransaksiDAO;
import model.Layanan;
import model.Transaksi;
import model.DetailTransaksi;
import service.TransaksiService;
import service.PembayaranService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class TestLanjutan {

    public static void main(String[] args) {

        TransaksiService transaksiService = new TransaksiService();
        PembayaranService pembayaranService = new PembayaranService();
        LayananDAO layananDAO = new LayananDAO();
        TransaksiDAO transaksiDAO = new TransaksiDAO();

        try {
            System.out.println("=== TEST LANJUTAN LAUNDRYKU ===");

            List<Layanan> layanan = layananDAO.getAllLayanan();

            if (layanan.isEmpty()) {
                System.out.println("Data layanan tidak tersedia.");
                return;
            }

            int idTransaksi = transaksiService.buatTransaksi(
                    1,
                    1,
                    layanan.get(0),
                    new BigDecimal("2.00"),
                    "Testing lanjutan");

            System.out.println("ID transaksi pengujian: " + idTransaksi);

            BigDecimal sisaTagihan =
                    pembayaranService.getSisaTagihan(idTransaksi);

            // 1. Pembayaran melebihi tagihan
            uji("Pembayaran melebihi tagihan",
                    IllegalArgumentException.class, () ->
                    pembayaranService.bayar(
                            idTransaksi,
                            sisaTagihan.add(new BigDecimal("1000")),
                            "tunai"));

            // 2. ID transaksi tidak ditemukan
            uji("Transaksi tidak ditemukan",
                    SQLException.class, () ->
                    pembayaranService.bayar(
                            Integer.MAX_VALUE,
                            new BigDecimal("1000"),
                            "tunai"));

            // 3. Pembayaran lebih dari dua desimal
            uji("Pembayaran lebih dari dua desimal",
                    IllegalArgumentException.class, () ->
                    pembayaranService.bayar(
                            idTransaksi,
                            new BigDecimal("1000.123"),
                            "tunai"));

            // 4. Perubahan status laundry
            boolean berhasil = transaksiService.ubahStatus(
                    idTransaksi, "diproses");

            boolean statusSesuai = transaksiService.getAllTransaksi()
                    .stream()
                    .anyMatch(t -> t.getIdTransaksi() == idTransaksi
                            && "diproses".equals(t.getStatusLaundry()));

            if (berhasil && statusSesuai) {
                System.out.println("[LULUS] Perubahan status laundry");
            } else {
                System.out.println("[GAGAL] Perubahan status laundry");
            }

            // 5. Pengujian rollback
            Transaksi transaksi = new Transaksi();

            String kode = transaksiService.generateKodeTransaksi();

            transaksi.setKodeTransaksi(kode);
            transaksi.setIdPelanggan(1);
            transaksi.setIdUser(1);
            transaksi.setTanggalMasuk(java.time.LocalDateTime.now());
            transaksi.setEstimasiSelesai(
                    java.time.LocalDate.now().plusDays(2));
            transaksi.setTotalHarga(new BigDecimal("10000"));
            transaksi.setStatusLaundry("menunggu");
            transaksi.setCatatan("Testing rollback");

            DetailTransaksi detail = new DetailTransaksi();

            detail.setIdLayanan(-1);
            detail.setBeratKg(new BigDecimal("1.00"));
            detail.setHargaPerKg(new BigDecimal("10000"));
            detail.setSubtotal(new BigDecimal("10000"));

            try {
                transaksiDAO.insertTransaksi(
                        transaksi, List.of(detail));

                System.out.println("[GAGAL] Rollback transaksi");

            } catch (SQLException e) {

                boolean masihAda = transaksiService.getAllTransaksi()
                        .stream()
                        .anyMatch(t -> kode.equals(t.getKodeTransaksi()));

                if (!masihAda) {
                    System.out.println("[LULUS] Rollback transaksi");
                } else {
                    System.out.println("[GAGAL] Rollback transaksi");
                }
            }

            System.out.println("\nPengujian lanjutan selesai.");

        } catch (Exception e) {
            System.out.println("Pengujian gagal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void uji(String nama,
                            Class<? extends Exception> jenis,
                            Aksi aksi) {
        try {
            aksi.jalankan();
            System.out.println("[GAGAL] " + nama);

        } catch (Exception e) {
            if (jenis.isInstance(e)) {
                System.out.println("[LULUS] " + nama);
            } else {
                System.out.println("[ERROR] " + nama);
            }

            System.out.println("Pesan: " + e.getMessage());
        }
    }

    @FunctionalInterface
    interface Aksi {
        void jalankan() throws Exception;
    }
}