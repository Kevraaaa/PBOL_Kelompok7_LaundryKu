package service;

import config.DatabaseConnection;
import model.LaporanTransaksi;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaporanService {

    public List<LaporanTransaksi> getAllLaporan()
            throws SQLException, IOException {

        return getLaporan(null, null);
    }

    public List<LaporanTransaksi> getLaporan(
            LocalDate tanggalAwal, LocalDate tanggalAkhir)
            throws SQLException, IOException {

        List<LaporanTransaksi> daftar = new ArrayList<>();

        if (tanggalAwal != null && tanggalAkhir != null
                && tanggalAwal.isAfter(tanggalAkhir)) {
            throw new IllegalArgumentException(
                    "Tanggal awal tidak boleh melebihi tanggal akhir.");
        }

        String sql = """
                SELECT
                    t.id_transaksi,
                    t.kode_transaksi,
                    p.nama AS nama_pelanggan,
                    t.tanggal_masuk,
                    t.total_harga,
                    COALESCE(SUM(b.jumlah_bayar), 0) AS total_bayar,
                    t.status_laundry
                FROM transaksi t
                JOIN pelanggan p
                    ON t.id_pelanggan = p.id_pelanggan
                LEFT JOIN pembayaran b
                    ON t.id_transaksi = b.id_transaksi
                    AND b.status_pembayaran = 'berhasil'
                WHERE 1 = 1
                """;

        if (tanggalAwal != null) {
            sql += " AND t.tanggal_masuk >= ?";
        }

        if (tanggalAkhir != null) {
            sql += " AND t.tanggal_masuk < ?";
        }

        sql += """
                 GROUP BY
                    t.id_transaksi,
                    t.kode_transaksi,
                    p.nama,
                    t.tanggal_masuk,
                    t.total_harga,
                    t.status_laundry
                 ORDER BY t.tanggal_masuk DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int index = 1;

            if (tanggalAwal != null) {
                stmt.setTimestamp(index++,
                        Timestamp.valueOf(tanggalAwal.atStartOfDay()));
            }

            if (tanggalAkhir != null) {
                stmt.setTimestamp(index,
                        Timestamp.valueOf(
                                tanggalAkhir.plusDays(1).atStartOfDay()));
            }

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    BigDecimal totalHarga =
                            rs.getBigDecimal("total_harga");

                    BigDecimal totalBayar =
                            rs.getBigDecimal("total_bayar");

                    BigDecimal sisaTagihan =
                            totalHarga.subtract(totalBayar)
                                    .max(BigDecimal.ZERO);

                    String statusPelunasan;

                    if (totalBayar.compareTo(totalHarga) >= 0) {
                        statusPelunasan = "Lunas";
                    } else if (totalBayar.signum() == 0) {
                        statusPelunasan = "Belum Bayar";
                    } else {
                        statusPelunasan = "Belum Lunas";
                    }

                    LaporanTransaksi laporan = new LaporanTransaksi(
                            rs.getInt("id_transaksi"),
                            rs.getString("kode_transaksi"),
                            rs.getString("nama_pelanggan"),
                            rs.getTimestamp("tanggal_masuk")
                                    .toLocalDateTime(),
                            totalHarga,
                            totalBayar,
                            sisaTagihan,
                            rs.getString("status_laundry"),
                            statusPelunasan
                    );

                    daftar.add(laporan);
                }
            }
        }

        return daftar;
    }

    public BigDecimal hitungTotalPendapatan(
            List<LaporanTransaksi> daftar) {

        BigDecimal total = BigDecimal.ZERO;

        for (LaporanTransaksi laporan : daftar) {
            total = total.add(laporan.getTotalBayar());
        }

        return total;
    }

    /**
     * Total Omzet dihitung dari SUM(total_harga) seluruh transaksi yang sedang
     * ditampilkan (sudah mengikuti filter tanggal).
     */
    public BigDecimal hitungTotalOmzet(
            List<LaporanTransaksi> daftar) {

        BigDecimal total = BigDecimal.ZERO;

        for (LaporanTransaksi laporan : daftar) {
            if (laporan.getTotalHarga() != null) {
                total = total.add(laporan.getTotalHarga());
            }
        }

        return total;
    }

    /**
     * Total Pembayaran Masuk = SUM(jumlah_bayar) yang berstatus berhasil pada
     * transaksi yang ditampilkan.
     */
    public BigDecimal hitungTotalPembayaranMasuk(
            List<LaporanTransaksi> daftar) {

        return hitungTotalPendapatan(daftar);
    }

    /**
     * Total Sisa Tagihan = SUM(total_harga - total_bayar) per transaksi.
     * Nilai negatif (pembayaran melebihi tagihan) dianggap 0 agar sisa tagihan
     * tidak pernah bernilai minus, sama seperti kolom "Sisa Tagihan" di tabel
     * dan perhitungan di {@link #getLaporan(LocalDate, LocalDate)}.
     */
    public BigDecimal hitungTotalSisaTagihan(
            List<LaporanTransaksi> daftar) {

        BigDecimal total = BigDecimal.ZERO;

        for (LaporanTransaksi laporan : daftar) {

            BigDecimal totalHarga = laporan.getTotalHarga();
            BigDecimal totalBayar = laporan.getTotalBayar();

            if (totalHarga == null) {
                continue;
            }

            BigDecimal sisa = totalHarga.subtract(
                    totalBayar == null ? BigDecimal.ZERO : totalBayar);

            if (sisa.signum() < 0) {
                sisa = BigDecimal.ZERO;
            }

            total = total.add(sisa);
        }

        return total;
    }
}