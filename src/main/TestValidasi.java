package main;

import service.TransaksiService;
import service.PembayaranService;
import java.math.BigDecimal;

public class TestValidasi {

    public static void main(String[] args) {

        TransaksiService transaksi = new TransaksiService();
        PembayaranService pembayaran = new PembayaranService();

        System.out.println("=== TEST VALIDASI LAUNDRYKU ===");

        uji("Berat laundry nol", () ->
                transaksi.hitungSubtotal(
                        BigDecimal.ZERO,
                        new BigDecimal("7000")));

        uji("Berat laundry negatif", () ->
                transaksi.hitungSubtotal(
                        new BigDecimal("-2"),
                        new BigDecimal("7000")));

        uji("Harga layanan nol", () ->
                transaksi.hitungSubtotal(
                        new BigDecimal("3"),
                        BigDecimal.ZERO));

        uji("Pembayaran nol", () ->
                pembayaran.bayar(
                        1, BigDecimal.ZERO, "tunai"));

        uji("Pembayaran negatif", () ->
                pembayaran.bayar(
                        1, new BigDecimal("-5000"), "tunai"));

        uji("Metode pembayaran tidak valid", () ->
                pembayaran.bayar(
                        1, new BigDecimal("5000"), "kredit"));

        uji("Pembayaran transaksi sudah lunas", () ->
                pembayaran.bayar(
                        1, new BigDecimal("5000"), "tunai"));

        uji("ID transaksi tidak valid", () ->
                pembayaran.bayar(
                        0, new BigDecimal("5000"), "tunai"));

        uji("Status laundry tidak valid", () ->
                transaksi.ubahStatus(1, "dibatalkan"));

        System.out.println("\nPengujian validasi selesai.");
    }

    private static void uji(String nama, Aksi aksi) {

        try {
            aksi.jalankan();
            System.out.println("[GAGAL] " + nama);

        } catch (IllegalArgumentException e) {
            System.out.println("[LULUS] " + nama);
            System.out.println("Pesan: " + e.getMessage());

        } catch (Exception e) {
            System.out.println("[ERROR] " + nama);
            System.out.println("Pesan: " + e.getMessage());
        }
    }

    @FunctionalInterface
    interface Aksi {
        void jalankan() throws Exception;
    }
}