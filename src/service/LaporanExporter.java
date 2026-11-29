package service;

import model.LaporanTransaksi;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class LaporanExporter {

    public void exportCSV(List<LaporanTransaksi> daftar,
                          String lokasiFile) throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                Path.of(lokasiFile), StandardCharsets.UTF_8)) {

            writer.write("ID Transaksi,Kode Transaksi,Nama Pelanggan,"
                    + "Tanggal Masuk,Total Harga,Total Bayar,"
                    + "Sisa Tagihan,Status Laundry,Status Pelunasan");

            writer.newLine();

            for (LaporanTransaksi laporan : daftar) {

                writer.write(
                        laporan.getIdTransaksi() + ","
                        + formatCSV(laporan.getKodeTransaksi()) + ","
                        + formatCSV(laporan.getNamaPelanggan()) + ","
                        + laporan.getTanggalMasuk() + ","
                        + laporan.getTotalHarga() + ","
                        + laporan.getTotalBayar() + ","
                        + laporan.getSisaTagihan() + ","
                        + formatCSV(laporan.getStatusLaundry()) + ","
                        + formatCSV(laporan.getStatusPelunasan())
                );

                writer.newLine();
            }
        }
    }

    public void exportTXT(List<LaporanTransaksi> daftar,
                          String lokasiFile) throws IOException {

        LaporanService service = new LaporanService();

        try (BufferedWriter writer = Files.newBufferedWriter(
                Path.of(lokasiFile), StandardCharsets.UTF_8)) {

            writer.write("=== LAPORAN TRANSAKSI LAUNDRYKU ===");
            writer.newLine();

            for (LaporanTransaksi laporan : daftar) {

                writer.write("--------------------------------");
                writer.newLine();

                writer.write("ID Transaksi: "
                        + laporan.getIdTransaksi());
                writer.newLine();

                writer.write("Kode Transaksi: "
                        + laporan.getKodeTransaksi());
                writer.newLine();

                writer.write("Nama Pelanggan: "
                        + laporan.getNamaPelanggan());
                writer.newLine();

                writer.write("Tanggal Masuk: "
                        + laporan.getTanggalMasuk());
                writer.newLine();

                writer.write("Total Harga: Rp"
                        + laporan.getTotalHarga());
                writer.newLine();

                writer.write("Total Bayar: Rp"
                        + laporan.getTotalBayar());
                writer.newLine();

                writer.write("Sisa Tagihan: Rp"
                        + laporan.getSisaTagihan());
                writer.newLine();

                writer.write("Status Laundry: "
                        + laporan.getStatusLaundry());
                writer.newLine();

                writer.write("Status Pelunasan: "
                        + laporan.getStatusPelunasan());
                writer.newLine();
            }

            writer.write("--------------------------------");
            writer.newLine();

            writer.write("Jumlah Transaksi: " + daftar.size());
            writer.newLine();

            writer.write("Total Pendapatan: Rp"
                    + service.hitungTotalPendapatan(daftar));
            writer.newLine();
        }
    }

    private String formatCSV(String nilai) {

        if (nilai == null) {
            return "";
        }

        return "\"" + nilai.replace("\"", "\"\"") + "\"";
    }
}