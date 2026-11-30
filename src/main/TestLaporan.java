package main;

import service.LaporanService;
import model.LaporanTransaksi;

import java.time.LocalDate;
import java.util.List;

public class TestLaporan {

    public static void main(String[] args) {

        LaporanService service = new LaporanService();

        try {

            System.out.println("=== LAPORAN TRANSAKSI LAUNDRY ===");

            List<LaporanTransaksi> daftar =
                    service.getAllLaporan();

            for (LaporanTransaksi laporan : daftar) {

                System.out.println("--------------------------------");
                System.out.println("ID Transaksi: "
                        + laporan.getIdTransaksi());

                System.out.println("Kode Transaksi: "
                        + laporan.getKodeTransaksi());

                System.out.println("Nama Pelanggan: "
                        + laporan.getNamaPelanggan());

                System.out.println("Tanggal Masuk: "
                        + laporan.getTanggalMasuk());

                System.out.println("Total Harga: Rp"
                        + laporan.getTotalHarga());

                System.out.println("Total Bayar: Rp"
                        + laporan.getTotalBayar());

                System.out.println("Sisa Tagihan: Rp"
                        + laporan.getSisaTagihan());

                System.out.println("Status Laundry: "
                        + laporan.getStatusLaundry());

                System.out.println("Status Pelunasan: "
                        + laporan.getStatusPelunasan());
            }

            System.out.println("--------------------------------");
            System.out.println("Jumlah Transaksi: "
                    + daftar.size());

            System.out.println("Total Pendapatan: Rp"
                    + service.hitungTotalPendapatan(daftar));

            // Pengujian filter tanggal
            System.out.println("\n=== TEST FILTER TANGGAL ===");

            LocalDate tanggalAwal = LocalDate.of(2026, 11, 1);
            LocalDate tanggalAkhir = LocalDate.of(2026, 11, 30);

            List<LaporanTransaksi> hasilFilter =
                    service.getLaporan(tanggalAwal, tanggalAkhir);

            System.out.println("Periode: "
                    + tanggalAwal + " sampai " + tanggalAkhir);

            System.out.println("Jumlah Transaksi: "
                    + hasilFilter.size());

            System.out.println("Total Pendapatan: Rp"
                    + service.hitungTotalPendapatan(hasilFilter));

            System.out.println("\nPengujian laporan berhasil.");

        } catch (Exception e) {

            System.out.println("Pengujian laporan gagal.");
            e.printStackTrace();
        }
    }
}