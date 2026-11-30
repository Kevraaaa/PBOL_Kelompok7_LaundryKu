package main;

import model.LaporanTransaksi;
import service.LaporanService;
import service.LaporanExporter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TestExportLaporan {

    public static void main(String[] args) {

        LaporanService service = new LaporanService();
        LaporanExporter exporter = new LaporanExporter();

        try {

            System.out.println("=== TEST EXPORT LAPORAN ===");

            List<LaporanTransaksi> daftar =
                    service.getAllLaporan();

            Files.createDirectories(Path.of("laporan"));

            String fileCSV = "laporan/LaporanLaundry.csv";
            String fileTXT = "laporan/LaporanLaundry.txt";

            exporter.exportCSV(daftar, fileCSV);

            System.out.println("Export CSV berhasil.");
            System.out.println("Lokasi: " + fileCSV);

            exporter.exportTXT(daftar, fileTXT);

            System.out.println("Export TXT berhasil.");
            System.out.println("Lokasi: " + fileTXT);

            System.out.println("Jumlah transaksi: "
                    + daftar.size());

            System.out.println("Total pendapatan: Rp"
                    + service.hitungTotalPendapatan(daftar));

            System.out.println("\nPengujian export selesai.");

        } catch (Exception e) {

            System.out.println("Export laporan gagal.");
            e.printStackTrace();
        }
    }
}
